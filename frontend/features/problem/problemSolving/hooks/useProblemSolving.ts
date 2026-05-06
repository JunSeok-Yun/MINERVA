"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { usePathname } from "next/navigation";
import { QueryClient } from "@tanstack/react-query";
import {
  evaluateAssignment,
  evaluateWeakness,
  evaluateIntent,
} from "../api/ProblemSolvingApi";
import type {
  EvaluateAssignmentParams,
  EvaluateParams,
} from "../api/ProblemSolvingApiTypes";
import type { ProblemType } from "../../types/problemTypes";
import {
  evaluateExamAssignment,
  evaluateExamIntent,
  evaluateExamWeakness,
} from "@/features/candidate/exam/api/examEvaluationApi";
import { useExamId } from "@/features/candidate/exam/utils/examMode";

// 제출 후 캐시 무효화(연습모드)
function updateCacheAfterEvaluate(
  queryClient: QueryClient,
  problemType: ProblemType,
  problemId: string,
  passed: boolean
) {
  // 1. 문제 상세 캐시 무효화 (서버에서 최신 데이터 가져오기)
  queryClient.invalidateQueries({
    queryKey: ["problem", problemType, problemId],
  });

  // 2. 문제 목록 캐시 무효화 (서버에서 최신 데이터 가져오기)
  queryClient.invalidateQueries({
    queryKey: ["problemsList", problemType],
  });

  // 3. 제출기록 무효화 - 문제 타입별 올바른 쿼리 키 사용
  // useSubmissions.ts의 실제 쿼리 키와 일치시킴
  const submissionQueryKeyMap = {
    debugging: "debuggingSubmissions",
    assignment: "assignmentSubmissions",
    "review-weakness": "weaknessSubmissions",
    "review-intent": "intentSubmissions",
  } as const;

  const submissionQueryKey = submissionQueryKeyMap[problemType];

  // 실제 쿼리 키: ["weaknessSubmissions", "mine", problemId]
  queryClient.invalidateQueries({
    queryKey: [submissionQueryKey, "mine", problemId],
  });
}

// 평가 훅 생성
function createEvaluateHook<
  TParams extends { problemId: string },
  TPracticeResponse extends { passed: boolean },
  TExamResponse,
>(
  problemType: ProblemType,
  practiceApiFunction: (params: TParams) => Promise<TPracticeResponse>,
  examApiFunction?: (params: any) => Promise<TExamResponse>
) {
  return function useEvaluate(problemId: string) {
    const pathname = usePathname();
    const queryClient = useQueryClient();
    const isExam = pathname.includes("/exam");
    const examId = useExamId();  // ✅ AuthStore에서 examId 가져오기

    const mutation = useMutation<TPracticeResponse | TExamResponse, Error, TParams>({
      mutationFn: (params: TParams) => {
        // 시험모드 && examApiFunction 있으면
        if (isExam && examId && examApiFunction) {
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

          return examApiFunction({
            ...params,
            examId,
            problemId: currentProblem.problemId,
          });
        }

        // 연습모드
        return practiceApiFunction(params);
      },

      onSuccess: (data) => {
        // isExam 모드로 분기
        if (!isExam) {
          // 연습모드: 캐시 무효화
          updateCacheAfterEvaluate(
            queryClient,
            problemType,
            problemId,
            (data as unknown as TPracticeResponse).passed
          );
        }
        // 시험모드 응답이면 캐시 무효화 안함(불필요)
      },

      onError: (err) => {
        console.error(`[Error] ${problemType} 평가 제출 실패:`, err);
      },
    });

    return {
      submit: mutation.mutate,
      isPending: mutation.isPending,
      isSuccess: mutation.isSuccess,
      isError: mutation.isError,
      error: mutation.error,
      data: mutation.data ?? null,
      reset: mutation.reset,
    };
  };
}

export const useEvaluateAssignment = createEvaluateHook(
  "assignment",
  evaluateAssignment,
  evaluateExamAssignment
);

export const useEvaluateWeakness = createEvaluateHook(
  "review-weakness",
  evaluateWeakness,
  evaluateExamWeakness
);

export const useEvaluateIntent = createEvaluateHook(
  "review-intent",
  evaluateIntent,
  evaluateExamIntent
);
