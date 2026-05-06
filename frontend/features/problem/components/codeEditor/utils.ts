/**
 * CodeEditor 유틸리티 함수
 */

import { RestrictedArea, Review } from "./types";

/**
 * 특정 라인이 제한된 영역 내에 있는지 확인
 */
export function isLineInRestrictedArea(
  lineNumber: number,
  restrictedAreas: RestrictedArea[]
): boolean {
  return restrictedAreas.some(
    (area) => lineNumber >= area.startLine && lineNumber <= area.endLine
  );
}

/**
 * 특정 라인을 포함하는 제한된 영역 찾기
 */
export function findRestrictedAreaForLine(
  lineNumber: number,
  restrictedAreas: RestrictedArea[]
): RestrictedArea | undefined {
  return restrictedAreas.find(
    (area) => lineNumber >= area.startLine && lineNumber <= area.endLine
  );
}

/**
 * 두 라인 번호의 범위 정규화 (작은 값, 큰 값 순으로 반환)
 */
export function normalizeLineRange(
  line1: number,
  line2: number
): [number, number] {
  return line1 <= line2 ? [line1, line2] : [line2, line1];
}

/**
 * 특정 라인 범위에 이미 리뷰가 있는지 확인
 */
export function hasReviewInRange(
  startLine: number,
  endLine: number,
  reviews: Review[]
): boolean {
  return reviews.some(
    (review) =>
      !(review.endLine < startLine || review.startLine > endLine)
  );
}

/**
 * 특정 라인에 작성된 리뷰 찾기
 */
export function findReviewsAtLine(
  lineNumber: number,
  reviews: Review[]
): Review[] {
  return reviews.filter(
    (review) => lineNumber >= review.startLine && lineNumber <= review.endLine
  );
}

/**
 * 라인 범위 문자열 생성 (예: "3줄" 또는 "3-5줄")
 */
export function formatLineRange(startLine: number, endLine: number): string {
  if (startLine === endLine) {
    return `${startLine}줄`;
  }
  return `${startLine}-${endLine}줄`;
}

/**
 * ID 생성 (nanoid 사용)
 */
export function generateId(): string {
  // nanoid 대신 간단한 ID 생성 (nanoid가 설치되어 있다면 해당 라이브러리 사용)
  return `${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
}

/**
 * 리뷰 정렬 (라인 번호 순)
 */
export function sortReviewsByLine(reviews: Review[]): Review[] {
  return [...reviews].sort((a, b) => a.startLine - b.startLine);
}

/**
 * 제한된 영역 정렬 (라인 번호 순)
 */
export function sortRestrictedAreasByLine(
  areas: RestrictedArea[]
): RestrictedArea[] {
  return [...areas].sort((a, b) => a.startLine - b.startLine);
}
