"""GMS LLM API 클라이언트."""

import json
import time
from typing import Any, Dict, List

import httpx

from config.settings import settings
from utils.json_helpers import clean_json_text
from utils.logger import get_logger, log_api_call, log_exception
from utils.retry import async_retry_with_backoff

logger = get_logger(__name__)


class GMSAPIError(Exception):
    pass


class GMSClient:
    def __init__(self):
        self.api_url = settings.gms_api_url
        self.api_key = settings.gms_api_key
        self.model_name = settings.gms_model_name
        self.temperature = settings.gms_temperature
        self.max_tokens = settings.gms_max_tokens
        self.timeout = httpx.Timeout(settings.gms_timeout)

        logger.info(
            "GMSClient initialized",
            extra={
                "model": self.model_name,
                "temperature": self.temperature,
                "max_tokens": self.max_tokens,
            },
        )

    async def __aenter__(self):
        self._client = httpx.AsyncClient(timeout=self.timeout)
        return self

    async def __aexit__(self, exc_type, exc_val, exc_tb):
        await self._client.aclose()

    def _get_headers(self) -> Dict[str, str]:
        return {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json",
        }

    async def chat_completion(
        self,
        messages: List[Dict[str, str]],
        temperature: float | None = None,
        max_tokens: int | None = None,
        **kwargs,
    ) -> Dict[str, Any]:
        """ChatCompletion API를 호출합니다 (GPT)."""
        start_time = time.time()

        request_data = {
            "model": self.model_name,
            "messages": messages,
            "temperature": temperature if temperature is not None else self.temperature,
            "max_completion_tokens": max_tokens if max_tokens is not None else self.max_tokens,
            **kwargs,
        }

        try:
            response = await async_retry_with_backoff(
                self._make_request,
                max_attempts=settings.max_generation_retries,
                initial_delay=settings.retry_delay,
                backoff_factor=2.0,
                request_data=request_data,
            )

            duration_ms = (time.time() - start_time) * 1000

            log_api_call(
                logger,
                method="POST",
                url=self.api_url,
                status_code=200,
                duration_ms=duration_ms,
                model=self.model_name,
                prompt_tokens=response.get("usage", {}).get("prompt_tokens", 0),
                completion_tokens=response.get("usage", {}).get("completion_tokens", 0),
            )

            return response

        except Exception as e:
            duration_ms = (time.time() - start_time) * 1000
            log_exception(
                logger,
                "GMS API call failed after all retries",
                e,
                duration_ms=duration_ms,
                model=self.model_name,
            )
            raise GMSAPIError(f"Failed to call GMS API: {str(e)}") from e

    async def _make_request(self, request_data: Dict[str, Any]) -> Dict[str, Any]:
        """실제 HTTP 요청을 수행합니다."""
        response = await self._client.post(
            self.api_url,
            headers=self._get_headers(),
            json=request_data,
        )

        if response.status_code != 200:
            logger.error(f"GMS API Error Response: {response.text}")

        response.raise_for_status()
        result = response.json()

        logger.debug(f"GMS API Full Response: {result}")

        return result

    async def generate_text(
        self,
        prompt: str,
        system_prompt: str | None = None,
        temperature: float | None = None,
        max_tokens: int | None = None,
    ) -> str:
        """단순 텍스트 생성을 위한 헬퍼 메서드."""
        messages = []

        if system_prompt:
            messages.append({"role": "developer", "content": system_prompt})
        else:
            messages.append({"role": "developer", "content": "Answer in Korean"})

        messages.append({"role": "user", "content": prompt})

        response = await self.chat_completion(
            messages=messages, temperature=temperature, max_tokens=max_tokens
        )

        try:
            generated_text = response["choices"][0]["message"]["content"]
            logger.debug(
                f"Text generated successfully. Prompt length: {len(prompt)}, "
                f"Generated length: {len(generated_text)}"
            )
            return generated_text

        except (KeyError, IndexError) as e:
            logger.error("Failed to parse GMS API response", extra={"response": response})
            raise GMSAPIError(f"Invalid API response format: {str(e)}") from e

    async def generate_json(
        self,
        prompt: str,
        system_prompt: str | None = None,
        temperature: float | None = None,
        max_tokens: int | None = None,
    ) -> Dict[str, Any]:
        """JSON 형식의 응답을 생성합니다."""
        text = await self.generate_text(
            prompt=prompt,
            system_prompt=system_prompt,
            temperature=temperature,
            max_tokens=max_tokens,
        )

        logger.debug(f"Raw LLM response (first 1000 chars): {text[:1000]}")

        try:
            text = clean_json_text(text)
            parsed_json = json.loads(text)
            logger.debug("JSON parsed successfully", extra={"keys": list(parsed_json.keys())})
            return parsed_json

        except json.JSONDecodeError as e:
            logger.error(f"Failed to parse JSON from LLM response. Response text: '{text[:500]}'. Error: {str(e)}")
            raise GMSAPIError(f"Invalid JSON response: {str(e)}") from e

    async def chat_completion_gemini(
        self,
        prompt: str,
        system_prompt: str | None = None,
    ) -> Dict[str, Any]:
        """Gemini API를 호출합니다."""
        return await self._call_alternative_llm(
            provider="gemini",
            prompt=prompt,
            system_prompt=system_prompt,
        )

    async def chat_completion_claude(
        self,
        prompt: str,
        system_prompt: str | None = None,
    ) -> Dict[str, Any]:
        """Claude API를 호출합니다."""
        return await self._call_alternative_llm(
            provider="claude",
            prompt=prompt,
            system_prompt=system_prompt,
        )

    async def _call_alternative_llm(
        self,
        provider: str,
        prompt: str,
        system_prompt: str | None = None,
    ) -> Dict[str, Any]:
        """Gemini/Claude API 호출 공통 로직."""
        start_time = time.time()

        try:
            if provider == "gemini":
                url, headers, request_data, model_name = self._prepare_gemini_request(
                    prompt, system_prompt
                )
                response_parser = self._parse_gemini_response
            elif provider == "claude":
                url, headers, request_data, model_name = self._prepare_claude_request(
                    prompt, system_prompt
                )
                response_parser = self._parse_claude_response
            else:
                raise ValueError(f"Unsupported provider: {provider}")

            response = await self._client.post(url, headers=headers, json=request_data)

            if response.status_code != 200:
                logger.error(f"{provider.capitalize()} API Error Response: {response.text}")
                response.raise_for_status()

            result = response.json()
            logger.debug(f"{provider.capitalize()} API Full Response: {result}")

            duration_ms = (time.time() - start_time) * 1000

            log_api_call(
                logger,
                method="POST",
                url=url,
                status_code=200,
                duration_ms=duration_ms,
                model=model_name,
                prompt_tokens=result.get("usage", {}).get("input_tokens" if provider == "claude" else "prompt_tokens", 0),
                completion_tokens=result.get("usage", {}).get("output_tokens" if provider == "claude" else "completion_tokens", 0),
            )

            return response_parser(result)

        except (KeyError, IndexError) as e:
            logger.error(f"Failed to parse {provider.capitalize()} response: {result}")
            raise GMSAPIError(f"Invalid {provider.capitalize()} response format: {str(e)}") from e
        except Exception as e:
            duration_ms = (time.time() - start_time) * 1000
            log_exception(
                logger,
                f"{provider.capitalize()} API call failed",
                e,
                duration_ms=duration_ms,
                model=model_name if 'model_name' in locals() else provider,
            )
            raise GMSAPIError(f"Failed to call {provider.capitalize()} API: {str(e)}") from e

    def _prepare_gemini_request(
        self, prompt: str, system_prompt: str | None
    ) -> tuple[str, Dict[str, str], Dict[str, Any], str]:
        """Gemini 요청 준비."""
        url = f"{settings.gemini_api_base_url}/{settings.gemini_model_name}:generateContent?key={self.api_key}"

        full_prompt = prompt
        if system_prompt:
            full_prompt = f"{system_prompt}\n\n{prompt}"

        request_data = {
            "contents": [{"parts": [{"text": full_prompt}]}]
        }

        headers = {"Content-Type": "application/json"}
        model_name = settings.gemini_model_name

        return url, headers, request_data, model_name

    def _prepare_claude_request(
        self, prompt: str, system_prompt: str | None
    ) -> tuple[str, Dict[str, str], Dict[str, Any], str]:
        """Claude 요청 준비."""
        url = settings.claude_api_url

        request_data = {
            "model": settings.claude_model_name,
            "max_tokens": settings.claude_max_tokens,
            "messages": [{"role": "user", "content": prompt}]
        }

        if system_prompt:
            request_data["system"] = system_prompt

        headers = {
            "Content-Type": "application/json",
            "x-api-key": self.api_key,
            "anthropic-version": settings.claude_anthropic_version
        }

        model_name = settings.claude_model_name

        return url, headers, request_data, model_name

    def _parse_gemini_response(self, result: Dict[str, Any]) -> Dict[str, Any]:
        """Gemini 응답을 통일된 형식으로 변환."""
        generated_text = result["candidates"][0]["content"]["parts"][0]["text"]
        return {
            "choices": [{"message": {"content": generated_text}}],
            "usage": {}
        }

    def _parse_claude_response(self, result: Dict[str, Any]) -> Dict[str, Any]:
        """Claude 응답을 통일된 형식으로 변환."""
        generated_text = result["content"][0]["text"]
        return {
            "choices": [{"message": {"content": generated_text}}],
            "usage": result.get("usage", {})
        }

