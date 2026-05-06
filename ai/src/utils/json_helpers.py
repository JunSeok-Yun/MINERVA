"""JSON 처리 유틸리티"""


def clean_json_text(text: str) -> str:
    """JSON 마크다운 제거"""
    text = text.strip()

    if text.startswith("```json"):
        text = text[7:]
    elif text.startswith("```"):
        text = text[3:]

    if text.endswith("```"):
        text = text[:-3]

    return text.strip()
