  import { apiClient } from "@/lib/api/client";
  import {
    EvaluateParams,
    EvaluateAssignmentParams,
    EvaluateAssignmentResponse,
    EvaluateWeaknessResponse,
    EvaluateIntentResponse,
  } from "./ProblemSolvingApiTypes";

  // !! 디버깅은 useEvaluateDebuggingSSE

  // 과제 채점 API
  export async function evaluateAssignment(
    params: EvaluateAssignmentParams
  ): Promise<EvaluateAssignmentResponse> {
    const endpoint = `/api/v1/evaluations/assignment/${params.problemId}`;
    const response = await apiClient.post<EvaluateAssignmentResponse>(endpoint, {
      language: params.language,
      files: params.files,
    });
    return response.data;
  }

  // 취약점 채점 API
  export async function evaluateWeakness(
    params: EvaluateParams
  ): Promise<EvaluateWeaknessResponse> {
    const endpoint = `/api/v1/evaluations/code-review/${params.problemId}`;
    const response = await apiClient.post<EvaluateWeaknessResponse>(endpoint, {
      userComments: params.userComments,
    });
    return response.data;
  }

  // 의도 채점 API
  export async function evaluateIntent(
    params: EvaluateParams
  ): Promise<EvaluateIntentResponse> {
    const endpoint = `/api/v1/evaluations/intent/${params.problemId}`;
    const response = await apiClient.post<EvaluateIntentResponse>(endpoint, {
      userComments: params.userComments,
    });

    return response.data;
  }