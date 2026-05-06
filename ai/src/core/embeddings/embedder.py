"""임베딩 생성 모듈.

sentence-transformers를 사용하여 텍스트를 벡터로 변환합니다.
"""

from typing import List

from sentence_transformers import SentenceTransformer

from config.settings import settings
from utils.logger import get_logger

logger = get_logger(__name__)


class Embedder:
    """sentence-transformers를 사용한 텍스트 임베딩 생성 클래스."""

    def __init__(self, model_name: str | None = None, batch_size: int | None = None):
        """Embedder 초기화."""
        self.model_name = model_name or settings.embedding_model_name
        self.batch_size = batch_size or settings.embedding_batch_size

        logger.info(
            f"Loading embedding model: {self.model_name}",
            extra={"model_name": self.model_name, "batch_size": self.batch_size},
        )

        # 모델 로드 (캐싱됨)
        self.model = SentenceTransformer(self.model_name)

        logger.info(
            "Embedding model loaded successfully",
            extra={
                "model_name": self.model_name,
                "max_seq_length": self.model.max_seq_length,
            },
        )

    def embed_text(self, text: str) -> List[float]:
        """단일 텍스트를 임베딩 벡터로 변환."""
        # 단일 텍스트 임베딩
        embedding = self.model.encode(
            text, show_progress_bar=False, convert_to_numpy=True
        )

        # numpy array를 list로 변환
        embedding_list = embedding.tolist()

        logger.debug(
            "Text embedded",
            extra={"text_length": len(text), "embedding_dim": len(embedding_list)},
        )

        return embedding_list


# 싱글톤 인스턴스
_embedder_instance: Embedder | None = None


def get_embedder() -> Embedder:
    """Embedder 싱글톤 인스턴스 반환."""
    global _embedder_instance

    if _embedder_instance is None:
        _embedder_instance = Embedder()
        logger.info("Global Embedder instance created")

    return _embedder_instance
