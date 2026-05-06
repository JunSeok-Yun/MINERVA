"use client";

import { useState, useCallback, useRef } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { fetchSSE } from "@/lib/api/sseClient";
import type {
  EvaluateDebuggingParams,
  EvaluateDebuggingTestCaseSSE,
  EvaluateDebuggingCompleteSSE,
} from "../api/ProblemSolvingApiTypes";
import { API_BASE_URL } from "@/lib/api/client";

/**
 * 디버깅 평가 SSE Hook
 *
 * @param problemId - 문제 ID
 * @param examId - 시험 ID (시험 모드일 때만 전달)
 * @returns submit, isPending, streamingCases, finalResult, reset
 *
 * @example
 * ```typescript
 * // Practice 모드
 * const { submit, isPending, streamingCases, finalResult, reset } =
 *   useEvaluateDebuggingSSE('123');
 *
 * // Exam 모드
 * const { submit, isPending, streamingCases, finalResult, reset } =
 *   useEvaluateDebuggingSSE('123', '778876770687831559');
 *
 * // 제출
 * submit({ problemId: '123', language: 'java', files: [...] });
 *
 * // 실시간 진행 상황
 * streamingCases.forEach(testCase => console.log(testCase));
 *
 * // 최종 결과
 * if (finalResult) {
 *   console.log('통과 여부:', finalResult.passed);
 * }
 * ```
 */

export function useEvaluateDebuggingSSE(problemId: string, examId?: string | null) {
  const queryClient = useQueryClient();

  // 상태 관리
  const [isPending, setIsPending] = useState(false);
  const [streamingCases, setStreamingCases] = useState<
    EvaluateDebuggingTestCaseSSE[]
  >([]);
  const [finalResult, setFinalResult] =
    useState<EvaluateDebuggingCompleteSSE | null>(null);
  const [error, setError] = useState<Error | null>(null);

  // AbortController 관리
  const abortControllerRef = useRef<AbortController | null>(null);

  // 제출 함수
  const submit = useCallback(
    (params: EvaluateDebuggingParams) => {
      // 초기화
      setIsPending(true);
      setStreamingCases([]);
      setFinalResult(null);
      setError(null);

      // 기존 연결 취소
      abortControllerRef.current?.abort();

      // Endpoint 분기: 시험 모드 vs Practice 모드
      const endpoint = examId
        ? `${API_BASE_URL}/api/v1/exam-submissions/debugging`
        : `${API_BASE_URL}/api/v1/evaluations/debugging/${params.problemId}`;

      // Request body 분기: 시험 모드일 때 examId와 problemNo 포함
      const requestBody = examId
        ? (() => {
            // queryClient에서 캐싱된 examData 가져오기
            const examData = queryClient.getQueryData<any>(["exam", examId]);

            if (!examData) {
              throw new Error(`Exam data not found for examId: ${examId}`);
            }

            // examData에서 현재 문제의 problemNo 찾기
            const currentProblem = examData.problems.find(
              (p: any) => p.problemId === problemId
            );

            if (!currentProblem) {
              throw new Error(`Problem not found: ${problemId}`);
            }

            return {
              examId,
              problemId: currentProblem.problemId,
              language: params.language,
              files: params.files,
            };
          })()
        : {
            language: params.language,
            files: params.files,
          };

      const controller = fetchSSE<
        EvaluateDebuggingTestCaseSSE,
        EvaluateDebuggingCompleteSSE
      >(
        endpoint,
        requestBody,
        {
          // case 이벤트: 실시간으로 테스트 케이스 추가
          onCase: (caseData) => {
            setStreamingCases((prev) => [...prev, caseData]);
          },

          // complete 이벤트: 최종 결과 저장 + 캐시 무효화
          onComplete: (completeData) => {
            setFinalResult(completeData);
            setIsPending(false);

            // TanStack Query 캐시 무효화 (Practice 모드일 때만)
            if (!examId) {
              // 1. 문제 상세
              queryClient.invalidateQueries({
                queryKey: ["problem", "debugging", problemId],
              });

              // 2. 문제 목록
              queryClient.invalidateQueries({
                queryKey: ["problemsList", "debugging"],
              });

              // 3. 제출 기록
              queryClient.invalidateQueries({
                queryKey: ["debuggingSubmissions", "mine", problemId],
              });
            }
          },

          // 에러 처리
          onError: (err) => {
            setError(err);
            setIsPending(false);
            console.error("[Error] SSE 디버깅 평가 실패:", err);
          },

          // 연결 취소
          onAbort: () => {
            setIsPending(false);
          },
        }
      );

      abortControllerRef.current = controller;
    },
    [problemId, queryClient, examId]
  );

  // 초기화 함수
  const reset = useCallback(() => {
    abortControllerRef.current?.abort();
    setStreamingCases([]);
    setFinalResult(null);
    setError(null);
    setIsPending(false);
  }, []);

  return {
    submit,
    isPending,
    streamingCases,
    finalResult,
    error,
    reset,
  };
}
