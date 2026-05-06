"""JWT 인증 관리 모듈.

Problem API 호출 시 필요한 JWT 토큰을 관리합니다.
"""

from typing import Dict

from config.settings import settings
from utils.logger import get_logger

logger = get_logger(__name__)


class AuthManager:
    """JWT 토큰 관리 클래스."""

    def __init__(self):
        """AuthManager 초기화."""
        self._token: str = settings.admin_jwt_token

        logger.info(
            "AuthManager initialized",
            extra={
                "token_preview": self._token[:20] + "..." if self._token else "None",
            },
        )

    def get_auth_headers(self) -> Dict[str, str]:
        """인증 헤더 반환."""
        return {"Authorization": f"Bearer {self._token}"}


# 싱글톤 인스턴스
# 애플리케이션 전역에서 동일한 AuthManager 인스턴스를 사용합니다
_auth_manager_instance: AuthManager | None = None


def get_auth_manager() -> AuthManager:
    """AuthManager 싱글톤 인스턴스 반환."""
    global _auth_manager_instance

    if _auth_manager_instance is None:
        _auth_manager_instance = AuthManager()
        logger.info("Global AuthManager instance created")

    return _auth_manager_instance
