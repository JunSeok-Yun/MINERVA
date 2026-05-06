export enum QuestionType {
  CODE_REVIEW = "CODE_REVIEW",
  INTENT = "INTENT",
  ASSIGNMENT = "ASSIGNMENT",
  DEBUG = "DEBUG",
}

export interface ScoreDistribution {
  labels: string[];
  data: number[];
}

export interface QuestionStatistics {
  correctCount: number;
  incorrectCount: number;
  averageScore: number;
  scoreDistribution: ScoreDistribution;
}

export interface SolutionReview {
  id: string;
  startLine: number;
  endLine: number;
  content: string;
  status: "draft" | "saved";
  isCore?: boolean;
}

export interface Question {
  id: number;
  title: string;
  type: QuestionType;
  description?: string;
  statistics?: QuestionStatistics;
  solutionCode?: string;
  solutionReviews?: SolutionReview[];
}

export interface SubmittedReview {
  id: string;
  startLine: number;
  endLine: number;
  content: string;
  status: "draft" | "saved";
}

export interface Candidate {
  id: string;
  name: string;
  email: string;
  startedAt?: string; // 시험 시작 시간
  submittedAt?: string; // 시험 제출 시간
  status: "graded" | "grading" | "pending";
  passed?: boolean; // 합격 여부 (채점 완료 시에만 존재)
  correctAnswers?: number; // 정답 개수 (채점 완료 시)
  totalQuestions?: number; // 전체 문제 개수
  submittedCode?: string;
  submittedReviews?: SubmittedReview[];
}

// 시험 상태를 나타내는 enum
export enum ExamStatus {
  DRAFT = "DRAFT",               // 임시저장 (아직 서버에 저장되지 않음)
  CREATED = "CREATED",           // 생성됨 (저장되었지만 응시자 등록 전)
  PREPARING = "PREPARING",       // 준비 중 (응시자 등록 중, 시험 미확정)
  SCHEDULED = "SCHEDULED",       // 예정됨 (시험 확정됨, 시작 전)
  IN_PROGRESS = "IN_PROGRESS",   // 진행 중 (시험 진행 중)
  GRADING = "GRADING",           // 채점 중 (시험 종료, 채점 진행 중)
  COMPLETED = "COMPLETED",       // 완료 (채점 완료)
}

export interface Test {
  id: string;
  name: string;
  startTime: string;
  endTime: string;
  candidates: number;
  completionRate: number;
  questions: Question[];
  candidateList: Candidate[];
  examStatus: ExamStatus; // 시험 상태
}

// API Response 타입들
export interface ExamDto {
  examId: string;
  examName: string;
  startTime: string | null;
  endTime: string | null;
  totalCandidates: number;
  submittedCandidates?: number;
  gradedCandidates?: number;
  examStatus: ExamStatus;
  createdAt: string;
  updatedAt: string;
}

export interface ExamsApiResponse {
  success?: boolean;
  status?: number;
  message: string;
  data: {
    exams: ExamDto[];
    totalCount?: number;
  };
}

// 시험 단건 조회 API Response
export interface ExamDetailApiResponse {
  success?: boolean;
  status?: number;
  message: string;
  data: ExamDto;
}

// 시험 통계 API 타입들
export interface ProblemStatistics {
  problemId: number;
  problemTitle: string;
  problemType: QuestionType;
  averageCorrectQuestionCount: number;
  totalQuestionCount: number;
}

export interface ExamStatistics {
  examId: string;
  totalCandidateCount: number;
  submittedCount: number;
  passedCount: number;
  failedCount: number;
  averageCorrectProblemCount: number;
  problemStatistics: ProblemStatistics[];
}

export interface ExamStatisticsApiResponse {
  status: number;
  message: string;
  data: ExamStatistics;
}
