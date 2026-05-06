"""API 공통 유틸."""


class ProblemAPIError(Exception):
    pass


def get_problem_endpoint(problem_type: str, suffix: str = "") -> str:
    """problem_type을 endpoint 형식으로 변환."""
    endpoint_type = problem_type.replace("_", "-")
    return f"/problems/{endpoint_type}{suffix}"


def validate_problem_type(problem_type: str) -> None:
    """problem_type이 유효한지 검증."""
    from models.enums import ProblemType as ProblemTypeEnum

    valid_types = [pt.value for pt in ProblemTypeEnum]
    if problem_type not in valid_types:
        raise ValueError(
            f"Invalid problem_type: {problem_type}. "
            f"Must be one of {valid_types}"
        )
