/**
 * 의도테스트 관련 타입 정의
 */

// IntentQuestion은 DetailDescriptionApiTypes에서 import
export type { IntentQuestion } from "@/features/problem/problemDetail/api/DetailDescription/DetailDescriptionApiTypes";

/**
 * 사용자 답변 상태
 * key: questionNumber, value: 답변 내용
 */
export interface IntentAnswers {
  [questionNumber: number]: string;
}

/**
 * 활성 하이라이팅 영역
 */
export interface ActiveHighlightArea {
  startLine: number;
  endLine: number;
}
