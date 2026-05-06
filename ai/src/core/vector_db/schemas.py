"""Qdrant 벡터 DB 스키마 정의 모듈.

벡터 DB에 저장될 데이터 구조를 정의합니다.
"""

from datetime import datetime
from typing import Any, Dict

from qdrant_client.models import Distance, VectorParams

from config.settings import settings
from models.enums import ProblemType


def get_collection_config(problem_type: ProblemType) -> Dict[str, Any]:
    """컬렉션 설정 반환."""
    collection_name = settings.get_qdrant_collection_name(problem_type)

    return {
        "collection_name": collection_name,
        "vectors_config": VectorParams(
            size=settings.vector_dimension,  # 768 (MPNet)
            distance=Distance.COSINE,  # 코사인 유사도
        ),
    }


def create_problem_payload(
    problem_id: str | int,
    title: str,
    description: str,
    code: str,
    created_at: datetime | None = None,
    **metadata,
) -> Dict[str, Any]:
    """Qdrant에 저장할 문제 페이로드 생성."""
    if created_at is None:
        created_at = datetime.now()

    payload = {
        "problem_id": str(problem_id),
        "title": title,
        "description": description,
        "code": code,
        "created_at": created_at.isoformat(),
        **metadata,  # 추가 메타데이터 (tags, difficulty 등)
    }

    return payload
