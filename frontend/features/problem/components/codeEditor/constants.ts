/**
 * CodeEditor 상수 정의
 */

// ============================================
// 기본값
// ============================================

export const DEFAULT_EDITOR_HEIGHT = "600px";

export const DEFAULT_EDITOR_OPTIONS = {
  minimap: { enabled: false },
  fontSize: 14,
  fontFamily: "'Consolas', 'Monaco', 'Menlo', 'Courier New', monospace", // Monaco Editor 기본 모노스페이스 폰트
  lineNumbers: "on" as const,
  glyphMargin: true,
  folding: true,
  lineDecorationsWidth: 10,
  lineNumbersMinChars: 3,
  scrollBeyondLastLine: false,
  automaticLayout: true,
} as const;

// ============================================
// CSS 클래스명
// ============================================

/**
 * Glyph Margin 버튼 관련
 */
export const GLYPH_CLASSES = {
  // 호버 버튼 (자유 모드)
  HOVER_BUTTON: "code-editor-hover-button",
  // 고정 버튼 (제한 모드)
  FIXED_BUTTON: "code-editor-fixed-button",
  // 리뷰 존재 표시
  HAS_REVIEW: "code-editor-has-review",
} as const;

/**
 * Decoration 클래스명
 */
export const DECORATION_CLASSES = {
  // 드래그 중 선택 영역
  DRAG_SELECTION: "code-editor-drag-selection",
  // 리뷰가 작성된 라인
  REVIEWED_LINE: "code-editor-reviewed-line",
  // 제한된 영역 (하이라이트)
  RESTRICTED_AREA: "code-editor-restricted-area",
  // 활성 리뷰 영역
  ACTIVE_REVIEW: "code-editor-active-review",
  // 의도테스트 활성 하이라이팅
  ACTIVE_INTENT_HIGHLIGHT: "code-editor-active-intent-highlight",
} as const;


// ============================================
// View Zone 크기
// ============================================

export const VIEW_ZONE_HEIGHT = {
  INPUT: 200, // 입력창 높이 (헤더 + textarea + 버튼 + 여백), 공백 높이와 같아야함.
  DISPLAY: 80, // 표시창 높이
  DISPLAY_MULTILINE: 120, // 여러 줄 표시창 높이
} as const;

// ============================================
// 색상 (Tailwind 클래스 사용)
// ============================================

export const COLORS = {
  // 버튼
  BUTTON_HOVER: "bg-blue-500/10 hover:bg-blue-500/20",
  BUTTON_ACTIVE: "bg-blue-500",

  // 하이라이트
  DRAG_HIGHLIGHT: "bg-blue-200/30",
  RESTRICTED_HIGHLIGHT: "bg-orange-200/20",
  REVIEWED_HIGHLIGHT: "bg-yellow-100/50",

  // 리뷰 존
  REVIEW_INPUT_BG: "bg-white",
  REVIEW_INPUT_BORDER: "border-gray-300",
  REVIEW_DISPLAY_BG: "bg-gray-50",
} as const;

// ============================================
// 메시지
// ============================================

export const MESSAGES = {
  HOVER_MESSAGE: "클릭하여 리뷰 작성 / 드래그하여 여러 줄 작성",
  DRAG_MESSAGE: "드래그하여 범위 선택",
  RESTRICTED_MESSAGE: "이 영역에 대한 답안을 작성하세요",
  SAVE_PLACEHOLDER: "리뷰를 입력하세요...",
  EMPTY_CONTENT: "내용을 입력해주세요",
} as const;

// ============================================
// 아이콘 (SVG Data URL)
// ============================================

/**
 * Glyph Margin에 표시할 SVG 아이콘
 */
export const ICONS = {
  // 호버 버튼 아이콘 (+ 모양)
  PLUS_BUTTON: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%233b82f6' stroke-width='2'%3E%3Cline x1='12' y1='5' x2='12' y2='19'/%3E%3Cline x1='5' y1='12' x2='19' y2='12'/%3E%3C/svg%3E`,

  // 고정 버튼 아이콘 (메시지 모양)
  MESSAGE_BUTTON: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%23f97316' stroke-width='2'%3E%3Cpath d='M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z'/%3E%3C/svg%3E`,

  // 리뷰 존재 아이콘 (체크 모양)
  CHECK_MARK: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%2310b981' stroke-width='2'%3E%3Cpolyline points='20 6 9 17 4 12'/%3E%3C/svg%3E`,

  // 숫자 표시 아이콘 생성 함수 (2개 이상의 리뷰)
  createNumberIcon: (num: number, color = '%23f97316') =>
    `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 16 16'%3E%3Ccircle cx='8' cy='8' r='7' fill='${color}' stroke='white' stroke-width='1'/%3E%3Ctext x='8' y='11' font-family='monospace' font-size='10' fill='white' text-anchor='middle'%3E${num}%3C/text%3E%3C/svg%3E`,

  // 드래그 화살표 아이콘
  DRAG_ARROW_DOWN: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%233b82f6' stroke-width='2'%3E%3Cpolyline points='7 10 12 15 17 10'/%3E%3C/svg%3E`,
  DRAG_ARROW_UP: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%233b82f6' stroke-width='2'%3E%3Cpolyline points='7 14 12 9 17 14'/%3E%3C/svg%3E`,
} as const;

// ============================================
// 리뷰 색상 팔레트
// ============================================

/**
 * 리뷰별 색상 팔레트 (순환 사용)
 * GitLab 스타일: 리뷰마다 구별되는 색상 할당
 */
export const REVIEW_COLOR_PALETTE = [
  '#ef4444', // 빨강 (red-500)
  '#f97316', // 주황 (orange-500)
  '#eab308', // 노랑 (yellow-500)
  '#22c55e', // 초록 (green-500)
  '#3b82f6', // 파랑 (blue-500)
  '#a855f7', // 보라 (purple-500)
  '#ec4899', // 분홍 (pink-500)
  '#06b6d4', // 청록 (cyan-500)
] as const;

/**
 * 색상별 CSS 클래스명 매핑
 */
export const COLOR_TO_CLASS_MAP: Record<string, string> = {
  '#ef4444': 'review-color-red',
  '#f97316': 'review-color-orange',
  '#eab308': 'review-color-yellow',
  '#22c55e': 'review-color-green',
  '#3b82f6': 'review-color-blue',
  '#a855f7': 'review-color-purple',
  '#ec4899': 'review-color-pink',
  '#06b6d4': 'review-color-cyan',
};

// ============================================
// Z-Index
// ============================================

export const Z_INDEX = {
  VIEW_ZONE: 100,
  OVERLAY_WIDGET: 200,
} as const;
