/**
 * Shared types for Intent Question and Code Review components
 * Used by both exam mode and practice mode
 */

/**
 * 하이라이트 인터페이스
 * Monaco 에디터에서 하이라이트된 코드 영역을 나타냅니다.
 */
export interface Highlight {
  id: string;
  start: { line: number; column: number };
  end: { line: number; column: number };
  comment?: string;
}

/**
 * 정답 리뷰 인터페이스
 * 코드의 특정 영역에 대한 정답 설명을 저장합니다.
 */
export interface SolutionReview {
  content: string;
  startLine?: number;
  endLine?: number;
}

/**
 * Highlight를 SolutionReview로 변환
 */
export function convertHighlightToSolutionReview(highlight: Highlight): SolutionReview {
  return {
    content: highlight.comment || "",
    startLine: highlight.start.line,
    endLine: highlight.end.line,
  };
}

/**
 * SolutionReview를 Highlight로 변환
 */
export function convertSolutionReviewToHighlight(review: SolutionReview): Highlight | null {
  if (!review.startLine || !review.endLine) return null;

  return {
    id: `hl-${Date.now()}-${Math.random()}`,
    start: { line: review.startLine, column: 1 },
    end: { line: review.endLine, column: 1 },
    comment: review.content,
  };
}
