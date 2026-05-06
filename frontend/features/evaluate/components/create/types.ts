import { QuestionType } from "@/features/evaluate/types/evaluateTypes";
import { FileStructure, TestCase as ExamTestCase } from "@/features/evaluate/api/examApi";
import {
  Highlight,
  SolutionReview,
  convertHighlightToSolutionReview as sharedConvertHighlightToSolutionReview,
  convertSolutionReviewToHighlight as sharedConvertSolutionReviewToHighlight,
} from "@/features/createproblem/shared/types";

// Re-export shared types for backwards compatibility
export type { Highlight, SolutionReview };

/**
 * 문제 인터페이스
 * 시험 문제의 기본 구조를 정의합니다.
 */
export interface Question {
  id: number;
  title: string;
  type: QuestionType;
  description?: string;
  solutionCode?: string;
  solutionReviews: SolutionReview[];
  fileStructures?: FileStructure[]; // ASSIGNMENT, DEBUGGING용
  testCases?: ExamTestCase[]; // DEBUGGING용
  language?: string; // 코드 언어
  timeoutMs?: number; // DEBUGGING용 시간 제한
  memoryLimitMb?: number; // DEBUGGING용 메모리 제한
}

/**
 * 응시자 인터페이스
 * 시험에 등록된 응시자 정보를 저장합니다.
 */
export interface Candidate {
  id: string;
  name: string;
  email: string;
  error: string;
}

/**
 * 임시 저장된 시험 인터페이스
 * 작성 중인 시험을 로컬 스토리지에 저장할 때 사용합니다.
 */
export interface DraftTest {
  id: string;
  title: string;              // testName → title로 변경
  startTime: string;
  endTime: string;
  questions: Question[];
  lastSaved: string;
}

/**
 * 문제 유형 문자열을 QuestionType enum으로 변환
 */
export function convertProblemTypeToQuestionType(problemType: string): QuestionType {
  switch (problemType) {
    case "리뷰-취약점":
      return QuestionType.CODE_REVIEW;
    case "리뷰-의도":
      return QuestionType.INTENT;
    case "디버그":
      return QuestionType.DEBUG;
    case "과제":
      return QuestionType.ASSIGNMENT;
    default:
      return QuestionType.CODE_REVIEW;
  }
}

/**
 * QuestionType enum을 문제 유형 문자열로 변환
 */
export function convertQuestionTypeToProblemType(questionType: QuestionType): string {
  switch (questionType) {
    case QuestionType.CODE_REVIEW:
      return "리뷰-취약점";
    case QuestionType.INTENT:
      return "리뷰-의도";
    case QuestionType.DEBUG:
      return "디버그";
    case QuestionType.ASSIGNMENT:
      return "과제";
    default:
      return "리뷰-취약점";
  }
}

/**
 * Highlight를 SolutionReview로 변환
 * Re-exported from shared types for backwards compatibility
 */
export const convertHighlightToSolutionReview = sharedConvertHighlightToSolutionReview;

/**
 * SolutionReview를 Highlight로 변환
 * Re-exported from shared types for backwards compatibility
 */
export const convertSolutionReviewToHighlight = sharedConvertSolutionReviewToHighlight;
