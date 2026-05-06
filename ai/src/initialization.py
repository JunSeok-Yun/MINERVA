"""시스템 초기화."""

from api.problem_api_client import ProblemAPIClient
from config.settings import settings
from core.embeddings.embedder import get_embedder
from core.llm.problem_analyzer import ProblemAnalyzer
from core.vector_db.qdrant_manager import QdrantManager
from models.enums import ProblemType
from utils.logger import get_logger
from utils.problem_helpers import extract_problem_id, extract_title, get_solutions_key

logger = get_logger(__name__)


async def _get_existing_problem_ids(
    qdrant_manager: QdrantManager, problem_type: ProblemType
) -> set:
    """Qdrant에서 기존 문제 ID 가져오기."""
    existing_problem_ids = set()
    try:
        collection_name = qdrant_manager.collection_names[problem_type]

        next_offset = None
        while True:
            scroll_result = qdrant_manager.client.scroll(
                collection_name=collection_name,
                limit=settings.qdrant_scroll_limit,
                offset=next_offset,
                with_payload=True,
                with_vectors=False,
            )

            points, next_offset = scroll_result

            for point in points:
                if point.payload and "problem_id" in point.payload:
                    pid = str(point.payload["problem_id"])
                    existing_problem_ids.add(pid)

            if next_offset is None:
                break

        logger.info(
            f"Found {len(existing_problem_ids)} existing problems in Qdrant",
            extra={"problem_type": problem_type, "existing_count": len(existing_problem_ids)},
        )
    except Exception as e:
        logger.warning(
            f"Failed to fetch existing problem IDs from Qdrant: {e}",
            extra={"error": str(e)},
        )

    return existing_problem_ids


async def _process_single_problem(
    problem: dict,
    problem_type: ProblemType,
    problem_client: ProblemAPIClient,
    analyzer: ProblemAnalyzer,
    embedder,
    qdrant_manager: QdrantManager,
) -> bool:
    """단일 문제 처리 (분석, 임베딩, 저장). 성공 시 True 반환."""
    problem_id = extract_problem_id(problem)

    try:
        problem_detail_response = await problem_client.fetch_problem_detail_by_type(
            problem_type, problem_id
        )
        problem_detail = problem_detail_response.get("data", {})

        solutions_response = await problem_client.fetch_solutions_by_type(
            problem_type, problem_id
        )
        solutions_data = solutions_response.get("data", {})

        solutions_key = get_solutions_key(problem_type)
        answers = solutions_data.get(solutions_key, [])

        problem_with_solutions = {
            **problem_detail,
            "answers": answers,
        }

        analysis = await analyzer.analyze_problem(problem_with_solutions)

        logger.info(
            f"Problem analyzed",
            extra={
                "problem_id": problem_id,
                "primary_category": analysis.get("primary_category"),
                "difficulty": analysis.get("difficulty"),
            },
        )

        analysis_text = analyzer.create_analysis_embedding_text(analysis)
        embedding = embedder.embed_text(analysis_text)

        minimal_data = {
            "problem_id": problem_id,
            "title": extract_title(problem_detail),
            "problem_no": problem_detail.get("problemNo"),
            "analysis_text": analysis_text,
            "analysis": {
                "primary_category": analysis.get("primary_category"),
                "secondary_categories": analysis.get("secondary_categories", []),
                "difficulty": analysis.get("difficulty"),
                "keywords": analysis.get("keywords", []),
                "summary": analysis.get("summary"),
            },
        }

        point_id = qdrant_manager.upsert_problem(
            problem_type=problem_type,
            embedding=embedding,
            problem_data=minimal_data,
            problem_id=problem_id,
        )

        logger.info(
            f"Problem stored in Qdrant",
            extra={"problem_id": problem_id, "point_id": point_id},
        )

        return True

    except Exception as e:
        logger.error(
            f"Failed to process problem {problem_id}",
            extra={"problem_id": problem_id, "error": str(e)},
        )
        return False


