import { Test, ExamsApiResponse, ExamDto, ExamStatistics, ExamStatisticsApiResponse } from "../types/evaluateTypes";
import { mockTests } from "./mockData";
import { apiClient } from "@/lib/api/client";
import { formatDateTime } from "@/lib/utils";

// API response를 Test 타입으로 변환하는 함수
const mapExamDtoToTest = (exam: ExamDto): Test => {
  // completionRate 계산: 완료된 시험은 gradedCandidates, 진행중/준비중은 submittedCandidates 사용
  let completionRate = 0;
  if (exam.totalCandidates > 0) {
    if (exam.gradedCandidates !== undefined) {
      completionRate = (exam.gradedCandidates / exam.totalCandidates) * 100;
    } else if (exam.submittedCandidates !== undefined) {
      completionRate = (exam.submittedCandidates / exam.totalCandidates) * 100;
    }
  }

  return {
    id: exam.examId,
    name: exam.examName,
    startTime: formatDateTime(exam.startTime),
    endTime: formatDateTime(exam.endTime),
    candidates: exam.totalCandidates,
    completionRate,
    questions: [], // API에서 제공하지 않으므로 빈 배열
    candidateList: [], // API에서 제공하지 않으므로 빈 배열
    examStatus: exam.examStatus,
  };
};

export const evaluateApi = {
  // 모든 시험 목록 조회
  getTests: async (): Promise<Test[]> => {
    // Mock 데이터 반환 (개발용)
    return new Promise((resolve) => {
      setTimeout(() => resolve(mockTests), 500);
    });
  },

  // 상태별 시험 목록 조회
  getExamsByStatus: async (status: 'active' | 'prepared' | 'completed'): Promise<Test[]> => {
    try {
      // 상태별 endpoint 매핑
      const endpointMap = {
        active: '/api/v1/exams/active',
        prepared: '/api/v1/exams/prepared',
        completed: '/api/v1/exam-results/completed',
      };

      const endpoint = endpointMap[status];
      const response = await apiClient.get(endpoint) as ExamsApiResponse;
      console.log(`${status} API Response:`, response); // 디버깅용

      // 응답 구조 검증
      if (!response?.data?.exams) {
        console.error('Invalid API response structure:', response);
        return [];
      }

      return response.data.exams.map(mapExamDtoToTest);
    } catch (error) {
      console.error(`Failed to fetch ${status} exams:`, error);
      throw error;
    }
  },

  // 특정 시험 상세 조회
  getTestById: async (testId: string): Promise<Test | undefined> => {
    // mock 데이터에서 찾기 (active, prepared 시험용)
    const mockTest = mockTests.find((t) => t.id === testId);
    if (mockTest) {
      return new Promise((resolve) => {
        setTimeout(() => resolve(mockTest), 300);
      });
    }

    // 완료된 시험은 useTestById 훅에서 캐시를 통해 처리됨
    // 단건 조회 API가 없으므로 여기서는 undefined 반환
    return undefined;
  },

  // 시험 통계 조회
  getExamStatistics: async (examId: string): Promise<ExamStatistics | undefined> => {
    try {
      // apiClient는 이미 response.data를 반환함 (interceptor 참조)
      const response = await apiClient.get(`/api/v1/exam-results/${examId}/statistics`) as ExamStatisticsApiResponse;
      console.log('Exam Statistics Response:', response); // 디버깅용

      // 응답 구조 검증
      if (!response?.data) {
        console.error('Invalid exam statistics response:', response);
        return undefined;
      }

      return response.data;
    } catch (error) {
      console.error(`Failed to fetch exam statistics for ${examId}:`, error);
      return undefined;
    }
  },
};
