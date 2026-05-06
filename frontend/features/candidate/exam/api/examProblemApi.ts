import { apiClient } from "@/lib/api/client";
import { GetExamResponse } from "./examProblemApiTypes";

interface GetExamParams {
  examId: string
}

export default async function GetExam(params: GetExamParams): Promise<GetExamResponse> {
  const endpoint = `/api/v1/exams/${params.examId}`
  const response = await apiClient.get<GetExamResponse>(endpoint)

  return response.data
}