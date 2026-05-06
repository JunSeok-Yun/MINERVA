import type { fileStructure } from "@/features/problem/problemDetail/api/DetailDescription/DetailDescriptionApiTypes";
import { TestCasesItem } from "@/features/problem/problemDetail/api/DetailDescription/DetailDescriptionApiTypes";
import { IntentQuestion } from "@/features/problem/problemDetail/api/DetailDescription/DetailDescriptionApiTypes";
import { Language } from "@/features/problem/types/problemTypes";

export interface ExamDetailCommon {
  problemId: string;
  problemNo: number;
  title: string;
  problemType: string;
  language: Language;
  description: string;
}

// 디버깅
export interface ExamDebuggingDetail extends ExamDetailCommon {
  testCases: TestCasesItem[];
  fileStructures: fileStructure[];
  timeoutMs: number;
  memoryLimitMb: number;
}

// 과제
export interface ExamAssignmentDetail extends ExamDetailCommon {
  fileStructures: fileStructure[];
}

// 취약점
export interface ExamWeaknessDetail extends ExamDetailCommon {
  content: string;
}

// 의도
export interface ExamIntentDetail extends ExamDetailCommon {
  highlights: IntentQuestion[];
  content: string; // 코드
}

export type GetExamItem =
  | ExamWeaknessDetail
  | ExamIntentDetail
  | ExamDebuggingDetail
  | ExamAssignmentDetail;

export interface GetExamResponse {
  examId: string;
  examTitle: string;
  startTime: string; // 시작 시간
  endTime: string;  // 끝 시간
  authorUserName: string;
  authorUserEmail: string;
  problems: GetExamItem[];
}
