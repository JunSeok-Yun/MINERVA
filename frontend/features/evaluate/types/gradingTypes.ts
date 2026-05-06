export enum ProblemType {
  CODE_REVIEW = "CODE_REVIEW",
  INTENT = "INTENT",
  ASSIGNMENT = "ASSIGNMENT",
  DEBUG = "DEBUG",
}

export enum GradingStatus {
  GRADED = "GRADED",
  PENDING = "PENDING",
  GRADING = "GRADING",
}

export interface SolutionReview {
  questionNumber: number;
  startLine: number;
  endLine: number;
  comment: string;
}

export interface CodeReviewComment {
  questionNumber: number;
  startLine: number;
  endLine: number;
  comment: string;
}

export interface IntentComment {
  questionNumber: number;
  startLine: number;
  endLine: number;
  question: string;
  comment: string;
}

export interface SubmittedFile {
  filename: string;
  content: string;
  path: string;
}

export interface TestCaseResult {
  passed: boolean;
  executionTimeMs: number;
  hidden: boolean;
  io: {
    input: string;
    output: string;
    expected: string;
  } | null;
}

export interface GradingResult {
  passed: boolean;
  totalCount: number;
  totalCorrectCount: number;
  testCases: TestCaseResult[];
}

export interface BaseProblem {
  problemId: number;
  title: string;
  problemType: ProblemType;
  language: string;
  submissionDataId: string | null;
  submissionNumber: number | null;
  submittedAt: string | null;
  gradingStatus: GradingStatus;
  passed: boolean | null;
  graderId: number | null;
}

export interface CodeReviewProblem extends BaseProblem {
  problemType: ProblemType.CODE_REVIEW;
  totalQuestionCount: number;
  problemCode: string;
  solutionReviews: SolutionReview[];
  candidateCodeReviewComments: CodeReviewComment[] | null;
  correctQuestionCount: number | null;
}

export interface IntentProblem extends BaseProblem {
  problemType: ProblemType.INTENT;
  totalQuestionCount: number;
  problemCode: string;
  solutionIntentComments: IntentComment[];
  candidateIntentComments: IntentComment[] | null;
  correctQuestionCount: number | null;
}

export interface AssignmentProblem extends BaseProblem {
  problemType: ProblemType.ASSIGNMENT;
  solutionFiles: SubmittedFile[];
  candidateSubmittedFiles: SubmittedFile[] | null;
  candidateLanguage: string | null;
  gradingResult: GradingResult | null;
}

export interface DebugProblem extends BaseProblem {
  problemType: ProblemType.DEBUG;
  solutionFiles: SubmittedFile[];
  solutionEntryPoint: string;
  candidateSubmittedFiles: SubmittedFile[] | null;
  candidateLanguage: string | null;
  candidateEntryPoint: string | null;
  gradingResult: GradingResult | null;
}

export type Problem = CodeReviewProblem | IntentProblem | AssignmentProblem | DebugProblem;

export interface GradingData {
  examId: string;
  candidateId: number;
  candidateName: string;
  candidateEmail: string;
  problems: Problem[];
}

export interface GradingResponse {
  status: number;
  message: string;
  data: GradingData;
}

export interface Candidate {
  candidateId: number;
  candidateName: string;
  candidateEmail: string;
  submittedAt: string;
  correctProblemCount: number;
  totalProblemCount: number;
  gradingStatus: GradingStatus;
  passed: boolean | null;
}

export interface CandidatesListData {
  examId: string;
  candidates: Candidate[];
}

export interface CandidatesListResponse {
  status: number;
  message: string;
  data: CandidatesListData;
}

export interface ProblemGradingRequest {
  examId: string;
  candidateId: number;
  problemId: number;
  correctQuestionCount: number;
  totalQuestionCount: number;
  passed: boolean;
}
