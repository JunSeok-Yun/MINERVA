"""RAG 기반 문제 생성기."""

import asyncio
import json
import time
from typing import Any, Dict

from api.problem_api_client import ProblemAPIClient, ProblemAPIError
from config.settings import settings
from core.ai_validator import AIValidator
from core.embeddings.embedder import get_embedder
from core.llm.gms_client import GMSClient, GMSAPIError
from core.llm.problem_analyzer import ProblemAnalyzer
from core.llm.prompts import (
    CODE_REVIEW_SYSTEM_PROMPT,
    INTENT_SYSTEM_PROMPT,
    get_code_review_prompt,
    get_dynamic_code_review_prompt,
    get_dynamic_intent_prompt,
    get_intent_prompt,
)
from core.pending_manager import PendingManager
from core.topic_analyzer import TopicAnalyzer
from core.vector_db.qdrant_manager import QdrantManager
from models.enums import ProblemType
from utils.logger import get_logger, log_problem_generation
from utils.validators import validate_problem_by_type
from utils.problem_helpers import extract_title

logger = get_logger(__name__)


class ProblemGenerationError(Exception):
    pass


class ProblemGenerator:

    def __init__(self, use_dynamic_prompts: bool = True):
        self.embedder = get_embedder()
        self.qdrant_manager = QdrantManager()
        self.topic_analyzer = TopicAnalyzer()
        self.use_dynamic_prompts = use_dynamic_prompts
        self.pending_manager = PendingManager()

        logger.info(
            "ProblemGenerator initialized",
            extra={"use_dynamic_prompts": use_dynamic_prompts},
        )

    async def __aenter__(self):
        self.problem_client = ProblemAPIClient()
        self.gms_client = GMSClient()
        self.problem_analyzer = ProblemAnalyzer()
        self.ai_validator = AIValidator(self.gms_client)

        await self.problem_client.__aenter__()
        await self.gms_client.__aenter__()
        await self.problem_analyzer.__aenter__()

        return self

    async def __aexit__(self, exc_type, exc_val, exc_tb):
        await self.problem_client.__aexit__(exc_type, exc_val, exc_tb)
        await self.gms_client.__aexit__(exc_type, exc_val, exc_tb)
        await self.problem_analyzer.__aexit__(exc_type, exc_val, exc_tb)

    async def retry_pending_problems(self) -> Dict[str, int]:
        """pending 문제 재전송."""
        pending_files = self.pending_manager.get_pending_files()

        if not pending_files:
            logger.info("No pending problems to retry")
            return {"success": 0, "failed": 0, "total": 0}

        logger.info(
            f"Found {len(pending_files)} pending problems, retrying submission",
            extra={"count": len(pending_files)},
        )

        success_count = 0
        failed_count = 0

        for filepath in pending_files:
            try:
                saved_data = self.pending_manager.load_pending_problem(filepath)
                problem_type = saved_data["problem_type"]
                problem_data = saved_data["problem_data"]
                title = extract_title(saved_data)

                logger.info(
                    f"Retrying submission for pending problem",
                    extra={"filepath": str(filepath), "title": title},
                )

                await self.problem_client.creator.create_problem_by_type(
                    problem_type, problem_data
                )

                self.pending_manager.delete_pending_problem(str(filepath))
                success_count += 1

                logger.info(
                    f"Successfully submitted pending problem",
                    extra={"title": title},
                )

            except (GMSAPIError, ProblemAPIError, json.JSONDecodeError, ValueError) as e:
                failed_count += 1
                logger.warning(
                    f"Failed to submit pending problem, will retry later",
                    extra={"filepath": str(filepath), "error": str(e), "error_type": type(e).__name__},
                )
            except Exception as e:
                failed_count += 1
                logger.exception(
                    f"Unexpected error submitting pending problem",
                    extra={"filepath": str(filepath)},
                )

        logger.info(
            f"Pending problems retry completed",
            extra={
                "total": len(pending_files),
                "success": success_count,
                "failed": failed_count,
            },
        )

        return {
            "success": success_count,
            "failed": failed_count,
            "total": len(pending_files),
        }

    async def generate_and_submit_problem(
        self,
        problem_type: ProblemType,
        max_retries: int | None = None,
    ) -> Dict[str, Any]:
        """문제 생성 및 제출."""
        start_time = time.time()
        max_retries = max_retries or settings.max_generation_retries
        last_error = None

        for attempt in range(1, max_retries + 1):
            try:
                logger.info(
                    f"Generating {problem_type} problem (attempt {attempt}/{max_retries})",
                    extra={"problem_type": problem_type, "attempt": attempt},
                )

                generated_problem, analysis, embedding = await self._generate_and_analyze_problem(problem_type)

                if not await self._validate_problem(problem_type, generated_problem, embedding, attempt):
                    continue

                await self._submit_to_api(problem_type, generated_problem)

                duration_ms = (time.time() - start_time) * 1000
                title = extract_title(generated_problem)

                log_problem_generation(
                    logger,
                    problem_type=problem_type,
                    success=True,
                    problem_id=None,
                    duration_ms=duration_ms,
                    title=title,
                    attempts=attempt,
                )

                logger.info(
                    f"Problem successfully created and submitted",
                    extra={"title": title},
                )

                return {
                    "title": title,
                    "analysis": analysis,
                    "generation_time_ms": duration_ms,
                    "attempts": attempt,
                }

            except (GMSAPIError, ProblemAPIError, ValueError) as e:
                last_error = e
                logger.warning(
                    f"Problem generation attempt {attempt} failed: {str(e)}",
                    extra={"problem_type": problem_type, "attempt": attempt},
                )

                if attempt < max_retries:
                    await asyncio.sleep(settings.retry_delay)
                    continue
                else:
                    break

        duration_ms = (time.time() - start_time) * 1000

        log_problem_generation(
            logger,
            problem_type=problem_type,
            success=False,
            duration_ms=duration_ms,
            error=str(last_error),
            attempts=max_retries,
        )

        raise ProblemGenerationError(
            f"Failed to generate problem after {max_retries} attempts: {last_error}"
        ) from last_error

    async def _generate_and_analyze_problem(
        self, problem_type: ProblemType
    ) -> tuple[Dict[str, Any], Dict[str, Any], list[float]]:
        """문제 생성 및 분석."""
        similar_problems = await self._get_similar_problems_for_context(problem_type)
        generated_problem = await self._generate_problem_with_llm(problem_type, similar_problems)

        analysis = await self.problem_analyzer.analyze_problem(generated_problem)
        logger.info(
            f"Problem analyzed",
            extra={
                "problem_type": problem_type,
                "primary_category": analysis.get("primary_category"),
                "difficulty": analysis.get("difficulty"),
            },
        )

        analysis_text = self.problem_analyzer.create_analysis_embedding_text(analysis)
        embedding = self.embedder.embed_text(analysis_text)

        return generated_problem, analysis, embedding

    async def _validate_problem(
        self,
        problem_type: ProblemType,
        generated_problem: Dict[str, Any],
        embedding: list[float],
        attempt: int,
    ) -> bool:
        """중복 체크 및 검증. 통과 시 True 반환."""
        is_duplicate = self.qdrant_manager.check_for_duplicates(
            problem_type, embedding, threshold=settings.similarity_threshold
        )

        if is_duplicate:
            title = extract_title(generated_problem)
            logger.warning(
                f"Generated problem is too similar to existing ones, retrying...",
                extra={"attempt": attempt, "title": title},
            )
            return False

        validated_problem = validate_problem_by_type(problem_type, generated_problem)

        validation_passed = await self.ai_validator.validate_problem(
            generated_problem, problem_type
        )

        if not validation_passed:
            logger.warning(
                f"Problem failed AI validation, retrying...",
                extra={"attempt": attempt},
            )
            return False

        return True

    async def _submit_to_api(
        self,
        problem_type: ProblemType,
        generated_problem: Dict[str, Any],
    ) -> None:
        """API에 문제 제출."""
        pending_filepath = self.pending_manager.save_pending_problem(
            problem_type, generated_problem
        )

        try:
            api_result = await self.problem_client.creator.create_problem_by_type(
                problem_type, generated_problem
            )
            self.pending_manager.delete_pending_problem(pending_filepath)

        except ProblemAPIError as e:
            logger.error(
                f"API submission failed, problem saved to pending",
                extra={"filepath": pending_filepath, "error": str(e)},
            )
            raise

    async def _get_similar_problems_for_context(
        self, problem_type: ProblemType
    ) -> list:
        """RAG 컨텍스트를 위한 유사 문제를 가져옵니다."""
        collection_info = self.qdrant_manager.get_collection_info(problem_type)
        vectors_count = collection_info.get("vectors_count", 0)

        if vectors_count == 0:
            logger.info(
                f"Qdrant collection is empty, fetching from Problem API",
                extra={"problem_type": problem_type},
            )

            problems = await self.problem_client.fetch_problems_by_type(
                problem_type, limit=settings.rag_context_size
            )

            return problems

        # 의미있는 검색 쿼리 생성
        if self.use_dynamic_prompts:
            missing_topics = self.topic_analyzer.suggest_missing_topics(problem_type)
            target_difficulty = self.topic_analyzer.suggest_target_difficulty(problem_type)

            if missing_topics:
                query_text = f"카테고리: {', '.join(missing_topics[:3])}, 난이도: {target_difficulty}"
                logger.info(
                    f"RAG query targeting missing topics",
                    extra={
                        "problem_type": problem_type,
                        "missing_topics": missing_topics[:3],
                        "target_difficulty": target_difficulty,
                    },
                )
            else:
                query_text = f"난이도: {target_difficulty}"
        else:
            # 동적 프롬프트 비활성화 시 문제 타입 기반 검색
            query_text = f"{problem_type} 문제"

        query_embedding = self.embedder.embed_text(query_text)

        search_results = self.qdrant_manager.search_similar_problems(
            problem_type=problem_type,
            query_embedding=query_embedding,
            limit=settings.rag_context_size,
            score_threshold=None,
        )

        similar_problems = [result["payload"] for result in search_results]

        logger.info(
            f"Retrieved {len(similar_problems)} similar problems for context via RAG",
            extra={
                "problem_type": problem_type,
                "count": len(similar_problems),
                "query": query_text,
            },
        )

        return similar_problems

    async def _generate_problem_with_llm(
        self,
        problem_type: ProblemType,
        similar_problems: list,
    ) -> Dict[str, Any]:
        """LLM을 사용하여 새 문제를 생성합니다."""
        if problem_type == ProblemType.CODE_REVIEW:
            system_prompt = CODE_REVIEW_SYSTEM_PROMPT
        else:
            system_prompt = INTENT_SYSTEM_PROMPT

        if self.use_dynamic_prompts:
            missing_topics = self.topic_analyzer.suggest_missing_topics(problem_type)
            target_difficulty = self.topic_analyzer.suggest_target_difficulty(
                problem_type
            )

            logger.info(
                f"Using dynamic prompt targeting missing topics",
                extra={
                    "problem_type": problem_type,
                    "missing_topics_count": len(missing_topics),
                    "target_difficulty": target_difficulty,
                },
            )

            if problem_type == ProblemType.CODE_REVIEW:
                user_prompt = get_dynamic_code_review_prompt(
                    similar_problems,
                    missing_topics=missing_topics,
                    target_difficulty=target_difficulty,
                )
            else:
                user_prompt = get_dynamic_intent_prompt(
                    similar_problems,
                    missing_topics=missing_topics,
                    target_difficulty=target_difficulty,
                )
        else:
            if problem_type == ProblemType.CODE_REVIEW:
                user_prompt = get_code_review_prompt(similar_problems)
            else:
                user_prompt = get_intent_prompt(similar_problems)

            logger.info(
                f"Using standard prompt",
                extra={"problem_type": problem_type},
            )

        logger.info(
            f"Calling LLM to generate {problem_type} problem",
            extra={"problem_type": problem_type, "context_size": len(similar_problems)},
        )

        generated_json = await self.gms_client.generate_json(
            prompt=user_prompt,
            system_prompt=system_prompt,
            temperature=settings.gms_temperature,
        )

        title = extract_title(generated_json)

        logger.info(
            f"LLM generated problem",
            extra={"problem_type": problem_type, "title": title},
        )

        return generated_json
