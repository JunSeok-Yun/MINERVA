"""Problem 생성 클라이언트."""

import time
from typing import Any, Dict
from models.enums import ProblemType

import httpx

from api.api_helpers import (
    ProblemAPIError,
    get_problem_endpoint,
    validate_problem_type,
)
from utils.error_handlers import handle_http_errors
from utils.logger import get_logger, log_api_call, log_exception

logger = get_logger(__name__)


class ProblemCreator:
    def __init__(self, client: httpx.AsyncClient, base_url: str, get_headers_func):
        self._client = client
        self.base_url = base_url
        self._build_headers = get_headers_func

    async def create_code_review_problem(
        self, problem_data: Dict[str, Any]
    ) -> Dict[str, Any]:
        return await self._create_problem("code-review", problem_data)

    async def create_intent_problem(
        self, problem_data: Dict[str, Any]
    ) -> Dict[str, Any]:
        return await self._create_problem("intent", problem_data)

    async def create_problem_by_type(
        self,
        problem_type: ProblemType,
        problem_data: Dict[str, Any],
    ) -> Dict[str, Any]:
        validate_problem_type(problem_type.value)
        if problem_type == ProblemType.CODE_REVIEW:
            return await self.create_code_review_problem(problem_data)
        else:
            return await self.create_intent_problem(problem_data)

    async def _create_problem(
        self, problem_type: str, problem_data: Dict[str, Any]
    ) -> Dict[str, Any]:
        start_time = time.time()
        endpoint = get_problem_endpoint(problem_type)

        async with handle_http_errors(logger, f"Create {problem_type} problem", ProblemAPIError):
            response = await self._client.post(
                endpoint,
                headers=self._build_headers(),
                json=problem_data,
            )
            response.raise_for_status()
            result = response.json()

            api_status = result.get("status")
            if api_status not in [0, 200, 201]:
                logger.error(
                    "API returned error status",
                    extra={
                        "endpoint": endpoint,
                        "api_status": api_status,
                        "message": result.get("message"),
                    },
                )
                raise ProblemAPIError(
                    f"API returned error. Status: {api_status}, Message: {result.get('message')}"
                )

            duration_ms = (time.time() - start_time) * 1000
            log_api_call(
                logger,
                method="POST",
                url=f"{self.base_url}{endpoint}",
                status_code=response.status_code,
                duration_ms=duration_ms,
                problem_type=problem_type,
            )

            logger.info(
                f"{problem_type} problem created successfully",
                extra={"data": result.get("data")},
            )

            return result
