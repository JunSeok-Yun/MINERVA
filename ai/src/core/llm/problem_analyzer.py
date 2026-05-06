"""문제 유형 분석 모듈.

생성된 문제를 LLM으로 분석하여 어떤 유형의 문제인지 파악합니다.
"""

import json
from typing import Any, Dict

from core.llm.gms_client import GMSClient
from utils.logger import get_logger

logger = get_logger(__name__)


PROBLEM_ANALYZER_SYSTEM_PROMPT = """You are an expert programming problem analyst.
Your task is to analyze a given code problem and categorize it by identifying:
1. Primary bug/issue type
2. Programming concepts involved
3. Key characteristics

Be precise and specific in your analysis."""


PROBLEM_ANALYZER_USER_PROMPT = """Analyze the following code problem and provide a structured categorization.

Problem Title: {title}
Problem Description: {description}

Code:
{code}

Issues/Solutions:
{solutions}

Provide your analysis in the following JSON format:
{{
    "primary_category": "One of: NullPointerException, ConcurrentModification, ResourceLeak, SecurityVulnerability, LogicError, PerformanceIssue, CodeSmell, etc.",
    "secondary_categories": ["Additional relevant categories"],
    "programming_concepts": ["List of key concepts: threading, collections, I/O, networking, etc."],
    "difficulty": "EASY|MEDIUM|HARD",
    "keywords": ["Specific technical keywords related to this problem"],
    "summary": "A brief 1-sentence summary of what this problem tests"
}}

Output ONLY valid JSON without any markdown or additional text."""


class ProblemAnalyzer:
    """LLM 기반 문제 유형 분석 클래스."""

    def __init__(self):
        """ProblemAnalyzer 초기화."""
        self.llm_client: GMSClient | None = None
        logger.info("ProblemAnalyzer initialized")

    async def __aenter__(self):
        """비동기 컨텍스트 매니저 진입."""
        self.llm_client = GMSClient()
        await self.llm_client.__aenter__()
        return self

    async def __aexit__(self, exc_type, exc_val, exc_tb):
        """비동기 컨텍스트 매니저 종료."""
        if self.llm_client:
            await self.llm_client.__aexit__(exc_type, exc_val, exc_tb)

    def _format_problem_for_analysis(
        self, problem_data: Dict[str, Any]
    ) -> Dict[str, str]:
        """문제 데이터 포맷팅."""
        base_info = problem_data.get("baseInfo", {})
        title = base_info.get("title", "Untitled")
        description = base_info.get("description", "No description")
        code = problem_data.get("content", "")

        # 답안 정보 포맷팅
        answers = problem_data.get("answers", [])
        solutions_text = []
        for i, ans in enumerate(answers, 1):
            answer_text = ans.get("answer", "")
            is_core = ans.get("isCore", False)
            core_marker = "[CORE]" if is_core else "[MINOR]"
            solutions_text.append(f"{i}. {core_marker} {answer_text}")

        solutions = "\n".join(solutions_text) if solutions_text else "No solutions"

        return {
            "title": title,
            "description": description,
            "code": code,
            "solutions": solutions,
        }

    async def analyze_problem(
        self, problem_data: Dict[str, Any]
    ) -> Dict[str, Any]:
        """문제 유형, 카테고리, 난이도 분석."""
        if not self.llm_client:
            raise RuntimeError("ProblemAnalyzer must be used within async context")

        # 1. 문제 데이터 포맷팅
        formatted = self._format_problem_for_analysis(problem_data)

        # 2. 프롬프트 생성
        user_prompt = PROBLEM_ANALYZER_USER_PROMPT.format(**formatted)

        logger.info(
            "Analyzing problem",
            extra={
                "title": formatted["title"],
                "code_length": len(formatted["code"]),
            },
        )

        # 3. LLM 호출
        messages = [
            {"role": "developer", "content": PROBLEM_ANALYZER_SYSTEM_PROMPT},
            {"role": "user", "content": user_prompt},
        ]

        response = await self.llm_client.chat_completion(
            messages=messages,
            # Note: GMS API는 temperature=1만 지원 (기본값 사용)
        )

        # 4. 응답에서 content 추출
        content = response.get("choices", [{}])[0].get("message", {}).get("content", "")

        # 5. 응답 파싱
        try:
            analysis = json.loads(content)

            logger.info(
                "Problem analysis completed",
                extra={
                    "title": formatted["title"],
                    "primary_category": analysis.get("primary_category"),
                    "difficulty": analysis.get("difficulty"),
                    "concepts_count": len(analysis.get("programming_concepts", [])),
                },
            )

            return analysis

        except json.JSONDecodeError as e:
            logger.error(
                f"Failed to parse LLM analysis response: {e}",
                extra={"response": content[:200]},
            )
            raise ValueError(f"Invalid JSON response from LLM: {e}") from e

    def create_analysis_embedding_text(
        self, analysis: Dict[str, Any]
    ) -> str:
        """분석 결과를 임베딩용 텍스트로 변환."""
        primary = analysis.get("primary_category", "")
        secondary = ", ".join(analysis.get("secondary_categories", []))
        concepts = ", ".join(analysis.get("programming_concepts", []))
        keywords = ", ".join(analysis.get("keywords", []))
        summary = analysis.get("summary", "")

        text = f"""
Problem Type: {primary}
Related Types: {secondary}
Programming Concepts: {concepts}
Keywords: {keywords}
Summary: {summary}
        """.strip()

        return text
