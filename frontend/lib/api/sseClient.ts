import { useAuthStore } from "@/features/auth/stores/useAuthStore";

/**
 * SSE 콜백 타입
 */
export interface SSECallbacks<TCaseData, TCompleteData> {
  onCase?: (data: TCaseData) => void;
  onComplete?: (data: TCompleteData) => void;
  onError?: (error: Error) => void;
  onAbort?: () => void;
}

/**
 * SSE 연결 옵션
 */
export interface SSEOptions {
  timeout?: number; // 타임아웃 (밀리초)
}

/**
 * Server-Sent Events를 처리하는 유틸리티 함수
 *
 * @param url - SSE 엔드포인트 URL
 * @param body - 요청 본문 (POST 요청)
 * @param callbacks - 이벤트 핸들러 콜백
 * @param options - 추가 옵션
 * @returns AbortController (연결 취소용)
 *
 * @example
 * ```typescript
 * const controller = fetchSSE(
 *   '/api/v1/evaluations/debugging/123',
 *   { language: 'java', files: [...] },
 *   {
 *     onCase: (data) => console.log('Test case:', data),
 *     onComplete: (data) => console.log('Complete:', data),
 *     onError: (error) => console.error('Error:', error),
 *   }
 * );
 *
 * // 취소하려면:
 * controller.abort();
 * ```
 */
export function fetchSSE<TCaseData = unknown, TCompleteData = unknown>(
  url: string,
  body: unknown,
  callbacks: SSECallbacks<TCaseData, TCompleteData>,
  options: SSEOptions = {}
): AbortController {
  const { timeout = 300000 } = options; // 기본 5분
  const controller = new AbortController();

  // 타임아웃 설정
  const timeoutId = setTimeout(() => {
    controller.abort();
    callbacks.onError?.(new Error("SSE connection timeout"));
  }, timeout);

  // 인증 토큰 가져오기
  const accessToken = useAuthStore.getState().accessToken;

  // SSE 연결 시작
  fetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      ...(accessToken && { Authorization: `Bearer ${accessToken}` }),
    },
    body: JSON.stringify(body),
    signal: controller.signal,
  })
    .then(async (response) => {
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      if (!response.body) {
        throw new Error("Response body is null");
      }

      const reader = response.body.getReader();
      const decoder = new TextDecoder();
      let buffer = "";

      // 스트림 읽기
      while (true) {
        const { done, value } = await reader.read();

        if (done) {
          clearTimeout(timeoutId);
          break;
        }

        // 버퍼에 추가
        buffer += decoder.decode(value, { stream: true });

        // 이벤트 파싱
        const lines = buffer.split("\n");
        buffer = lines.pop() || ""; // 마지막 불완전한 줄은 버퍼에 유지

        let currentEvent = "";
        let currentData = "";
        let shouldStop = false;

        for (const line of lines) {
          if (line.startsWith("event:")) {
            currentEvent = line.slice(6).trim();
          } else if (line.startsWith("data:")) {
            currentData = line.slice(5).trim();
          } else if (line === "") {
            // 빈 줄은 이벤트 종료를 의미
            if (currentEvent && currentData) {
              try {
                const parsedData = JSON.parse(currentData);

                // 이벤트 타입에 따라 콜백 호출
                if (currentEvent === "case") {
                  callbacks.onCase?.(parsedData as TCaseData);
                } else if (currentEvent === "complete") {
                  callbacks.onComplete?.(parsedData as TCompleteData);
                } else if (currentEvent === "error") {
                  // 사용자 코드 에러 (컴파일/런타임) - FAIL 결과로 처리
                  const errorResult = {
                    passed: false,
                    errorMessage: parsedData?.message || "코드 실행 중 오류가 발생했습니다\n(런타임 에러, 컴파일 에러)"
                  };
                  callbacks.onComplete?.(errorResult as TCompleteData);
                  clearTimeout(timeoutId);
                  shouldStop = true;
                }
              } catch (err) {
                console.error("Failed to parse SSE data:", err);
              }

              // 초기화
              currentEvent = "";
              currentData = "";
            }
          }

          if (shouldStop) break;
        }

        if (shouldStop) break; // while 루프도 탈출
      }
    })
    .catch((error) => {
      clearTimeout(timeoutId);

      if (error.name === "AbortError") {
        callbacks.onAbort?.();
      } else {
        callbacks.onError?.(error);
      }
    });

  return controller;
}
