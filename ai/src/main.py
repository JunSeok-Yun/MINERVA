"""RAG 기반 문제 생성 시스템."""

import asyncio
import sys
from pathlib import Path

project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from config.logging_config import configure_logging
from config.settings import settings
from core.jobs import generate_problems
from initialization import initialize_system
from utils.logger import get_logger

configure_logging()
logger = get_logger(__name__)


def main():
    logger.info("=" * 60)
    logger.info(
        f"Starting {settings.app_name} v{settings.app_version}",
        extra={
            "environment": settings.environment,
            "log_level": settings.log_level,
        },
    )
    logger.info("=" * 60)

    try:
        asyncio.run(initialize_system())
    except Exception as e:
        logger.critical(
            "System initialization failed, exiting",
            extra={"error": str(e)},
        )
        sys.exit(1)

    logger.info("Running problem generation")

    asyncio.run(generate_problems())

    logger.info("Problem generation completed. Exiting.")


if __name__ == "__main__":
    main()
