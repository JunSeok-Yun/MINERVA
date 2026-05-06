/**
 * CodeEditor Variant 설정
 *
 * 각 문제 타입에 맞는 사전 설정을 정의합니다.
 * 필요에 따라 이 설정을 조정하여 사용하세요.
 */

import { EditorVariant, ReviewMode } from "./types";

/**
 * Variant별 설정 타입
 */
interface VariantConfig {
  editable: boolean;
  reviewEnabled: boolean;
  reviewMode: ReviewMode;
  showHints?: boolean;
  showHighlights?: boolean;
}

/**
 * Variant 설정 맵
 *
 * NOTE: 이 설정은 기본값입니다. 필요에 따라 수정하여 사용하세요.
 */
export const VARIANT_CONFIGS: Record<
  Exclude<EditorVariant, "custom">,
  VariantConfig
> = {
  /**
   * 디버깅 테스트
   * - 코드 편집 가능
   * - 자유롭게 리뷰 작성 가능
   */
  debugging: {
    editable: true,
    reviewEnabled: false,
    reviewMode: "free",
  },

  /**
   * 과제 테스트
   * - 코드 편집 가능
   * - 리뷰 기능 비활성화 (다중 파일 편집에 집중)
   */
  assignment: {
    editable: true,
    reviewEnabled: false,
    reviewMode: "free",
  },

  /**
   * 취약점 파악 테스트
   * - 코드 편집 불가 (읽기 전용)
   * - 자유롭게 리뷰 작성 가능
   */
  "review-weakness": {
    editable: false,
    reviewEnabled: true,
    reviewMode: "free",
  },

  /**
   * 의도 서술 테스트
   * - 코드 편집 불가 (읽기 전용)
   * - 리뷰 작성 불가 (Question 카드로 답변)
   * - 외부에서 제어하는 하이라이팅만 표시
   */
  "review-intent": {
    editable: false,
    reviewEnabled: false,
    reviewMode: "readonly",
    showHighlights: false,
  },

  /**
   * 제출 기록 보기
   * - 코드 편집 불가
   * - 작성된 리뷰만 표시 (수정/삭제 불가)
   */
  "submission-history": {
    editable: false,
    reviewEnabled: true,
    reviewMode: "readonly",
  },

  /**
   * 문제 설명 보기
   * - 코드 편집 불가
   * - 리뷰 기능 없음
   * - 힌트와 하이라이팅 표시
   */
  "problem-description": {
    editable: false,
    reviewEnabled: false,
    reviewMode: "readonly",
    showHints: true,
    showHighlights: true,
  },
};

/**
 * Variant 설정 가져오기
 */
export function getVariantConfig(
  variant: Exclude<EditorVariant, "custom">
): VariantConfig {
  return VARIANT_CONFIGS[variant];
}

/**
 * Variant 설명 (디버깅/문서화용)
 */
export const VARIANT_DESCRIPTIONS: Record<
  Exclude<EditorVariant, "custom">,
  string
> = {
  debugging: "디버깅 테스트 - 코드 수정 및 자유 리뷰",
  assignment: "과제 테스트 - 코드 작성 및 자유 리뷰",
  "review-weakness": "취약점 파악 - 코드 분석 및 자유 리뷰",
  "review-intent": "의도 서술 - 지정 영역에 대한 설명 작성",
  "submission-history": "제출 기록 - 제출한 코드 및 리뷰 조회",
  "problem-description": "문제 설명 - 초기 코드 및 힌트 확인",
};
