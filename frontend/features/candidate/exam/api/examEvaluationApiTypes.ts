import { UserComment } from "@/features/problem/problemSolving/api/ProblemSolvingApiTypes"
import { FileItem } from "@/features/problem/problemSolving/api/ProblemSolvingApiTypes"
import { Language } from "@/features/problem/types/problemTypes"
import { TestCaseResultItem } from "@/features/problem/problemSolving/api/ProblemSolvingApiTypes"

// 시험 문제 제출(평가)

// 디버깅 요청
export interface EvaluateExamDebuggingRequest {
  examId: string
  problemId: string
  language: Language
  files: FileItem[]
}

// 과제 요청
export interface EvaluateExamAssignmentRequest {
  examId: string
  problemId: string;
  language: Language;
  files: FileItem[];
}

// 과제 응답
export interface EvaluateExamAssignmentResponse {
  passed: boolean;
  testTotalCount: number;
  testPassedCount: number;
  testCaseResult: TestCaseResultItem[];
}

// 취약점 요청
export interface EvaluateExamWeaknessRequest {
  examId: string
  problemId: string
  userComments: UserComment[]
}

// 취약점 응답
export interface EvaluateExamWeaknessResponse {
  submissionId: string
  submissionNumber: number
}

// 의도 요청
export interface EvaluateExamIntentRequest {
  examId: string
  problemId: string
  userComments: UserComment[]
}

// 의도 응답
export interface EvaluateExamIntentResponse {
  submissionId: string
  submissionNumber: number
}
