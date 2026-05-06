"""로거 유틸리티 모듈.

애플리케이션 전역에서 사용할 로거 인스턴스를 제공합니다.
"""

from loguru import logger


def get_logger(module_name: str = __name__):
    """모듈별 로거 반환."""
    return logger.bind(module=module_name)


def log_exception(
    logger_instance,
    message: str,
    exc_info: Exception,
    **extra_context,
) -> None:
    """예외 정보 로깅."""
    logger_instance.error(
        f"{message}: {type(exc_info).__name__} - {str(exc_info)}",
        extra=extra_context,
    )
    logger_instance.exception(exc_info)


def log_api_call(
    logger_instance,
    method: str,
    url: str,
    status_code: int | None = None,
    duration_ms: float | None = None,
    **extra_context,
) -> None:
    """API 호출 정보 로깅."""
    context = {
        "method": method,
        "url": url,
        "status_code": status_code,
        "duration_ms": duration_ms,
        **extra_context,
    }

    # status_code에 따라 로그 레벨 결정
    if status_code is None:
        logger_instance.info(f"API call: {method} {url}", extra=context)
    elif 200 <= status_code < 300:
        logger_instance.info(
            f"API success: {method} {url} - {status_code}", extra=context
        )
    elif 400 <= status_code < 500:
        logger_instance.warning(
            f"API client error: {method} {url} - {status_code}", extra=context
        )
    else:
        logger_instance.error(
            f"API server error: {method} {url} - {status_code}", extra=context
        )


def log_problem_generation(
    logger_instance,
    problem_type: str,
    success: bool,
    problem_id: str | None = None,
    duration_ms: float | None = None,
    error: str | None = None,
    **extra_context,
) -> None:
    """문제 생성 이벤트 로깅."""
    context = {
        "problem_type": problem_type,
        "success": success,
        "problem_id": problem_id,
        "duration_ms": duration_ms,
        "error": error,
        **extra_context,
    }

    if success:
        logger_instance.info(
            f"Problem generated successfully: {problem_type}",
            extra=context,
        )
    else:
        logger_instance.error(
            f"Problem generation failed: {problem_type} - {error}", extra=context
        )


if __name__ == "__main__":
    # 로거 유틸리티 테스트
    from config.logging_config import configure_logging

    configure_logging()

    test_logger = get_logger(__name__)

    # 일반 로그
    test_logger.info("Testing logger utility")

    # 예외 로그
    try:
        1 / 0
    except ZeroDivisionError as e:
        log_exception(test_logger, "Division error occurred", e, operation="1/0")

    # API 호출 로그
    log_api_call(
        test_logger,
        method="POST",
        url="https://api.example.com/problems",
        status_code=201,
        duration_ms=145.6,
    )

    # 문제 생성 로그
    log_problem_generation(
        test_logger,
        problem_type="code_review",
        success=True,
        problem_id="problem_123",
        duration_ms=2345.6,
        similarity_score=0.75,
    )
