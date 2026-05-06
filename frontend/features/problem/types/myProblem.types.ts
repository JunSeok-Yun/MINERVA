// 내가 만든 문제 관련 타입

export type ProblemType = "DEBUGGING" | "ASSIGNMENT" | "INTENT" | "CODE_REVIEW";
export type ProblemMode = "PRACTICE" | "EXAM";
export type ProblemStatus = "PENDING" | "APPROVED" | "REJECTED";

export interface MyProblem {
  problemId: string;
  problemNo: number;
  title: string;
  problemType: ProblemType;
  problemMode: ProblemMode;
  tags: string[];
  status: ProblemStatus;
  createdAt: string;
}

export interface MyProblemsPageData {
  contents: MyProblem[];
  currentPage: number;
  totalPages: number;
  totalElements: number;
  size: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface MyProblemsResponse {
  status: number;
  message: string;
  data: MyProblemsPageData;
}

// 필터 관련 타입
export interface ProblemFilters {
  type?: ProblemType | "ALL";
  status?: ProblemStatus | "ALL";
  sortBy?: "latest" | "oldest";
}
