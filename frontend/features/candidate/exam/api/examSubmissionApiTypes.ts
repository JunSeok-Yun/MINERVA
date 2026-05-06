import { FileItem } from "@/features/problem/problemSolving/api/ProblemSolvingApiTypes";
import { Language } from "@/features/problem/types/problemTypes";
import { TestCasesItem } from "@/features/problem/problemDetail/api/DetailDescription/DetailDescriptionApiTypes";
import { ProblemType } from "@/features/createproblem/api";

export interface GetExamSubmissionItem {
  id: string; // 이게 submissionId
  problemType: string; // convertProblemType으로 매핑해줘야됨
  submissionNumber: number;
  submittedAt: string; // fotmatDateTime으로 수정해줘야함
  passed?: boolean; // 리뷰랑 의도는 아예 필드가 안 옴
}

// 시험 문제 제출내역 목록 조회
export interface GetExamSubmissionResponse {
  histories: GetExamSubmissionItem[];
}

// 시험 문제 제출내역 상세 조회

// 디버깅 테케

// 디버깅
export interface GetExamDebuggingSubmissionDetailResponse {
  files: FileItem[];
  language: Language;
  submittedAt: string;
  totalCorrectCount: number; // 맞은 테케
  totalCaseCount: number; // 전체 테케
  passed: boolean;
  totalExecutionTimeMs: number; // 총 소모 시간
  totalMemoryUsedMb: number; // 총 소모 메모리
}

// 과제
export interface GetExamAssignmentSubmissionDetailResponse {
  submittedAt: string;
  totalCorrectCount: number;
  totalCaseCount: number;
  passed: boolean;
  language: Language;
  files: FileItem[];
}

// 리뷰, 의도 아이템
export interface commentsItem {
  questionNumber: number;
  startLine: number;
  endLine: number;
  comment: string;
}

// 리뷰
export interface GetExamWeaknessSubmissionDetailResponse {
  id: string;
  problemType: ProblemType;
  submissionNumber: number;
  submittedAt: string;
  comments: commentsItem[]; // 이건 내가 작성한 리뷰의 시작과 끝라인, questionNumber가 사실상 reviewNumber겠지? comment는 내가 작성한 리뷰
}

// 의도
export interface GetExamIntentSubmissionDetailResponse {
  id: string;
  problemType: ProblemType;
  submissionNumber: number;
  submittedAt: string;
  comments: commentsItem[]; // 이건 문제에서 나온 문제의 시작과 끝라인, questionNumber가 문제번호, comment가 라인에 대한 질문
}

// 시험 문제 최근 제출 상태 조회
export interface GetExamProblemSubmissionStatusResponse {
  problemId: number;
  problemType: "ASSIGNMENT" | "DEBUG" | "CODE_REVIEW" | "INTENT";
  submitted: boolean;
  submittedAt: string | null; // ISO 8601 format, 미제출 시 null
  passed: boolean | null; // ASSIGNMENT, DEBUG만 해당 (CODE_REVIEW, INTENT는 null)
}
