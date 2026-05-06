"""환경 설정 관리 모듈.

Pydantic Settings를 사용하여 타입 안전한 환경 변수 관리를 제공합니다.
config.yaml에서 일반 설정을 로드하고, .env에서 비밀 정보를 로드합니다.
"""

import yaml
from pathlib import Path
from typing import Literal, TYPE_CHECKING, Any

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict

if TYPE_CHECKING:
    from models.enums import ProblemType


def load_config_yaml() -> dict[str, Any]:
    """config.yaml 파일을 로드합니다."""
    config_path = Path(__file__).parent.parent.parent / "config.yaml"

    if not config_path.exists():
        raise FileNotFoundError(
            f"config.yaml 파일을 찾을 수 없습니다: {config_path}\n"
            "프로젝트 루트에 config.yaml 파일을 생성해주세요."
        )

    with open(config_path, "r", encoding="utf-8") as f:
        config = yaml.safe_load(f)

    if not config:
        raise ValueError("config.yaml 파일이 비어있습니다.")

    return config


# config.yaml 로드
_config = load_config_yaml()


class Settings(BaseSettings):
    """환경 변수 기반 애플리케이션 전역 설정."""

    # ===== Application Settings =====
    app_name: str = Field(
        default=_config["application"]["name"],
        description="애플리케이션 이름"
    )
    app_version: str = Field(
        default=_config["application"]["version"],
        description="애플리케이션 버전"
    )
    environment: Literal["development", "production"] = Field(
        default=_config["application"]["environment"],
        description="실행 환경"
    )
    log_level: Literal["DEBUG", "INFO", "WARNING", "ERROR"] = Field(
        default=_config["application"]["log_level"],
        description="로그 레벨"
    )

    # ===== Problem API Settings =====
    problem_api_url: str = Field(
        default=_config["problem_api"]["url"],
        description="Problem service API base URL",
    )
    admin_jwt_token: str = Field(
        ...,  # 필수 값 (.env에서 로드)
        description="관리자 JWT 토큰 (Problem API 인증용)",
    )
    api_timeout: float = Field(
        default=_config["problem_api"]["timeout"],
        description="Problem API 타임아웃 (초)",
        ge=5.0
    )

    # ===== GMS API Settings =====
    gms_api_url: str = Field(
        default=_config["gms"]["url"],
        description="GMS LLM API endpoint",
    )
    gms_api_key: str = Field(
        ...,  # 필수 값 (.env에서 로드)
        description="GMS API Key"
    )
    gms_model_name: str = Field(
        default=_config["gms"]["model_name"],
        description="LLM 모델명"
    )
    gms_temperature: float = Field(
        default=_config["gms"]["temperature"],
        description="LLM Temperature",
        ge=0.0,
        le=1.0
    )
    gms_max_tokens: int = Field(
        default=_config["gms"]["max_tokens"],
        description="LLM Max Tokens",
        ge=100
    )
    gms_timeout: int = Field(
        default=_config["gms"]["timeout"],
        description="API 타임아웃 (초)",
        ge=10
    )

    # ===== Gemini API Settings =====
    gemini_api_base_url: str = Field(
        default=_config["gemini"]["api_base_url"],
        description="Gemini API 베이스 URL"
    )
    gemini_model_name: str = Field(
        default=_config["gemini"]["model_name"],
        description="Gemini 모델명"
    )

    # ===== Claude API Settings =====
    claude_api_url: str = Field(
        default=_config["claude"]["api_url"],
        description="Claude API URL"
    )
    claude_model_name: str = Field(
        default=_config["claude"]["model_name"],
        description="Claude 모델명"
    )
    claude_anthropic_version: str = Field(
        default=_config["claude"]["anthropic_version"],
        description="Claude Anthropic API 버전"
    )
    claude_max_tokens: int = Field(
        default=_config["claude"]["max_tokens"],
        description="Claude API 최대 토큰 수",
        ge=100,
        le=4096,
    )

    # ===== Qdrant Vector DB Settings =====
    qdrant_url: str = Field(
        default=_config["qdrant"]["url"],
        description="Qdrant 서버 URL"
    )
    qdrant_timeout: int = Field(
        default=_config["qdrant"]["timeout"],
        description="Qdrant 클라이언트 타임아웃 (초)",
        ge=5
    )
    vector_dimension: int = Field(
        default=_config["qdrant"]["vector_dimension"],
        description="벡터 차원 (sentence-transformers/all-mpnet-base-v2 기준)",
    )
    similarity_threshold: float = Field(
        default=_config["qdrant"]["similarity_threshold"],
        description="유사도 임계값 (이 값 이상이면 중복으로 판단)",
        ge=0.0,
        le=1.0,
    )

    # ===== Embedding Settings =====
    embedding_model_name: str = Field(
        default=_config["embedding"]["model_name"],
        description="임베딩 모델명"
    )
    embedding_batch_size: int = Field(
        default=_config["embedding"]["batch_size"],
        description="배치 크기",
        ge=1,
        le=128
    )

    # ===== Problem Generation Settings =====
    code_review_count: int = Field(
        default=_config["problem_generation"]["code_review_count"],
        description="Code Review 문제 생성 수",
        ge=0
    )
    intent_count: int = Field(
        default=_config["problem_generation"]["intent_count"],
        description="Intent 문제 생성 수",
        ge=0
    )
    pending_problems_dir: str = Field(
        default=_config["problem_generation"]["pending_problems_dir"],
        description="Pending 문제 저장 디렉토리 (상대 경로 또는 절대 경로)"
    )
    rag_context_size: int = Field(
        default=_config["problem_generation"]["rag_context_size"],
        description="RAG 컨텍스트 크기 (유사 문제 수)",
        ge=1,
        le=10
    )
    max_generation_retries: int = Field(
        default=_config["problem_generation"]["max_generation_retries"],
        description="문제 생성 최대 재시도 횟수",
        ge=1
    )
    retry_delay: int = Field(
        default=_config["problem_generation"]["retry_delay"],
        description="재시도 대기 시간 (초)",
        ge=1
    )

    # ===== AI Validation Settings =====
    ai_validation_threshold: float = Field(
        default=_config["ai_validation"]["threshold"],
        description="AI 검증 최소 점수 (1-10 스케일, 이 값 이상이면 통과)",
        ge=1.0,
        le=10.0,
    )
    ai_validation_answer_max_length: int = Field(
        default=_config["ai_validation"]["answer_max_length"],
        description="AI 검증 시 답안 최대 길이",
        ge=100,
        le=1000,
    )
    ai_validation_default_score: int = Field(
        default=_config["ai_validation"]["default_score"],
        description="AI 검증 실패 시 기본 점수",
        ge=1,
        le=10,
    )
    enable_ai_validation_gpt: bool = Field(
        default=_config["ai_validation"]["enable_gpt"],
        description="GPT 모델로 AI 검증 활성화"
    )
    enable_ai_validation_gemini: bool = Field(
        default=_config["ai_validation"]["enable_gemini"],
        description="Gemini 모델로 AI 검증 활성화"
    )
    enable_ai_validation_claude: bool = Field(
        default=_config["ai_validation"]["enable_claude"],
        description="Claude 모델로 AI 검증 활성화"
    )

    # ===== Processing Settings =====
    qdrant_scroll_limit: int = Field(
        default=_config["processing"]["qdrant_scroll_limit"],
        description="Qdrant scroll 시 한 번에 가져올 포인트 수",
        ge=10,
        le=1000,
    )
    problem_content_max_length: int = Field(
        default=_config["processing"]["problem_content_max_length"],
        description="문제 내용 최대 길이 (AI 검증 시)",
        ge=100,
        le=2000,
    )

    # ===== Topic Analysis Settings =====
    code_review_topics: list[str] = Field(
        default=_config["topics"]["code_review"],
        description="Code Review 주제 목록"
    )
    intent_topics: list[str] = Field(
        default=_config["topics"]["intent"],
        description="Intent 주제 목록"
    )

    def get_code_review_topics(self) -> list[str]:
        """Code Review 주제 목록 반환."""
        return self.code_review_topics

    def get_intent_topics(self) -> list[str]:
        """Intent 주제 목록 반환."""
        return self.intent_topics

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=False,
        extra="ignore",  # 정의되지 않은 환경 변수 무시
    )

    def get_qdrant_collection_name(self, problem_type: "ProblemType | str") -> str:
        """문제 타입별 Qdrant 컬렉션 이름 반환."""
        # ProblemType enum인 경우 .value 추출
        type_str = problem_type.value if hasattr(problem_type, 'value') else problem_type
        return f"{type_str}_problems"

    def is_development(self) -> bool:
        """개발 환경 여부 반환."""
        return self.environment == "development"


# 싱글톤 인스턴스 생성
# 애플리케이션 전역에서 이 인스턴스를 import하여 사용합니다
settings = Settings()


if __name__ == "__main__":
    # 설정 정보 출력 (개발 시 디버깅용)
    print("=== RAG System Configuration ===")
    print(f"Environment: {settings.environment}")
    print(f"Log Level: {settings.log_level}")
    print(f"Problem API URL: {settings.problem_api_url}")
    print(f"GMS Model: {settings.gms_model_name}")
    print(f"Qdrant URL: {settings.qdrant_url}")
    print(f"Embedding Model: {settings.embedding_model_name}")
    print(f"Code Review Count: {settings.code_review_count}")
    print(f"Intent Count: {settings.intent_count}")
