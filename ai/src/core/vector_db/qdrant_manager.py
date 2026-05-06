import uuid
from datetime import datetime
from typing import Any, Dict, List

from qdrant_client import QdrantClient
from qdrant_client.models import PointStruct

from config.settings import settings
from core.vector_db.schemas import get_collection_config, create_problem_payload
from models.enums import ProblemType
from utils.logger import get_logger

logger = get_logger(__name__)


class QdrantManager:
    def __init__(self):
        """QdrantManager 초기화."""
        # ProblemType enum 자체를 키로 사용
        self.collection_names = {
            ProblemType.CODE_REVIEW: settings.get_qdrant_collection_name(ProblemType.CODE_REVIEW),
            ProblemType.INTENT: settings.get_qdrant_collection_name(ProblemType.INTENT),
        }

        self.client = QdrantClient(
            url=settings.qdrant_url,
            timeout=settings.qdrant_timeout,
            prefer_grpc=False,
        )

        logger.info(
            "QdrantManager initialized",
            extra={"url": settings.qdrant_url, "collections": self.collection_names}
        )

    def create_collections(self) -> None:
        """필요한 컬렉션 생성 (이미 존재하면 건너뜀)."""
        for problem_type in ProblemType:
            config = get_collection_config(problem_type)
            collection_name = config["collection_name"]

            # 컬렉션이 이미 존재하는지 확인
            if self.client.collection_exists(collection_name):
                logger.info(
                    f"Collection already exists: {collection_name}",
                    extra={"collection": collection_name},
                )
                continue

            # 컬렉션 생성
            self.client.create_collection(
                collection_name=collection_name,
                vectors_config=config["vectors_config"],
            )

            logger.info(
                f"Collection created: {collection_name}",
                extra={
                    "collection": collection_name,
                    "vector_size": config["vectors_config"].size,
                },
            )

    def upsert_problem(
        self,
        problem_type: ProblemType,
        embedding: List[float],
        problem_data: Dict[str, Any],
        problem_id: str | int | None = None,
    ) -> str:
        """문제 임베딩을 Qdrant에 저장."""
        # 검증
        if problem_type not in self.collection_names:
            raise ValueError(
                f"Invalid problem_type: {problem_type}. "
                f"Must be one of {list(self.collection_names.keys())}"
            )

        if len(embedding) != settings.vector_dimension:
            raise ValueError(
                f"Invalid embedding dimension: expected {settings.vector_dimension}, "
                f"got {len(embedding)}"
            )

        collection_name = self.collection_names[problem_type]

        # 고유 포인트 ID 생성 (UUID 사용)
        point_id = str(uuid.uuid4())

        # problem_data에 이미 정제된 데이터가 있으면 그대로 사용
        if "analysis_text" in problem_data:
            # 최소 데이터 구조 (분석 결과 + 기본 정보)
            payload = {
                "problem_id": str(problem_id) if problem_id else problem_data.get("problem_id", "unknown"),
                "title": problem_data.get("title", "Untitled"),
                "problem_no": problem_data.get("problem_no"),
                "analysis_text": problem_data.get("analysis_text", ""),
                "created_at": datetime.now().isoformat(),
            }
            # analysis 필드 추가
            if "analysis" in problem_data:
                payload["analysis"] = problem_data["analysis"]

        # 새로운 구조에서 메타데이터 추출 (하위 호환성)
        elif "baseInfo" in problem_data:
            base_info = problem_data.get("baseInfo", {})
            title = base_info.get("title", "Untitled")
            description = base_info.get("description", "")
            code = problem_data.get("content", "")
            tags = base_info.get("tags", [])

            # 페이로드 생성
            payload = {
                "problem_id": str(problem_id) if problem_id else "unknown",
                "title": title,
                "description": description,
                "code": code,
                "tags": tags,
                "language": problem_data.get("language", ""),
                "created_at": datetime.now().isoformat(),
            }

            # analysis 필드가 있으면 추가
            if "analysis" in problem_data:
                payload["analysis"] = problem_data["analysis"]
        else:
            # 구 구조 지원 (하위 호환성)
            payload = create_problem_payload(
                problem_id=problem_id or problem_data.get("id", "unknown"),
                title=problem_data.get("title", "Untitled"),
                description=problem_data.get("description", ""),
                code=problem_data.get("code", ""),
            )

        # Qdrant에 저장
        point = PointStruct(id=point_id, vector=embedding, payload=payload)

        self.client.upsert(collection_name=collection_name, points=[point])

        logger.info(
            f"Problem upserted to Qdrant",
            extra={
                "collection": collection_name,
                "point_id": point_id,
                "problem_id": problem_id,
                "title": payload.get("title"),
            },
        )

        return point_id

    def search_similar_problems(
        self,
        problem_type: ProblemType,
        query_embedding: List[float],
        limit: int = 5,
        score_threshold: float | None = None,
    ) -> List[Dict[str, Any]]:
        """유사 문제 검색."""
        # 검증
        if problem_type not in self.collection_names:
            raise ValueError(
                f"Invalid problem_type: {problem_type}. "
                f"Must be one of {list(self.collection_names.keys())}"
            )

        if len(query_embedding) != settings.vector_dimension:
            raise ValueError(
                f"Invalid embedding dimension: expected {settings.vector_dimension}, "
                f"got {len(query_embedding)}"
            )

        collection_name = self.collection_names[problem_type]

        # 검색 수행
        search_result = self.client.search(
            collection_name=collection_name,
            query_vector=query_embedding,
            limit=limit,
            score_threshold=score_threshold,
        )

        # 결과 포맷팅
        results = [{"score": hit.score, "payload": hit.payload} for hit in search_result]

        logger.info(
            f"Similar problems searched",
            extra={
                "collection": collection_name,
                "limit": limit,
                "results_count": len(results),
                "top_score": results[0]["score"] if results else None,
            },
        )

        return results

    def get_collection_info(
        self, problem_type: ProblemType
    ) -> Dict[str, Any]:
        """컬렉션 정보 조회."""
        if problem_type not in self.collection_names:
            raise ValueError(
                f"Invalid problem_type: {problem_type}. "
                f"Must be one of {list(self.collection_names.keys())}"
            )

        collection_name = self.collection_names[problem_type]

        info = self.client.get_collection(collection_name)

        return {
            "collection_name": collection_name,
            "vectors_count": info.vectors_count,
            "points_count": info.points_count,
            "status": info.status,
        }

    def check_for_duplicates(
        self,
        problem_type: ProblemType,
        query_embedding: List[float],
        threshold: float | None = None,
    ) -> bool:
        """중복 문제 확인."""
        if threshold is None:
            threshold = settings.similarity_threshold

        results = self.search_similar_problems(
            problem_type=problem_type,
            query_embedding=query_embedding,
            limit=1,
            score_threshold=threshold,
        )

        is_duplicate = len(results) > 0

        if is_duplicate:
            logger.warning(
                f"Duplicate problem detected",
                extra={
                    "problem_type": problem_type,
                    "similarity_score": results[0]["score"],
                    "threshold": threshold,
                },
            )

        return is_duplicate
