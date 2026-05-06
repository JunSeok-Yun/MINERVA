"""Qdrant 문제 분포 분석 및 부족한 주제 식별 모듈.

동적 프롬프트 생성을 위해 기존 문제들의 분포를 분석합니다.
"""

from collections import Counter
from typing import Any, Dict, List

from config.settings import settings
from core.vector_db.qdrant_manager import QdrantManager
from models.enums import ProblemType
from utils.logger import get_logger

logger = get_logger(__name__)


class TopicAnalyzer:
    """Qdrant 문제 주제 분포 분석 클래스."""

    def __init__(self):
        """TopicAnalyzer 초기화."""
        self.qdrant_manager = QdrantManager()
        logger.info("TopicAnalyzer initialized")

    def analyze_topic_distribution(
        self, problem_type: ProblemType
    ) -> Dict[str, Any]:
        """Qdrant 문제 분포 분석."""
        # Qdrant scroll API로 모든 문제 조회
        collection_name = self.qdrant_manager.collection_names[problem_type]

        all_results = []
        next_offset = None

        while True:
            scroll_result = self.qdrant_manager.client.scroll(
                collection_name=collection_name,
                limit=settings.qdrant_scroll_limit,
                offset=next_offset,
                with_payload=True,
                with_vectors=False,  # 벡터는 불필요
            )

            points, next_offset = scroll_result
            all_results.extend([{"payload": p.payload} for p in points])

            if next_offset is None:
                break

        search_results = all_results
        total_count = len(search_results)

        if total_count == 0:
            logger.warning(
                f"No problems found in Qdrant for {problem_type}",
                extra={"problem_type": problem_type},
            )
            return {
                "total_count": 0,
                "category_distribution": {},
                "difficulty_distribution": {},
                "keyword_frequency": {},
                "most_common_categories": [],
                "least_common_categories": [],
            }

        # 데이터 수집
        categories = []
        difficulties = []
        keywords = []

        for result in search_results:
            payload = result.get("payload", {})
            analysis = payload.get("analysis", {})

            # 카테고리 수집
            primary = analysis.get("primary_category")
            if primary:
                categories.append(primary)

            # 난이도 수집
            difficulty = analysis.get("difficulty")
            if difficulty:
                difficulties.append(difficulty)

            # 키워드 수집
            kw_list = analysis.get("keywords", [])
            keywords.extend(kw_list)

        # 분포 계산
        category_counter = Counter(categories)
        difficulty_counter = Counter(difficulties)
        keyword_counter = Counter(keywords)

        # 가장 많은 카테고리 TOP 5
        most_common_categories = category_counter.most_common(5)

        # 가장 적은 카테고리 (1-2개만 있는 것들)
        least_common_categories = [
            (cat, count) for cat, count in category_counter.items() if count <= 2
        ]

        result = {
            "total_count": total_count,
            "category_distribution": dict(category_counter),
            "difficulty_distribution": dict(difficulty_counter),
            "keyword_frequency": dict(keyword_counter.most_common(20)),
            "most_common_categories": most_common_categories,
            "least_common_categories": least_common_categories,
        }

        logger.info(
            f"Topic distribution analyzed",
            extra={
                "problem_type": problem_type,
                "total_count": total_count,
                "unique_categories": len(category_counter),
                "unique_keywords": len(keyword_counter),
            },
        )

        return result

    def suggest_missing_topics(
        self,
        problem_type: ProblemType,
        predefined_topics: List[str] | None = None,
    ) -> List[str]:
        """부족한 주제 제안."""
        # 현재 분포 분석
        distribution = self.analyze_topic_distribution(problem_type)
        existing_categories = set(distribution["category_distribution"].keys())

        # 미리 정의된 주제 목록
        if predefined_topics is None:
            if problem_type == ProblemType.CODE_REVIEW:
                predefined_topics = self._get_default_code_review_topics()
            else:  # intent
                predefined_topics = self._get_default_intent_topics()

        # 부족한 주제 찾기 (아예 없거나 2개 이하)
        missing_topics = []

        for topic in predefined_topics:
            count = distribution["category_distribution"].get(topic, 0)
            if count <= 2:  # 2개 이하면 부족하다고 판단
                missing_topics.append(topic)

        logger.info(
            f"Missing topics identified",
            extra={
                "problem_type": problem_type,
                "missing_count": len(missing_topics),
                "missing_topics": missing_topics[:5],  # 상위 5개만 로깅
            },
        )

        return missing_topics

    def suggest_target_difficulty(
        self, problem_type: ProblemType
    ) -> str:
        """부족한 난이도 제안."""
        distribution = self.analyze_topic_distribution(problem_type)
        difficulty_dist = distribution["difficulty_distribution"]

        if not difficulty_dist:
            # 아무것도 없으면 MEDIUM 추천
            return "MEDIUM"

        # 가장 적은 난이도 찾기
        min_difficulty = min(difficulty_dist, key=difficulty_dist.get)

        logger.info(
            f"Target difficulty suggested",
            extra={
                "problem_type": problem_type,
                "target_difficulty": min_difficulty,
                "distribution": difficulty_dist,
            },
        )

        return min_difficulty

    def _get_default_code_review_topics(self) -> List[str]:
        """Code Review 기본 주제 목록 반환."""
        return settings.get_code_review_topics()

    def _get_default_intent_topics(self) -> List[str]:
        """Intent 기본 주제 목록 반환."""
        return settings.get_intent_topics()
