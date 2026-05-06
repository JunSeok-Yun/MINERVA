/**
 * 취약점 테스트 관련 타입 정의
 */

import type { Review } from "@/features/problem/components/codeEditor";

/**
 * 취약점 리뷰 (CodeEditor의 Review와 동일하지만, 명확성을 위해 re-export)
 */
export type WeaknessReview = Review;

/**
 * 취약점 답변 상태
 * key: reviewId, value: Review 객체
 *
 * CodeEditor에서 작성한 리뷰를 관리하기 위한 맵
 */
export interface WeaknessReviews {
  [reviewId: string]: WeaknessReview;
}
