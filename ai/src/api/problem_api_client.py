"""Problem API 클라이언트."""

import time
from typing import Any, Dict, List
from models.enums import ProblemType

import httpx

from api.api_helpers import (
    ProblemAPIError,
    get_problem_endpoint,
    validate_problem_type,
)
from api.auth_manager import get_auth_manager
from api.problem_creator import ProblemCreator
from config.settings import settings
from utils.error_handlers import handle_http_errors
from utils.logger import get_logger, log_api_call, log_exception

logger = get_logger(__name__)


class ProblemAPIClient:

    def __init__(self):
        self.base_url = settings.problem_api_url
        self.auth_manager = get_auth_manager()
        self.timeout = httpx.Timeout(settings.api_timeout)
        logger.info("ProblemAPIClient initialized", extra={"base_url": self.base_url})

    async def __aenter__(self):
        self._client = httpx.AsyncClient(
            base_url=self.base_url,
            timeout=self.timeout,
            follow_redirects=True,
        )
        self.creator = ProblemCreator(self._client, self.base_url, self._build_headers)
        return self

    async def __aexit__(self, exc_type, exc_val, exc_tb):
        await self._client.aclose()

    def _build_headers(self) -> Dict[str, str]:
        headers = self.auth_manager.get_auth_headers()
        headers["Content-Type"] = "application/json"
        return headers

    async def fetch_code_review_problems(
        self, limit: int | None = None, offset: int = 0
    ) -> List[Dict[str, Any]]:
        return await self._fetch_problems("code-review", limit, offset)

    async def fetch_intent_problems(
        self, limit: int | None = None, offset: int = 0
    ) -> List[Dict[str, Any]]:
        return await self._fetch_problems("intent", limit, offset)

    async def fetch_approved_problems_by_type(
        self,
        problem_type: ProblemType,
        limit: int | None = None,
    ) -> List[Dict[str, Any]]:
        """페이지네이션 자동 처리."""
        validate_problem_type(problem_type.value)

        all_problems = []
        page = 0
        endpoint = get_problem_endpoint(problem_type.value)

        while True:
            try:
                response = await self._client.get(
                    endpoint,
                    headers=self._build_headers(),
                    params={"page": page}
                )
                response.raise_for_status()

                result = response.json()
                page_data = result.get("data", {})
                problems = page_data.get("contents", [])

                if not problems:
                    break

                all_problems.extend(problems)

                if limit and len(all_problems) >= limit:
                    all_problems = all_problems[:limit]
                    break

                if not page_data.get("hasNext", False):
                    break

                page += 1

            except httpx.HTTPStatusError as e:
                log_exception(
                    logger,
                    f"Failed to fetch approved {problem_type} problems (page {page})",
                    e,
                    status_code=e.response.status_code,
                )
                break
            except httpx.RequestError as e:
                log_exception(logger, f"Request error while fetching approved {problem_type} problems", e)
                break

        logger.info(
            f"Fetched total {len(all_problems)} approved {problem_type} problems",
            extra={"problem_type": problem_type, "total_count": len(all_problems)},
        )

        return all_problems

    async def fetch_problems_by_type(
        self,
        problem_type: ProblemType,
        limit: int | None = None,
        offset: int = 0,
    ) -> List[Dict[str, Any]]:
        validate_problem_type(problem_type.value)
        if problem_type == ProblemType.CODE_REVIEW:
            return await self.fetch_code_review_problems(limit, offset)
        else:
            return await self.fetch_intent_problems(limit, offset)

    async def fetch_problem_detail_by_type(
        self,
        problem_type: ProblemType,
        problem_id: str | int,
    ) -> Dict[str, Any]:
        endpoint = get_problem_endpoint(problem_type.value, f"/{problem_id}/details")
        return await self._fetch_detail(endpoint)

    async def fetch_solutions_by_type(
        self,
        problem_type: ProblemType,
        problem_id: str | int,
    ) -> Dict[str, Any]:
        endpoint = get_problem_endpoint(problem_type.value, f"/{problem_id}")
        return await self._fetch_detail(endpoint)


    async def _fetch_problems(
        self, endpoint_type: str, limit: int | None, offset: int
    ) -> List[Dict[str, Any]]:

        start_time = time.time()
        endpoint = f"/problems/{endpoint_type}"

        params = {"offset": offset}
        if limit is not None:
            params["limit"] = limit

        async with handle_http_errors(logger, f"Fetch {endpoint_type} problems", ProblemAPIError):
            response = await self._client.get(
                endpoint, headers=self._build_headers(), params=params
            )
            response.raise_for_status()

            data = response.json()
            problems = data.get("data", []) if isinstance(data, dict) else data

            duration_ms = (time.time() - start_time) * 1000
            log_api_call(
                logger,
                method="GET",
                url=f"{self.base_url}{endpoint}",
                status_code=response.status_code,
                duration_ms=duration_ms,
                problem_count=len(problems),
            )

            return problems

    async def _fetch_detail(self, endpoint: str) -> Dict[str, Any]:

        start_time = time.time()

        async with handle_http_errors(logger, f"Fetch detail from {endpoint}", ProblemAPIError):
            response = await self._client.get(endpoint, headers=self._build_headers())
            response.raise_for_status()

            result = response.json()

            duration_ms = (time.time() - start_time) * 1000
            log_api_call(
                logger,
                method="GET",
                url=f"{self.base_url}{endpoint}",
                status_code=response.status_code,
                duration_ms=duration_ms,
            )

            return result
