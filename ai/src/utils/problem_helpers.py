"""문제 데이터 처리 공통 유틸."""

from typing import Any, Dict

from models.enums import ProblemType


def get_solutions_key(problem_type: ProblemType) -> str:
    """problem_type에 맞는 solutions 키 반환."""
    return f"{problem_type.value.replace('_', '')}_solutions"


def extract_title(problem: Dict[str, Any]) -> str:
    """문제에서 title 추출 (여러 위치 시도)."""
    if "baseInfo" in problem:
        return problem["baseInfo"].get("title", "Untitled")
    return problem.get("title", "Untitled")


def extract_problem_content(
    problem: Dict[str, Any], problem_type: ProblemType, max_length: int = 500
) -> str:
    """problem_type에 맞게 내용 추출."""
    if problem_type == ProblemType.CODE_REVIEW:
        content = problem.get("content", "")
    else:
        content = problem.get("baseInfo", {}).get("description", "")

    return content[:max_length] if content else ""


def extract_problem_id(problem: Dict[str, Any]) -> str:
    """문제에서 ID 추출 (여러 필드 시도 후 문자열로 변환)."""
    problem_id = problem.get("problemId") or problem.get("id")
    return str(problem_id) if problem_id else ""
