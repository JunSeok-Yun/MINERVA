"""프롬프트 헬퍼."""

from typing import Any, Dict, List


def format_similar_problems(problems: List[Dict[str, Any]], max_problems: int = 3) -> str:
    if not problems:
        return "(No similar problems provided)"

    formatted_problems = []

    for i, problem in enumerate(problems[:max_problems], 1):
        if "baseInfo" in problem:
            base_info = problem.get("baseInfo", {})
            title = base_info.get("title", "Untitled")
            description = base_info.get("description", "No description")
            code = problem.get("content", "No code")
            tags = ", ".join(base_info.get("tags", []))
        else:
            title = problem.get("title", "Untitled")
            description = problem.get("description", "No description")
            code = problem.get("code", "No code")
            tags = ""

        if len(code) > 500:
            code = code[:500] + "\n... (truncated)"

        formatted = f"""
Example {i}:
Title: {title}
Description: {description}
{f"Tags: {tags}" if tags else ""}
Code snippet: {code}
---"""
        formatted_problems.append(formatted)

    return "\n".join(formatted_problems)
