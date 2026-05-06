import { apiClient } from "@/lib/api/client";
import {
  GetExamSubmissionResponse,
  GetExamDebuggingSubmissionDetailResponse,
  GetExamAssignmentSubmissionDetailResponse,
  GetExamWeaknessSubmissionDetailResponse,
  GetExamIntentSubmissionDetailResponse,
  GetExamProblemSubmissionStatusResponse,
} from "./examSubmissionApiTypes";

interface GetExamSubmissionParams {
  examId: string;
  problemId: string;
}

// 시험 문제 4종 제출내역 목록 조회
export async function GetExamSubmission(
  params: GetExamSubmissionParams
): Promise<GetExamSubmissionResponse> {
  const endpoint = `/api/v1/exam-submissions/history/${params.examId}/${params.problemId}`;
  const response = await apiClient.get<GetExamSubmissionResponse>(endpoint);

  return response.data;
}

// 시험 문제 제출내역 상세 조회

// 과제
export async function GetExamDebuggingSubmissionDetail(
  submissionId: string
): Promise<GetExamDebuggingSubmissionDetailResponse> {
  const endpoint = `/api/v1/exam-submissions/history/detail/debug/${submissionId}`;
  const response =
    await apiClient.get<GetExamDebuggingSubmissionDetailResponse>(endpoint);

  return response.data;
}

// 과제
export async function GetExamAssignmentSubmissionDetail(
  submissionId: string
): Promise<GetExamAssignmentSubmissionDetailResponse> {
  const endpoint = `/api/v1/exam-submissions/history/detail/assignment/${submissionId}`;
  const response =
    await apiClient.get<GetExamAssignmentSubmissionDetailResponse>(endpoint);

  return response.data;
}

// 리뷰
export async function GetExamWeaknessSubmissionDetail(
  submissionId: string
): Promise<GetExamWeaknessSubmissionDetailResponse> {
  const endpoint = `/api/v1/exam-submissions/history/detail/code-review/${submissionId}`;
  const response = await apiClient.get<GetExamWeaknessSubmissionDetailResponse>(
    endpoint
  );

  return response.data;
}

// 의도
export async function GetExamIntentSubmissionDetail(
  submissionId: string
): Promise<GetExamIntentSubmissionDetailResponse> {
  const endpoint = `/api/v1/exam-submissions/history/detail/intent/${submissionId}`;
  const response = await apiClient.get<GetExamIntentSubmissionDetailResponse>(
    endpoint
  );

  return response.data;
}

// 시험 문제 최근 제출 상태 조회
export async function GetExamProblemSubmissionStatus(
  examId: string,
  problemId: number
): Promise<GetExamProblemSubmissionStatusResponse> {
  const endpoint = `/api/v1/exam-submissions/history/${examId}/${problemId}/last`;
  const response = await apiClient.get<GetExamProblemSubmissionStatusResponse>(endpoint);

  return response.data;
}
