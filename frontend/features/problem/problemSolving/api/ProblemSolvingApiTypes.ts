import { Language } from "../../types/problemTypes";

// ##### 제출답안 평가 API 관련 타입

// 과제 평가 항목
export interface FileItem {
  path: string;
  content: string;
}

// 리뷰, 의도 평가 항목
export interface UserComment {
  questionNumber: number;
  comment: string;
}

// 디버깅 평가 파라미터
export interface EvaluateDebuggingParams {
  problemId: string;
  language: Language;
  files: FileItem[];
}

// 과제 평가 파라미터
export interface EvaluateAssignmentParams {
  problemId: string;
  language: Language;
  files: FileItem[];
}

// 리뷰, 의도 평가 공통 파라미터
export interface EvaluateParams {
  problemId: string;
  userComments: UserComment[];
  language?: Language;
}

// 평가 io
export interface IoItem {
  input: string;
  output: string;
  expected: string;
}

// 디버깅, 과제 평가 테케결과
export interface TestCaseResultItem {
  passed: boolean;
  executionTimeMs: number;
  hidden: boolean;
  io: {
    input: string;
    output: string;
    expected: string;
  };
}

// 디버깅 평가 case sse 타입
export interface EvaluateDebuggingTestCaseSSE extends TestCaseResultItem {
  memoryUsedMb: number;
}

// 디버깅 평가 complete sse 타입
export interface EvaluateDebuggingCompleteSSE {
  passed: boolean;
  testTotalCount?: number;
  testPassedCount?: number;
  totalExecutionTimeMs?: number;
  totalMemoryUsedMb?: number;
  testCases?: EvaluateDebuggingTestCaseSSE[];
  errorMessage?: string; // 컴파일/런타임 에러 메시지
}

// 과제 평가 응답
export interface EvaluateAssignmentResponse {
  passed: boolean;
  testTotalCount: number;
  testPassedCount: number;
  testCaseResult: TestCaseResultItem[];
}

// 취약점 평가 응답
export interface EvaluateWeaknessResponse {
  passed: boolean;
  coreCount: number;
  coreCorrectCount: number;
  totalCount: number;
  totalCorrectCount: number;
}

// 의도 평가 응답
export interface EvaluateIntentResponse {
  passed: boolean;
  totalCount: number;
  totalCorrectCount: number;
}

// useMutation Hook을 위한 Union Type
export type EvaluateUnionParams =
  | EvaluateAssignmentParams
  | EvaluateParams;

export type EvaluateUnionResponse =
  | EvaluateAssignmentResponse
  | EvaluateIntentResponse
  | EvaluateWeaknessResponse;
