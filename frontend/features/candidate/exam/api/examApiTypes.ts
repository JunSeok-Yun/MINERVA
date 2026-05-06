import { ProblemType } from "@/features/problem/types/problemTypes";

// 문제 상태
export type ProblemStatus = "not-attempted" | "temp-saved" | "submitted";


// 시험 문제
export interface ExamProblem {
  id: number;
  title: string;
  type: ProblemType;
  description: string;
  timeLimit?: number; // 문제별 제한 시간 (선택)
  maxScore: number;
}

// 문제별 응답
export interface ProblemAnswer {
  problemId: number;
  status: ProblemStatus;
  code?: string;
  uploadedFiles?: File[];
  lastSavedAt?: Date;
}

// 시험 정보
export interface ExamInfo {
  id: number;
  title: string;
  startTime: Date;
  endTime: Date;
  duration: number; // 분 단위
  totalProblems: number;
  problems: ExamProblem[];
}

// 서약 동의 상태
export interface PledgeAgreement {
  noLeakage: boolean; // 외부 유출 방지
  noCheating: boolean; // 부정행위 금지
  agreedAt?: Date;
}

// 자동 저장 상태
export interface AutoSaveStatus {
  isSaving: boolean;
  lastSavedAt: Date | null;
  error: string | null;
}

// 네트워크 상태
export interface NetworkStatus {
  isOnline: boolean;
  lastCheckedAt: Date;
}

// 시험 제출 데이터
export interface ExamSubmission {
  examId: number;
  answers: ProblemAnswer[];
  submittedAt: Date;
}
