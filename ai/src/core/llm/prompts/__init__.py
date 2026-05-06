"""프롬프트 템플릿 모듈."""

from core.llm.prompts.code_review import (
    CODE_REVIEW_SYSTEM_PROMPT,
    get_code_review_prompt,
    get_dynamic_code_review_prompt,
)
from core.llm.prompts.intent import (
    INTENT_SYSTEM_PROMPT,
    get_dynamic_intent_prompt,
    get_intent_prompt,
)

__all__ = [
    "CODE_REVIEW_SYSTEM_PROMPT",
    "INTENT_SYSTEM_PROMPT",
    "get_code_review_prompt",
    "get_intent_prompt",
    "get_dynamic_code_review_prompt",
    "get_dynamic_intent_prompt",
]
