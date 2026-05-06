import type {
  GradingResponse,
  GradingData,
  CandidatesListResponse,
  CandidatesListData,
  ProblemGradingRequest
} from '@/features/evaluate/types/gradingTypes';
import { formatDateTime } from '@/lib/utils';
import { apiClient } from '@/lib/api/client';

/**
 * 채점 데이터 조회
 * @param examId 시험 ID
 * @param candidateId 응시자 ID
 * @returns 채점 데이터
 */
export const getGradingData = async (
  examId: string,
  candidateId: number
): Promise<GradingData> => {
  const result = await apiClient.get(`/api/v1/grading/exams/${examId}/${candidateId}`) as GradingResponse;

  // 날짜 포맷 변환
  return {
    ...result.data,
    problems: result.data.problems.map(problem => ({
      ...problem,
      submittedAt: formatDateTime(problem.submittedAt),
    })),
  };
};

/**
 * 응시자 목록 조회
 * @param examId 시험 ID
 * @returns 응시자 목록 데이터
 */
export const getCandidatesList = async (
  examId: string
): Promise<CandidatesListData> => {
  const result = await apiClient.get(`/api/v1/grading/exams/${examId}/candidates`) as CandidatesListResponse;

  // 날짜 포맷 변환
  return {
    ...result.data,
    candidates: result.data.candidates.map(candidate => ({
      ...candidate,
      submittedAt: formatDateTime(candidate.submittedAt),
    })),
  };
};

/**
 * 문제별 채점 결과 저장
 * @param request 채점 결과 저장 요청
 */
export const saveProblemGrading = async (
  request: ProblemGradingRequest
): Promise<void> => {
  await apiClient.post('/api/v1/grading/problems', request);
};

/**
 * 채점 결과 저장
 * @param examId 시험 ID
 * @param candidateId 응시자 ID
 * @param gradingData 채점 데이터
 */
export const saveGradingResult = async (
  examId: string,
  candidateId: number,
  gradingData: Partial<GradingData>
): Promise<void> => {
  await apiClient.put(`/api/v1/grading/exams/${examId}/${candidateId}`, gradingData);
};
