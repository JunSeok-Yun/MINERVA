"""AI 검증 모듈."""

import json
from typing import Any, Dict, List
from models.enums import ProblemType

from config.settings import settings
from core.llm.gms_client import GMSClient
from utils.json_helpers import clean_json_text
from utils.logger import get_logger
from utils.problem_helpers import extract_problem_content

logger = get_logger(__name__)


class AIValidator:
    def __init__(self, gms_client: GMSClient):
        self.gms_client = gms_client

    async def validate_problem(
        self,
        problem: Dict[str, Any],
        problem_type: ProblemType,
    ) -> bool:
        """여러 AI 모델로 답안 검증. 평균 점수가 임계값 이상이면 통과."""
        logger.info(
            "Validating problem with multiple AI models",
            extra={"problem_type": problem_type},
        )

        answers = problem.get("answers", [])
        if not answers:
            logger.warning("No answers found in problem, skipping AI validation")
            return True

        problem_content = extract_problem_content(
            problem, problem_type, settings.problem_content_max_length
        )
        answers_text = self._format_answers(answers)

        ai_instances = self._get_enabled_ai_instances()
        if not ai_instances:
            logger.warning("All AI validation models are disabled, skipping validation")
            return True

        all_scores = []
        for ai in ai_instances:
            score = await self._validate_with_ai(
                ai["name"], ai["method"], problem_content, answers_text, len(answers)
            )
            if score is not None:
                all_scores.append(score)

        if not all_scores:
            logger.warning("No AI validation scores available, defaulting to pass")
            return True

        overall_avg = sum(all_scores) / len(all_scores)
        threshold = settings.ai_validation_threshold

        logger.info(
            f"Overall AI validation score: {overall_avg:.2f}/10 (threshold: {threshold})",
            extra={
                "overall_average": overall_avg,
                "threshold": threshold,
                "passed": overall_avg >= threshold,
            },
        )

        return overall_avg >= threshold

    def _format_answers(self, answers: list) -> str:
        answers_text = ""
        max_len = settings.ai_validation_answer_max_length
        for i, answer in enumerate(answers, 1):
            answer_content = (
                answer.get("answer", "")[:max_len]
                if isinstance(answer, dict)
                else str(answer)[:max_len]
            )
            answers_text += f"\n답안 {i}:\n{answer_content}...\n"
        return answers_text

    def _get_enabled_ai_instances(self) -> list:
        ai_instances = []
        if settings.enable_ai_validation_gpt:
            ai_instances.append({"name": "GPT", "method": "gpt"})
        if settings.enable_ai_validation_gemini:
            ai_instances.append({"name": "Gemini", "method": "gemini"})
        if settings.enable_ai_validation_claude:
            ai_instances.append({"name": "Claude", "method": "claude"})
        return ai_instances

    async def _validate_with_ai(
        self,
        instance_name: str,
        method: str,
        problem_content: str,
        answers_text: str,
        answer_count: int,
    ) -> int | None:
        logger.info(
            f"Validating with {instance_name}",
            extra={"ai_model": instance_name},
        )

        validation_prompt = f"""다음 코드 리뷰 문제의 답안들을 평가하세요.

문제 코드:
{problem_content}...

{answers_text}

위 {answer_count}개 답안의 전체적인 품질을 1-10점으로 평가하고 JSON으로 출력하세요:
{{
    "score": 8,
    "reason": "답안들의 품질에 대한 종합 평가"
}}

JSON만 출력하세요."""

        try:
            if method == "gemini":
                response = await self.gms_client.chat_completion_gemini(
                    prompt=validation_prompt,
                    system_prompt="You are an expert code reviewer.",
                )
            elif method == "claude":
                response = await self.gms_client.chat_completion_claude(
                    prompt=validation_prompt,
                    system_prompt="You are an expert code reviewer.",
                )
            else:
                response = await self.gms_client.chat_completion(
                    messages=[
                        {
                            "role": "developer",
                            "content": "You are an expert code reviewer.",
                        },
                        {"role": "user", "content": validation_prompt},
                    ]
                )

            content = (
                response.get("choices", [{}])[0]
                .get("message", {})
                .get("content", "")
            )

            content = clean_json_text(content)
            evaluation = json.loads(content)
            score = evaluation.get("score", 0)
            reason = evaluation.get("reason", "N/A")

            logger.info(
                f"{instance_name} validation score: {score}/10",
                extra={
                    "ai_model": instance_name,
                    "score": score,
                    "reason": reason[:50],
                },
            )

            return score

        except (json.JSONDecodeError, KeyError, ValueError) as e:
            logger.warning(
                f"{instance_name} validation failed: Response parsing error, using default score",
                extra={
                    "ai_model": instance_name,
                    "error": str(e)[:100],
                    "error_type": type(e).__name__,
                },
            )
            return settings.ai_validation_default_score
        except Exception as e:
            logger.exception(
                f"{instance_name} validation failed: Unexpected error, using default score",
                extra={
                    "ai_model": instance_name,
                    "error_type": type(e).__name__,
                },
            )
            return settings.ai_validation_default_score
