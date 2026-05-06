import { useQuery, useQueryClient } from "@tanstack/react-query";
import { evaluateApi } from "../api/evaluateApi";
import { TanstackQueryHookBase } from "@/types/customHookTypes";
import { Test } from "../types/evaluateTypes";

interface UseTestsReturn extends TanstackQueryHookBase {
  tests: Test[];
}

interface UseTestByIdReturn extends TanstackQueryHookBase {
  test: Test | undefined;
}

// 기존 useTests
export const useTests = (): UseTestsReturn => {
  const { data, isPending, error, refetch } = useQuery({
    queryKey: ["tests"],
    queryFn: evaluateApi.getTests,
  });

  return {
    tests: data ?? [],
    isPending,
    error,
    refetch,
  };
};

// 상태별 시험 목록 조회 훅
export const useExamsByStatus = (
  status: 'active' | 'prepared' | 'completed',
  enabled: boolean = true
): UseTestsReturn => {
  const { data, isPending, error, refetch } = useQuery({
    queryKey: ["exams", status],
    queryFn: () => evaluateApi.getExamsByStatus(status),
    enabled,
  });

  return {
    tests: data ?? [],
    isPending,
    error,
    refetch,
  };
};

// 시험 ID로 단건 조회 훅
export const useTestById = (testId: string): UseTestByIdReturn => {
  const queryClient = useQueryClient();

  const { data, isPending, error, refetch } = useQuery({
    queryKey: ["test", testId],
    queryFn: () => {
      // 먼저 완료된 시험 목록 캐시에서 찾기 (API 호출 절약)
      const completedExams = queryClient.getQueryData<Test[]>(["exams", "completed"]);
      const cachedTest = completedExams?.find((test) => test.id === testId);

      if (cachedTest) {
        return Promise.resolve(cachedTest);
      }

      // 캐시에 없으면 API 호출 (mock 데이터 또는 실제 API)
      return evaluateApi.getTestById(testId);
    },
    enabled: !!testId,
  });

  return {
    test: data,
    isPending,
    error,
    refetch,
  };
};