async def load_initial_problems_to_qdrant(
    qdrant_manager: QdrantManager,
):
    logger.info("Loading initial problems to Qdrant")

    embedder = get_embedder()

    async with ProblemAPIClient() as problem_client, ProblemAnalyzer() as analyzer:
        for problem_type in [ProblemType.CODE_REVIEW, ProblemType.INTENT]:
            logger.info(f"Fetching {problem_type} problems from Problem API...")

            try:
                problems = await problem_client.fetch_approved_problems_by_type(
                    problem_type
                )

                logger.info(
                    f"Fetched {len(problems)} {problem_type} problems",
                    extra={"problem_type": problem_type, "count": len(problems)},
                )

                existing_problem_ids = await _get_existing_problem_ids(
                    qdrant_manager, problem_type
                )

                new_problems_count = 0
                skipped_problems_count = 0

                for i, problem in enumerate(problems, 1):
                    problem_id = extract_problem_id(problem)
                    title = extract_title(problem)

                    if problem_id in existing_problem_ids:
                        skipped_problems_count += 1
                        logger.debug(
                            f"Skipping already existing problem: {title}",
                            extra={"problem_id": problem_id, "title": title},
                        )
                        continue

                    logger.info(
                        f"Processing {problem_type} problem {i}/{len(problems)}: {title}",
                        extra={
                            "problem_id": problem_id,
                            "title": title,
                            "progress": f"{i}/{len(problems)}",
                        },
                    )

                    success = await _process_single_problem(
                        problem,
                        problem_type,
                        problem_client,
                        analyzer,
                        embedder,
                        qdrant_manager,
                    )

                    if success:
                        new_problems_count += 1

                logger.info(
                    f"Processed {problem_type} problems",
                    extra={
                        "problem_type": problem_type,
                        "new_problems": new_problems_count,
                        "skipped_problems": skipped_problems_count,
                        "total_fetched": len(problems),
                    },
                )

            except Exception as e:
                logger.error(
                    f"Failed to fetch {problem_type} problems",
                    extra={"problem_type": problem_type, "error": str(e)},
                )

    for problem_type in [ProblemType.CODE_REVIEW, ProblemType.INTENT]:
        info = qdrant_manager.get_collection_info(problem_type)
        logger.info(
            f"Qdrant collection loaded: {problem_type}",
            extra={
                "collection": info["collection_name"],
                "vectors_count": info["vectors_count"],
            },
        )

    logger.info("Initial problems loading completed")


async def initialize_system():
    logger.info(
        "Initializing RAG problem generation system",
        extra={
            "app_name": settings.app_name,
            "version": settings.app_version,
            "environment": settings.environment,
        },
    )

    try:
        qdrant_manager = QdrantManager()
        qdrant_manager.create_collections()

        for problem_type in [ProblemType.CODE_REVIEW, ProblemType.INTENT]:
            info = qdrant_manager.get_collection_info(problem_type)
            vectors_count = info["vectors_count"] or 0

            logger.info(
                f"Qdrant collection: {problem_type.value} - vectors={vectors_count}, points={info.get('points_count', 0)}",
                extra={
                    "collection": info["collection_name"],
                    "vectors_count": vectors_count,
                },
            )

        logger.info("🔄 Checking Problem API for new problems and updating Qdrant")
        await load_initial_problems_to_qdrant(qdrant_manager)

        logger.info("🔄 Retrying pending problems submission")
        from core.generator import ProblemGenerator

        async with ProblemGenerator() as generator:
            retry_result = await generator.retry_pending_problems()
            if retry_result["total"] > 0:
                logger.info(
                    f"Pending problems retry: {retry_result['success']}/{retry_result['total']} succeeded",
                    extra=retry_result,
                )

    except Exception as e:
        logger.error(
            "Failed to initialize Qdrant",
            extra={"error": str(e)},
        )
        raise

    logger.info("System initialization completed")
