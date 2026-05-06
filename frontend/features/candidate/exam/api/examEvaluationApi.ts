import { apiClient } from "@/lib/api/client";
import { UserComment } from "@/features/problem/problemSolving/api/ProblemSolvingApiTypes";
import { EvaluateExamAssignmentRequest, EvaluateExamAssignmentResponse, EvaluateExamIntentRequest, EvaluateExamIntentResponse, EvaluateExamWeaknessRequest, EvaluateExamWeaknessResponse } from "./examEvaluationApiTypes";

// 이거 request에 뭐 섞이는 지 확인

// 과제 제출
export async function evaluateExamAssignment(request: EvaluateExamAssignmentRequest): Promise<EvaluateExamAssignmentResponse> {
  const endpoint = `/api/v1/exam-submissions/assignment`
  const response = await apiClient.post<EvaluateExamAssignmentResponse>(endpoint, request)

  return response.data
}

// 취약점 제출
export async function evaluateExamWeakness(request: EvaluateExamWeaknessRequest): Promise<EvaluateExamWeaknessResponse> {
  const endpoint = `/api/v1/exam-submissions/code-review`
  const response = await apiClient.post<EvaluateExamWeaknessResponse>(endpoint, request)

  return response.data
}

// 의도 제출
export async function evaluateExamIntent(request: EvaluateExamIntentRequest): Promise<EvaluateExamIntentResponse> {
  const endpoint = `/api/v1/exam-submissions/intent`
  const response = await apiClient.post<EvaluateExamIntentResponse>(endpoint, request)

  return response.data
}