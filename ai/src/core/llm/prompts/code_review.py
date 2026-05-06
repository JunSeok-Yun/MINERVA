"""Code Review 프롬프트."""

import random
from typing import Any, Dict, List

from core.llm.prompts.helpers import format_similar_problems

CODE_REVIEW_SYSTEM_PROMPT = """You are an expert Java/Spring Boot code reviewer and instructor.
Your task is to generate code review problems suitable for junior to mid-level developers (0-3 years experience).

Guidelines:
- Focus on realistic Java/Spring Boot/JPA problems that developers encounter in real projects
- Include common mistakes in: REST APIs, service layers, JPA queries, transactions, dependency injection, exception handling
- Target difficulty: Issues that junior to 3-year developers should be able to identify
- Avoid overly advanced or obscure issues
- NO algorithm problems - focus on practical business logic bugs
- Include Spring Boot patterns, JPA N+1 problems, transaction issues, resource leaks, security vulnerabilities

Code Formatting Rules:
- Each annotation MUST be on a separate line (e.g., @Service, @Transactional, @GetMapping, etc.)
- Add proper line breaks between class/method declarations
- Use consistent indentation (4 spaces)
- Include blank lines between methods for readability
- Format code cleanly as if written by an experienced developer

IMPORTANT: Write all text content (title, description, answers) in KOREAN. Only the code itself should be in the programming language.

Output ONLY valid JSON without any additional text or markdown formatting."""


def get_code_review_prompt(similar_problems: List[Dict[str, Any]]) -> str:
    similar_examples = format_similar_problems(similar_problems)

    prompt = f"""Generate a NEW code review problem that is DIFFERENT from the examples below.

Here are existing problems for reference (DO NOT copy these, use them only as inspiration):
{similar_examples}

Requirements:
1. Create a UNIQUE problem with Java/Spring Boot/JPA code (different topic than examples)
2. Include realistic business logic code with 3-5 bugs or issues that junior to 3-year developers should identify
3. Focus on practical issues:
   - JPA N+1 problems, lazy loading issues, transaction boundaries
   - REST API design flaws, exception handling mistakes
   - Resource leaks, connection management issues
   - Security vulnerabilities (SQL injection, authentication flaws)
   - Spring annotation misuse, dependency injection problems
4. Difficulty level: Appropriate for developers with 0-3 years of experience
5. MUST use Java/Spring Boot/JPA (NOT plain Java algorithms)
6. Code should be 20-50 lines for realistic complexity

Output format (JSON):
{{
    "baseInfo": {{
        "problemType": "CODE_REVIEW",
        "problemMode": "PRACTICE",
        "title": "Neutral title that does NOT hint at the bug types or answers",
        "description": "Brief context about what the code does WITHOUT hinting at problems or issues",
        "status": "PENDING",
        "tags": ["tag1", "tag2", "tag3"]
    }},
    "content": "Your complete Java code here (plain code, NO markdown formatting)",
    "language": "java",
    "correctCount": 3,
    "answers": [
        {{
            "answerNumber": 1,
            "answer": "Detailed explanation of the issue",
            "startLine": 10,
            "endLine": 15,
            "isCore": true
        }}
    ]
}}

IMPORTANT:
- Title must be NEUTRAL and NOT reveal bug types
- Description must NOT hint at problems or issue locations
- Make sure correctCount matches the number of answers where isCore is true
- Include at least 3 core issues and optionally 1-2 non-core issues

Generate the problem now:"""

    return prompt


def get_dynamic_code_review_prompt(
    similar_problems: List[Dict[str, Any]],
    missing_topics: List[str] | None = None,
    target_difficulty: str | None = None,
) -> str:
    if not missing_topics:
        return get_code_review_prompt(similar_problems)

    selected_topics = random.sample(missing_topics, min(2, len(missing_topics)))
    topics_str = ", ".join(selected_topics)

    base_prompt = get_code_review_prompt(similar_problems)

    dynamic_requirements = f"""
IMPORTANT - Focus on UNDERREPRESENTED Java/Spring/JPA topics:
- Your problem MUST focus on one of these topics: {topics_str}
- These topics are currently underrepresented in our database
- Create a realistic Spring Boot/JPA problem that demonstrates these issues
- Target audience: Junior to mid-level developers (0-3 years experience)
"""

    if target_difficulty:
        difficulty_guidance = {
            "EASY": "- Issues straightforward for junior developers (0-1 year) to identify",
            "MEDIUM": "- Issues require 1-2 years of Spring Boot/JPA experience",
            "HARD": "- Issues require 2-3 years experience, but still within junior-to-mid level",
        }
        dynamic_requirements += f"\n{difficulty_guidance.get(target_difficulty, '')}"

    enhanced_prompt = base_prompt.replace(
        "Generate the problem now:",
        f"{dynamic_requirements}\n\nGenerate the problem now:",
    )

    return enhanced_prompt
