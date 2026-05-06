"""Intent 프롬프트."""

import random
from typing import Any, Dict, List

from core.llm.prompts.helpers import format_similar_problems

INTENT_SYSTEM_PROMPT = """You are an expert Java/Spring Boot instructor specializing in practical code comprehension.
Your task is to generate problems that test students' ability to understand Java, Spring Boot, and JPA code patterns.

Guidelines:
- Create problems based on real-world Java/Spring Boot/JPA scenarios (NOT algorithms)
- Focus on practical business logic, API development, database operations, and framework usage
- Questions should ask "Why was this method used?", "What problem does this code have?", or "How does this pattern work?"
- Include Spring annotations, JPA entities, service layers, REST controllers, etc.
- Provide clear explanations about framework behavior and best practices
- NO algorithm problems (sorting, searching, recursion, etc.)

Code Formatting Rules:
- Each annotation MUST be on a separate line
- Add proper line breaks between class/method declarations
- Use consistent indentation (4 spaces)
- Include blank lines between methods for readability

IMPORTANT: Write all text content (title, description, question, modelAnswer) in KOREAN. Only the code itself should be in the programming language.

Output ONLY valid JSON without any additional text or markdown formatting."""


def get_intent_prompt(similar_problems: List[Dict[str, Any]]) -> str:
    similar_examples = format_similar_problems(similar_problems)

    prompt = f"""Generate a NEW code comprehension problem that is DIFFERENT from the examples below.

Here are existing problems for reference (DO NOT copy these, use them only as inspiration):
{similar_examples}

Requirements:
1. Create a UNIQUE problem with Java/Spring Boot/JPA code (NOT algorithms)
2. Include realistic business logic code
3. The code should be complete and functional
4. Focus on practical questions about framework usage and patterns
5. MUST use Java/Spring Boot/JPA (NO algorithm problems)
6. Code should be 15-40 lines for realistic complexity

Output format (JSON):
{{
    "baseInfo": {{
        "problemType": "INTENT",
        "problemMode": "PRACTICE",
        "title": "Neutral title about Java/Spring/JPA code",
        "description": "Brief neutral description",
        "status": "PENDING",
        "tags": ["tag1", "tag2", "tag3"]
    }},
    "content": "Your complete, working Java code here (plain code, NO markdown formatting)",
    "language": "java",
    "answers": [
        {{
            "questionNumber": 0,
            "question": "Practical question about the code",
            "answer": "Detailed explanation",
            "startLine": 1,
            "endLine": 10
        }}
    ]
}}

IMPORTANT:
- Title must be NEUTRAL
- Questions should be practical about framework usage
- Each answer should be comprehensive (100-300 words)

Generate the problem now:"""

    return prompt


def get_dynamic_intent_prompt(
    similar_problems: List[Dict[str, Any]],
    missing_topics: List[str] | None = None,
    target_difficulty: str | None = None,
) -> str:
    if not missing_topics:
        return get_intent_prompt(similar_problems)

    selected_topics = random.sample(missing_topics, min(2, len(missing_topics)))
    topics_str = ", ".join(selected_topics)

    base_prompt = get_intent_prompt(similar_problems)

    dynamic_requirements = f"""
IMPORTANT - Focus on UNDERREPRESENTED Java/Spring/JPA concepts:
- Your problem MUST demonstrate one of these concepts: {topics_str}
- These concepts are currently underrepresented in our database
- Create practical Spring Boot/JPA code that illustrates these concepts
- NO algorithms - focus on framework features and patterns
"""

    if target_difficulty:
        difficulty_guidance = {
            "EASY": "- Use simple, straightforward code that beginners can understand",
            "MEDIUM": "- Use moderately complex code requiring intermediate analysis",
            "HARD": "- Use complex code with non-obvious behavior requiring deep analysis",
        }
        dynamic_requirements += f"\n{difficulty_guidance.get(target_difficulty, '')}"

    enhanced_prompt = base_prompt.replace(
        "Generate the problem now:",
        f"{dynamic_requirements}\n\nGenerate the problem now:",
    )

    return enhanced_prompt
