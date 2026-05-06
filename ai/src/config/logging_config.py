"""로깅 설정 모듈.

Loguru를 사용한 구조화된 로깅 설정을 제공합니다.
"""

import sys

from loguru import logger

from config.settings import settings


def configure_logging() -> None:
    """콘솔 로깅 설정."""
    # 기본 핸들러 제거
    logger.remove()

    # 콘솔 출력 설정
    if settings.is_development():
        console_format = (
            "<green>{time:YYYY-MM-DD HH:mm:ss.SSS}</green> | "
            "<level>{level: <8}</level> | "
            "<cyan>{name}</cyan>:<cyan>{function}</cyan>:<cyan>{line}</cyan> | "
            "<level>{message}</level>"
        )
    else:
        console_format = (
            "{time:YYYY-MM-DD HH:mm:ss} | "
            "{level: <8} | "
            "{name}:{function}:{line} | "
            "{message}"
        )

    logger.add(
        sys.stdout,
        format=console_format,
        level=settings.log_level,
        colorize=settings.is_development(),
        backtrace=settings.is_development(),
        diagnose=settings.is_development(),
    )

    logger.info(
        "Logging configured",
        extra={
            "environment": settings.environment,
            "log_level": settings.log_level,
        },
    )
