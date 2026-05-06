/**
 * CodeEditor 관련 타입 정의
 */

// ============================================
// Review 관련 타입
// ============================================

/**
 * 리뷰 상태
 * - draft: 작성 중 (수정 가능)
 * - saved: 저장됨 (제출 전까지 수정/삭제 가능)
 */
export type ReviewStatus = "draft" | "saved";

/**
 * 리뷰 데이터 구조
 */
export interface Review {
  id: string;
  startLine: number;
  endLine: number;
  content: string;
  status: ReviewStatus;
  /** 리뷰 색깔 (세로 막대 및 인디케이터용, hex 코드) */
  color: string;
  /** ViewZone 표시 여부 (GitLab 스타일: 기본 숨김) */
  isVisible: boolean;
}

/**
 * 제한된 영역 (review-intent 모드에서 사용)
 * 서버에서 지정한 특정 영역에만 리뷰 작성 가능
 */
export interface RestrictedArea {
  id: string;
  startLine: number;
  endLine: number;
  // TODO: 서버 데이터 - 영역에 대한 설명이나 질문이 있을 수 있음
  // description?: string;
}

// ============================================
// Editor 모드 관련 타입
// ============================================

/**
 * 리뷰 작성 모드
 * - free: 모든 라인에 자유롭게 리뷰 작성 가능 (호버 버튼)
 * - restricted: 서버가 지정한 영역에만 리뷰 작성 가능 (고정 버튼)
 * - readonly: 리뷰 표시만 (수정/삭제 불가)
 */
export type ReviewMode = "free" | "restricted" | "readonly";

/**
 * Editor Variant 타입
 * 각 문제 타입에 맞는 사전 설정
 */
export type EditorVariant =
  | "debugging"
  | "assignment"
  | "review-weakness"
  | "review-intent"
  | "submission-history"
  | "problem-description"
  | "custom";

// ============================================
// Props 관련 타입
// ============================================

/**
 * CodeEditor 공통 Props
 */
export interface BaseCodeEditorProps {
  /** 표시할 코드 */
  code: string;
  /** 프로그래밍 언어 */
  language: string;
  /** 에디터 높이 (기본값: 600px) */
  height?: string;
  /** 클래스명 */
  className?: string;
}

/**
 * 코드 편집 관련 Props
 */
export interface EditableProps {
  /** 코드 편집 가능 여부 */
  editable?: boolean;
  /** 코드 변경 시 콜백 */
  onCodeChange?: (code: string) => void;
}

/**
 * 리뷰 시스템 관련 Props
 */
export interface ReviewSystemProps {
  /** 리뷰 기능 활성화 여부 */
  reviewEnabled?: boolean;
  /** 리뷰 모드 */
  reviewMode?: ReviewMode;
  /** 제한된 영역 목록 (restricted 모드에서 사용) */
  restrictedAreas?: RestrictedArea[];
  /** 초기 리뷰 목록 (readonly 모드에서 사용) */
  initialReviews?: Review[];
  /** 리뷰 변경 시 콜백 */
  onReviewsChange?: (reviews: Review[]) => void;
}

/**
 * 추가 표시 요소 Props (문제 설명 등에서 사용)
 */
export interface DisplayProps {
  /** 힌트 표시 여부 */
  showHints?: boolean;
  /** 하이라이트 표시 여부 */
  showHighlights?: boolean;
    /** 활성 하이라이팅 영역 (의도테스트 전용) */
  activeHighlightArea?: { startLine: number; endLine: number };
  /** 스크롤할 라인 번호 (카드 클릭 시 에디터 스크롤) */
  scrollToLine?: number;
  // TODO: 서버 데이터 - 힌트, 하이라이트 데이터 구조 정의 필요
  // hints?: Hint[];
  // highlights?: Highlight[];
}

/**
 * Variant Props (사전 설정 사용)
 */
export interface VariantCodeEditorProps
  extends BaseCodeEditorProps,
    Partial<EditableProps>,
    Partial<ReviewSystemProps>,
    Partial<DisplayProps> {
  /** Variant 타입 */
  variant: Exclude<EditorVariant, "custom">;
}

/**
 * Custom Props (직접 설정)
 */
export interface CustomCodeEditorProps
  extends BaseCodeEditorProps,
    EditableProps,
    ReviewSystemProps,
    DisplayProps {
  /** Custom 모드 */
  variant: "custom";
}

/**
 * CodeEditor 최종 Props (Variant | Custom)
 */
export type CodeEditorProps = VariantCodeEditorProps | CustomCodeEditorProps;

// ============================================
// 내부 사용 타입
// ============================================

/**
 * 드래그 상태
 */
export interface DragState {
  isDragging: boolean;
  startLine: number | null;
  endLine: number | null;
}

/**
 * View Zone 설정
 */
export interface ViewZoneConfig {
  reviewId: string;
  afterLineNumber: number;
  heightInPx: number;
  domNode: HTMLElement;
}

/**
 * Monaco Editor 인스턴스 타입 (전역 monaco)
 */
export type MonacoInstance = typeof import("monaco-editor");

// ============================================
// 파일 트리 관련 타입
// ============================================

/**
 * 파일 트리 노드
 * 파일과 폴더를 트리 구조로 표현
 */
export interface FileNode {
  /** 파일/폴더명 */
  name: string;
  /** 전체 경로 (예: "src/main/java/Solution.java") */
  path: string;
  /** 노드 타입 */
  type: "file" | "directory";
  /** 하위 노드 (폴더인 경우에만) */
  children?: FileNode[];
}
