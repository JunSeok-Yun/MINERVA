"""검증 유틸리티 모듈."""

from typing import Any, Dict

from models.enums import ProblemType
from models.problem_models import CodeReviewProblem, IntentProblem
from utils.logger import get_logger

logger = get_logger(__name__)


def validate_code_review_problem(problem_data: Dict[str, Any]) -> CodeReviewProblem:
    """Code Review 문제 데이터를 검증합니다.

    Args:
        problem_data: 검증할 문제 데이터

    Returns:
        CodeReviewProblem: 검증된 문제 객체

    Raises:
        ValueError: 검증 실패 시

    Example:
        >>> problem_data = {
        ...     "baseInfo": {
        ...         "problemType": "CODE_REVIEW",
        ...         "title": "Test Problem",
        ...         "description": "Find the bug",
        ...         "tags": ["bug"]
        ...     },
        ...     "content": "```python\\ndef test(): pass\\n```",
        ...     "language": "PYTHON",
        ...     "correctCount": 1,
        ...     "answers": [{"answerNumber": 1, "answer": "Line 1 has a bug",
        ...                  "startLine": 1, "endLine": 1, "isCore": True}]
        ... }
        >>> validated = validate_code_review_problem(problem_data)
    """
    try:
        validated = CodeReviewProblem(**problem_data)
        logger.debug(
            "Code review problem validated successfully",
            extra={"title": validated.baseInfo.title},
        )
        return validated
    except Exception as e:
        logger.error(
            "Code review problem validation failed",
            extra={"error": str(e), "problem_data": problem_data},
        )
        raise ValueError(f"Invalid code review problem: {str(e)}") from e


def validate_intent_problem(problem_data: Dict[str, Any]) -> IntentProblem:
    """Intent 문제 데이터를 검증합니다.

    Args:
        problem_data: 검증할 문제 데이터

    Returns:
        IntentProblem: 검증된 문제 객체

    Raises:
        ValueError: 검증 실패 시

    Example:
        >>> problem_data = {
        ...     "baseInfo": {
        ...         "problemType": "INTENT",
        ...         "title": "Factorial Function",
        ...         "description": "What does this code do?",
        ...         "tags": ["recursion"]
        ...     },
        ...     "content": "```python\\ndef factorial(n): return 1 if n <= 1 else n * factorial(n-1)\\n```",
        ...     "language": "PYTHON",
        ...     "answers": [{"questionNumber": 0, "question": "What does this function do?",
        ...                  "answer": "This calculates factorial recursively",
        ...                  "startLine": 1, "endLine": 1}]
        ... }
        >>> validated = validate_intent_problem(problem_data)
    """
    try:
        validated = IntentProblem(**problem_data)
        logger.debug(
            "Intent problem validated successfully", extra={"title": validated.baseInfo.title}
        )
        return validated
    except Exception as e:
        logger.error(
            "Intent problem validation failed",
            extra={"error": str(e), "problem_data": problem_data},
        )
        raise ValueError(f"Invalid intent problem: {str(e)}") from e


def validate_problem_by_type(
    problem_type: ProblemType, problem_data: Dict[str, Any]
) -> CodeReviewProblem | IntentProblem:
    """문제 타입에 따라 적절한 검증을 수행합니다.

    Args:
        problem_type: 문제 타입
        problem_data: 검증할 문제 데이터

    Returns:
        CodeReviewProblem | IntentProblem: 검증된 문제 객체

    Raises:
        ValueError: 검증 실패 또는 잘못된 problem_type

    Example:
        >>> validated = validate_problem_by_type(ProblemType.CODE_REVIEW, problem_data)
    """
    if problem_type == ProblemType.CODE_REVIEW:
        return validate_code_review_problem(problem_data)
    elif problem_type == ProblemType.INTENT:
        return validate_intent_problem(problem_data)
    else:
        raise ValueError(
            f"Invalid problem_type: {problem_type}. Must be ProblemType.CODE_REVIEW or ProblemType.INTENT"
        )
