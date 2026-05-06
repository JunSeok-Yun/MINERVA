"""통합 에러 처리 유틸리티."""

from contextlib import asynccontextmanager

import httpx

from utils.logger import log_exception


@asynccontextmanager
async def handle_http_errors(logger, operation_name: str, error_class: type[Exception]):
    """HTTP 에러를 통합 처리하는 async context manager.

    Args:
        logger: 로거 인스턴스
        operation_name: 작업 이름 (로깅용)
        error_class: 발생시킬 커스텀 에러 클래스

    Yields:
        None

    Raises:
        error_class: HTTP 에러 발생 시

    Example:
        >>> async with handle_http_errors(logger, "Fetch problems", ProblemAPIError):
        ...     response = await client.get(url)
        ...     response.raise_for_status()
    """
    try:
        yield
    except httpx.HTTPStatusError as e:
        log_exception(
            logger,
            f"{operation_name} failed",
            e,
            status_code=e.response.status_code,
        )
        raise error_class(
            f"HTTP {e.response.status_code}: {e.response.text}"
        ) from e
    except httpx.RequestError as e:
        log_exception(logger, f"{operation_name} request error", e)
        raise error_class(f"Request failed: {str(e)}") from e
