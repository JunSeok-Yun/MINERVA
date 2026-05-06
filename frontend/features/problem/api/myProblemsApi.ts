// 1. 외부 라이브러리

// 2. 내부 절대경로
import { apiClient } from "@/lib/api/client";

// 3. 상대경로

// 4. 타입
import type { MyProblemsResponse, MyProblemsPageData } from "../types/myProblem.types";

/**
 * 내가 만든 문제 목록 조회
 * @param page 페이지 번호 (0부터 시작)
 * @param size 페이지당 문제 수
 */
export const getMyProblems = async (
  page: number = 0,
  size: number = 10,
): Promise<MyProblemsPageData> => {
  const response = await apiClient.get<MyProblemsResponse>(
    "/api/v1/problems/me",
    {
      params: { page, size },
    }
  );
  
  console.log("=== getMyProblems API Response ===");
  console.log("Full response:", response);
  console.log("response.data:", response.data);
  console.log("response.data.data:", response.data?.data);
  console.log("===================================");
  
  // API 응답이 이미 MyProblemsPageData 형태인 경우
  if (response.data && 'contents' in response.data) {
    return response.data as unknown as MyProblemsPageData;
  }
  
  // API 응답이 { data: MyProblemsPageData } 형태인 경우
  if (response.data && response.data.data) {
    return response.data.data;
  }
  
  // 예상치 못한 응답 구조
  console.error("Unexpected API response structure:", response.data);
  throw new Error("Invalid API response structure");
};
