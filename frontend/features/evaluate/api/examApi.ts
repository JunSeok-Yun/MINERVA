import { apiClient } from '@/lib/api/client';

/**
 * 시험 생성 API 요청 타입
 */
export interface CreateExamRequest {
  examTitle: string;
  examDescription?: string;
  startTime: string; // ISO 8601 format
  endTime: string; // ISO 8601 format
  problems: ProblemRequest[];
}

/**
 * 문제 요청 타입 (공통)
 */
interface BaseProblemRequest {
  problemNo: number;
  problemType: 'ASSIGNMENT' | 'DEBUGGING' | 'CODE_REVIEW' | 'INTENT';
  title: string;
  description?: string;
  language?: string;
}

/**
 * ASSIGNMENT 타입 문제
 */
interface AssignmentProblemRequest extends BaseProblemRequest {
  problemType: 'ASSIGNMENT';
  language: string;
  fileStructures: FileStructure[];
}

/**
 * DEBUGGING 타입 문제
 */
interface DebuggingProblemRequest extends BaseProblemRequest {
  problemType: 'DEBUGGING';
  language: string;
  timeoutMs?: number;
  memoryLimitMb?: number;
  fileStructures: FileStructure[];
  testCases: TestCase[];
}

/**
 * CODE_REVIEW 타입 문제
 */
interface CodeReviewProblemRequest extends BaseProblemRequest {
  problemType: 'CODE_REVIEW';
  content: string; // 리뷰할 코드
  language?: string;
  answers: ReviewAnswer[];
}

/**
 * INTENT 타입 문제
 */
interface IntentProblemRequest extends BaseProblemRequest {
  problemType: 'INTENT';
  content: string; // 분석할 코드
  language?: string;
  answers: IntentAnswer[];
}

/**
 * 통합 문제 타입
 */
export type ProblemRequest =
  | AssignmentProblemRequest
  | DebuggingProblemRequest
  | CodeReviewProblemRequest
  | IntentProblemRequest;

/**
 * 파일 구조
 */
export interface FileStructure {
  filePath: string;
  content: string;
}

/**
 * 테스트 케이스
 */
export interface TestCase {
  testCaseNumber: number;
  isHidden: boolean;
  inputData: string;
  outputData: string;
}

/**
 * 코드 리뷰 정답
 */
export interface ReviewAnswer {
  answerNumber: number;
  answer: string;
  startLine: number;
  endLine: number;
}

/**
 * 의도 파악 정답
 */
export interface IntentAnswer {
  questionNumber: number;
  question: string;
  answer: string;
  startLine?: number;
  endLine?: number;
}

/**
 * Draft 저장 API 응답 타입
 */
export interface SaveDraftResponse {
  status: number;
  message: string;
  data: {
    draftId: number;
  };
}

/**
 * Publish API 응답 타입
 */
export interface PublishExamResponse {
  status: number;
  message: string;
  data: {
    draftId: number;
  };
}

/**
 * Draft 조회 API 응답 타입
 */
export interface GetDraftResponse {
  status: number;
  message: string;
  data: {
    draftId: number;
    draftData: CreateExamRequest;
  };
}

/**
 * 시험 상세 조회 API 응답 타입
 */
export interface GetExamByIdResponse {
  status: number;
  message: string;
  data: {
    examId: string;
    examTitle: string;
    startTime: string;
    endTime: string;
    examStatus?: string; // 시험 상태 추가
    authorUserName: string;
    authorUserEmail: string;
    problems: Array<{
      problemId: string;
      problemNo: number;
      title: string;
      problemType: 'ASSIGNMENT' | 'DEBUGGING' | 'CODE_REVIEW' | 'INTENT';
      language?: string;
      createdAt: string;
      description?: string;
      // DEBUGGING 타입
      fileStructures?: FileStructure[];
      timeoutMs?: number;
      memoryLimitMb?: number;
      testCases?: TestCase[];
      // CODE_REVIEW / INTENT 타입
      content?: string;
      answers?: any[];
    }>;
  };
}

/**
 * 시험 임시 저장 API (draft)
 * @param request 시험 생성 요청 데이터
 * @returns 임시 저장된 draft ID
 */
export const saveDraftExam = async (request: CreateExamRequest): Promise<SaveDraftResponse> => {
  return apiClient.post('/api/v1/exams/draft', request);
};

/**
 * 시험 발행 API (publish)
 * Draft를 실제 시험으로 등록합니다.
 * @param request 시험 생성 요청 데이터 (자동으로 draft 저장됨)
 * @returns 발행된 시험 정보
 */
export const publishExam = async (request: CreateExamRequest): Promise<PublishExamResponse> => {
  // 항상 draft 저장 먼저
  await saveDraftExam(request);

  // 그 다음 publish
  return apiClient.post('/api/v1/exams/publish', {});
};

/**
 * Draft 존재 여부 확인 API
 * @returns draft 존재 여부
 */
export const checkDraftExists = async (): Promise<boolean> => {
  const response = await apiClient.get('/api/v1/exams/draft/exists') as { data: boolean };
  return response.data;
};

/**
 * Draft 조회 API
 * @returns 저장된 draft 데이터
 */
export const getDraftExam = async (): Promise<GetDraftResponse> => {
  return apiClient.get('/api/v1/exams/draft');
};

/**
 * Draft 삭제 API
 */
export const deleteDraftExam = async (): Promise<void> => {
  return apiClient.delete('/api/v1/exams/draft');
};

/**
 * 특정 시험 정보 조회 API (examId로 조회)
 * @param examId 시험 ID
 * @returns 시험 상세 정보
 */
export const getExamById = async (examId: string): Promise<GetExamByIdResponse> => {
  return apiClient.get(`/api/v1/exams/${examId}`);
};

/**
 * 시험 확정 API
 * @param examId 시험 ID
 * @returns 확정 결과
 */
export const confirmExam = async (examId: string): Promise<{ status: number; message: string; data: any }> => {
  return apiClient.patch(`/api/v1/exams/${examId}/confirm`, {});
};

/**
 * 등록된 응시자 목록 조회 API
 * @param examId 시험 ID
 * @returns 응시자 목록
 */
export interface CandidateResponse {
  name: string;
  email: string;
}

export const getCandidates = async (examId: string): Promise<{
  status: number;
  message: string;
  data: {
    candidates: CandidateResponse[]
  }
}> => {
  return apiClient.get(`/api/v1/user/candidates?examId=${examId}`);
};

/**
 * 응시자들에게 시험 안내 이메일 발송 API
 * @param examId 시험 ID
 * @returns 발송 결과
 */
export const sendExamEmails = async (examId: string): Promise<{
  status: number;
  message: string;
  data: any;
}> => {
  return apiClient.post(`/api/v1/user/${examId}/send-emails`, {});
};
