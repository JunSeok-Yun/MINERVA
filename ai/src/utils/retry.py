"""재시도 로직 유틸리티 모듈.

API 호출 등 실패할 수 있는 작업에 대한 재시도 로직을 제공합니다.
"""

import asyncio
from typing import Any, Callable, TypeVar

from utils.logger import get_logger

logger = get_logger(__name__)

T = TypeVar("T")


class RetryError(Exception):
    """재시도 실패 예외."""
    pass


async def async_retry_with_backoff(
    func: Callable[..., T],
    max_attempts: int = 3,
    initial_delay: float = 1.0,
    backoff_factor: float = 2.0,
    *args,
    **kwargs,
) -> T:
    """비동기 함수를 지수 백오프로 재시도합니다.

    Args:
        func: 실행할 비동기 함수
        max_attempts: 최대 시도 횟수
        initial_delay: 초기 대기 시간 (초)
        backoff_factor: 백오프 계수
        *args: 함수에 전달할 위치 인수
        **kwargs: 함수에 전달할 키워드 인수

    Returns:
        T: 함수 실행 결과

    Raises:
        RetryError: 모든 재시도 실패 시 마지막 예외

    Example:
        >>> async def unstable_async_call(param):
        ...     # 불안정한 비동기 API 호출
        ...     return response
        >>> result = await async_retry_with_backoff(
        ...     unstable_async_call,
        ...     max_attempts=3,
        ...     param="test"
        ... )
    """
    last_exception = None
    delay = initial_delay

    for attempt in range(1, max_attempts + 1):
        try:
            logger.debug(
                f"Attempting async function call (attempt {attempt}/{max_attempts})",
                extra={"function": func.__name__, "attempt": attempt},
            )
            return await func(*args, **kwargs)

        except Exception as e:
            last_exception = e
            error_type = type(e).__name__
            error_msg = str(e) if str(e) else "(no error message)"

            logger.warning(
                f"Attempt {attempt}/{max_attempts} failed: [{error_type}] {error_msg}",
                extra={
                    "function": func.__name__,
                    "attempt": attempt,
                    "error_type": error_type,
                    "error_message": error_msg,
                },
            )

            if attempt < max_attempts:
                logger.info(
                    f"Retrying in {delay} seconds...",
                    extra={"delay_seconds": delay, "next_attempt": attempt + 1},
                )
                await asyncio.sleep(delay)
                delay *= backoff_factor
            else:
                logger.error(
                    f"All {max_attempts} attempts failed. Last error: [{error_type}] {error_msg}",
                    extra={
                        "function": func.__name__,
                        "final_error_type": error_type,
                        "final_error_message": error_msg,
                        "max_attempts": max_attempts,
                    },
                )

    raise RetryError(f"Failed after {max_attempts} attempts") from last_exception
