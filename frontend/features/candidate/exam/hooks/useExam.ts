import { useQuery } from "@tanstack/react-query";
import GetExam from "../api/examProblemApi";
import { GetExamResponse } from "../api/examProblemApiTypes";
import { TanstackQueryHookBase } from "@/types/customHookTypes";

interface UseExamReturn extends TanstackQueryHookBase {
  data: GetExamResponse | null;
}

/**
 * 시험 전체 정보 조회 훅
 *
 * @param examId - 시험 ID
 * @param options - useQuery options
 * @returns 시험 정보 (캐싱됨)
 */
export function useExam(examId: string, options?: { enabled?: boolean }): UseExamReturn {
  const query = useQuery({
    queryKey: ["exam", examId],
    queryFn: () => GetExam({ examId }),
    staleTime: Infinity,  // 시험 중에는 데이터 재검증 불필요
    gcTime: Infinity,     // 브라우저 새로고침 대비 무한 캐싱
    ...options,
  });

  return {
    data: query.data ?? null,
    isPending: query.isPending,
    error: query.error,
    refetch: query.refetch,
  };
}
