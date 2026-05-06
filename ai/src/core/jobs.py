"""문제 생성 작업 모듈.

문제 생성 작업을 실행합니다. 스케줄링은 외부 도구(cron 등)에서 처리합니다.
"""

from datetime import datetime

from config.settings import settings
from core.generator import ProblemGenerator, ProblemGenerationError
from models.enums import ProblemType
from utils.logger import get_logger

logger = get_logger(__name__)


async def _generate_problem_batch(
    problem_type: ProblemType,
    count: int,
    generator: ProblemGenerator,
    results: dict
) -> None:
    """문제 배치 생성 헬퍼 함수.

    Args:
        problem_type: 생성할 문제 타입
        count: 생성할 문제 개수
        generator: ProblemGenerator 인스턴스
        results: 결과를 저장할 딕셔너리
    """
    type_name = "Code Review" if problem_type == ProblemType.CODE_REVIEW else "Intent"

    for i in range(count):
        logger.info(f"Generating {type_name} problem {i + 1}/{count}")

        try:
            result = await generator.generate_and_submit_problem(problem_type)
            results[problem_type.value]["success"] += 1
            results[problem_type.value]["problems"].append(result)

            logger.info(
                f"{type_name} problem {i + 1} created successfully",
                extra={"title": result["title"]},
            )

        except ProblemGenerationError as e:
            results[problem_type.value]["failed"] += 1
            logger.error(
                f"Failed to generate {type_name} problem {i + 1}",
                extra={"error": str(e)},
            )


async def generate_problems():
    """문제 생성 작업.

    Code Review와 Intent 문제를 각각 설정된 수만큼 생성합니다.

    Returns:
        dict: 생성 결과
            - code_review: Code Review 문제 생성 결과
            - intent: Intent 문제 생성 결과

    Example:
        >>> await generate_problems()
    """
    logger.info(
        "Problem generation started",
        extra={
            "timestamp": datetime.now().isoformat(),
            "code_review_count": settings.code_review_count,
            "intent_count": settings.intent_count,
        },
    )

    results = {
        ProblemType.CODE_REVIEW.value: {"success": 0, "failed": 0, "problems": []},
        ProblemType.INTENT.value: {"success": 0, "failed": 0, "problems": []},
    }

    async with ProblemGenerator() as generator:
        await _generate_problem_batch(
            ProblemType.CODE_REVIEW,
            settings.code_review_count,
            generator,
            results
        )

        await _generate_problem_batch(
            ProblemType.INTENT,
            settings.intent_count,
            generator,
            results
        )

    # 결과 요약 로그
    logger.info(
        "Problem generation completed",
        extra={
            "code_review_success": results[ProblemType.CODE_REVIEW.value]["success"],
            "code_review_failed": results[ProblemType.CODE_REVIEW.value]["failed"],
            "intent_success": results[ProblemType.INTENT.value]["success"],
            "intent_failed": results[ProblemType.INTENT.value]["failed"],
            "total_success": results[ProblemType.CODE_REVIEW.value]["success"]
            + results[ProblemType.INTENT.value]["success"],
            "total_failed": results[ProblemType.CODE_REVIEW.value]["failed"]
            + results[ProblemType.INTENT.value]["failed"],
        },
    )

    return results
