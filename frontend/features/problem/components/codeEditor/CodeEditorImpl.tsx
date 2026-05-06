/**
 * CodeEditor 실제 구현
 *
 * 모든 훅을 통합하여 GitLab 스타일 코드 리뷰 에디터 제공
 */

"use client";

import React, { useRef, useState, useEffect } from "react";
import Editor, { OnMount } from "@monaco-editor/react";
import type * as monaco from "monaco-editor";
import {
  BaseCodeEditorProps,
  EditableProps,
  ReviewSystemProps,
  DisplayProps,
  RestrictedArea,
  Review,
} from "./types";
import { DEFAULT_EDITOR_HEIGHT, DEFAULT_EDITOR_OPTIONS } from "./constants";
import { cn } from "@/lib/utils";

// Hooks
import { useReviewSystem } from "./hooks/useReviewSystem";
import { useGlyphMarginButton } from "./hooks/useGlyphMarginButton";
import { useDragSelection } from "./hooks/useDragSelection";
import { useGlyphMarginClick } from "./hooks/useGlyphMarginClick";
import { useEditorDecorations } from "./hooks/useEditorDecorations";
import { useViewZones } from "./hooks/useViewZones";

// ✅ 빈 배열을 컴포넌트 외부 상수로 정의 (참조 안정성)
const EMPTY_RESTRICTED_AREAS: RestrictedArea[] = [];
const EMPTY_INITIAL_REVIEWS: Review[] = [];

export interface CodeEditorImplProps
  extends BaseCodeEditorProps,
    EditableProps,
    ReviewSystemProps,
    DisplayProps {}

export function CodeEditorImpl({
  // Base props
  code,
  language,
  height = DEFAULT_EDITOR_HEIGHT,
  className,

  // Editable props
  editable = false,
  onCodeChange,

  // Review system props
  reviewEnabled = false,
  reviewMode = "free",
  restrictedAreas = EMPTY_RESTRICTED_AREAS,  // ✅ 상수 사용
  initialReviews = EMPTY_INITIAL_REVIEWS,    // ✅ 상수 사용
  onReviewsChange,

  // Display props
  showHints = false,
  showHighlights = false,
  activeHighlightArea,
  scrollToLine,
}: CodeEditorImplProps) {
  const editorRef = useRef<monaco.editor.IStandaloneCodeEditor | null>(null);
  const [editor, setEditor] = useState<monaco.editor.IStandaloneCodeEditor | null>(null);

  // TailwindCSS dark mode 감지하여 Monaco 테마 자동 전환
  const [theme, setTheme] = useState<"vs-dark" | "vs">("vs-dark");

  useEffect(() => {
    // 초기 테마 설정
    const isDark = document.documentElement.classList.contains("dark");
    setTheme(isDark ? "vs-dark" : "vs");

    // MutationObserver로 dark 클래스 변경 감지
    const observer = new MutationObserver((mutations) => {
      mutations.forEach((mutation) => {
        if (mutation.attributeName === "class") {
          const isDark = document.documentElement.classList.contains("dark");
          setTheme(isDark ? "vs-dark" : "vs");
        }
      });
    });

    observer.observe(document.documentElement, {
      attributes: true,
      attributeFilter: ["class"],
    });

    return () => observer.disconnect();
  }, []);

  // 리뷰 시스템 초기화
  const reviewSystem = useReviewSystem({
    initialReviews,
    reviewMode,
    onReviewsChange,
  });

  // Glyph margin 버튼 관리
  const { hoveredLine, fixedButtonLines } = useGlyphMarginButton({
    editor,
    reviewMode,
    restrictedAreas,
  });

  // 드래그 선택 관리
  const { dragState } = useDragSelection({
    editor,
    hoveredLine,
    fixedButtonLines,
    reviewMode,
    restrictedAreas,
    onDragComplete: reviewSystem.addReview,
  });

  // GlyphMargin 클릭 이벤트 처리
  useGlyphMarginClick({
    editor: reviewEnabled ? editor : null,
    reviews: reviewSystem.reviews,
    addReview: reviewSystem.addReview,
    toggleReviewVisibility: reviewSystem.toggleReviewVisibility,
    setReviews: reviewSystem.setReviews,
  });

  // Decorations 관리 (버튼, 드래그, 리뷰, 하이라이팅)
  useEditorDecorations({
    editor,
    hoveredLine: reviewEnabled ? hoveredLine : null,
    fixedButtonLines: reviewEnabled ? fixedButtonLines : [],
    dragState: reviewEnabled ? dragState : { isDragging: false, startLine: null, endLine: null },
    reviews: reviewEnabled ? reviewSystem.reviews : [],
    // 하이라이팅: showHighlights가 true이고 restrictedAreas가 있을 때 표시
    restrictedAreas: showHighlights && restrictedAreas ? restrictedAreas : [],
    activeHighlightArea,
  });

  // View Zones 관리
  useViewZones({
    editor,
    reviews: reviewEnabled ? reviewSystem.reviews : [],
    activeReviewId: reviewSystem.activeReviewId,
    reviewMode,
    onUpdate: reviewSystem.updateReview,
    onSave: reviewSystem.saveReview,
    onEdit: reviewSystem.editReview,
    onDelete: reviewSystem.deleteReview,
    onCancel: reviewSystem.cancelEdit,
  });

  // 스크롤 관리: 카드 클릭 시 에디터 스크롤
  useEffect(() => {
    if (!editor || scrollToLine === undefined) return;

    // 해당 라인을 화면 중앙에 표시
    editor.revealLineInCenter(scrollToLine);

    // 선택적: 해당 라인에 잠깐 포커스 효과
    editor.setPosition({ lineNumber: scrollToLine, column: 1 });
  }, [editor, scrollToLine]);

  // Monaco Editor 마운트
  const handleEditorDidMount: OnMount = (editorInstance, monaco) => {
    editorRef.current = editorInstance;
    setEditor(editorInstance);

    // ✅ 하이라이팅: useEditorDecorations 훅에서 처리됨
    // - showHighlights가 true이고 restrictedAreas가 있으면 자동 표시
    // - review-intent variant에서 사용 (의도 테스트)

    // TODO: showHints 기능 구현 (서버 데이터 연결 후)
    // if (showHints) {
    //   displayHints(editor, hints);
    // }
  };

  return (
    <div className={cn("code-editor-container h-full w-full", className)}>
      <Editor
        height={height}
        language={language}
        value={code}
        onChange={(value) => {
          if (editable && onCodeChange) {
            onCodeChange(value || "");
          }
        }}
        onMount={handleEditorDidMount}
        theme={theme}
        options={{
          ...DEFAULT_EDITOR_OPTIONS,
          readOnly: !editable,
          glyphMargin: reviewEnabled, // 리뷰 기능 있을 때만 glyph margin 표시
        }}
      />

      {/* CSS for decorations */}
      <style jsx global>{`
        /* Glyph Margin 버튼 */
        .code-editor-hover-button {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="%233b82f6" stroke-width="2"%3E%3Cline x1="12" y1="5" x2="12" y2="19"/%3E%3Cline x1="5" y1="12" x2="19" y2="12"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
          opacity: 0.6;
          transition: opacity 0.2s;
        }

        .code-editor-hover-button:hover {
          opacity: 1;
        }

        .code-editor-fixed-button {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="%23f97316" stroke-width="2"%3E%3Cpath d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-has-review {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="%2310b981" stroke-width="2"%3E%3Cpolyline points="20 6 9 17 4 12"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        /* 단일 리뷰 색깔 동그라미 */
        .code-editor-single-review-dot.review-color-red {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="6" fill="%23ef4444"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-single-review-dot.review-color-orange {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="6" fill="%23f97316"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-single-review-dot.review-color-yellow {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="6" fill="%23eab308"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-single-review-dot.review-color-green {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="6" fill="%2322c55e"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-single-review-dot.review-color-blue {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="6" fill="%233b82f6"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-single-review-dot.review-color-purple {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="6" fill="%23a855f7"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-single-review-dot.review-color-pink {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="6" fill="%23ec4899"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-single-review-dot.review-color-cyan {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="6" fill="%2306b6d4"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        /* 다중 리뷰 숫자 표시 */
        .code-editor-review-count-2 {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="7" fill="%23f97316" stroke="white" stroke-width="1"/%3E%3Ctext x="8" y="11" font-family="monospace" font-size="10" fill="white" text-anchor="middle"%3E2%3C/text%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-review-count-3 {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="7" fill="%23f97316" stroke="white" stroke-width="1"/%3E%3Ctext x="8" y="11" font-family="monospace" font-size="10" fill="white" text-anchor="middle"%3E3%3C/text%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-review-count-4 {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="7" fill="%23f97316" stroke="white" stroke-width="1"/%3E%3Ctext x="8" y="11" font-family="monospace" font-size="10" fill="white" text-anchor="middle"%3E4%3C/text%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        .code-editor-review-count-5,
        .code-editor-review-count-6,
        .code-editor-review-count-7,
        .code-editor-review-count-8,
        .code-editor-review-count-9 {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"%3E%3Ccircle cx="8" cy="8" r="7" fill="%23f97316" stroke="white" stroke-width="1"/%3E%3Ctext x="8" y="11" font-family="monospace" font-size="9" fill="white" text-anchor="middle"%3E5%2B%3C/text%3E%3C/svg%3E')
            center no-repeat;
          cursor: pointer;
        }

        /* 드래그 화살표 */
        .code-editor-drag-arrow-start {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="%233b82f6" stroke-width="2"%3E%3Cpolyline points="7 10 12 15 17 10"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: grabbing;
        }

        .code-editor-drag-arrow-end {
          background: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="%233b82f6" stroke-width="2"%3E%3Cpolyline points="7 10 12 15 17 10"/%3E%3C/svg%3E')
            center no-repeat;
          cursor: grabbing;
        }

        /* 세로 막대 (Line Decoration) */
        .review-line-bar {
          position: relative;
        }

        .review-line-bar.review-color-red::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          width: 3px;
          height: 100%;
          background-color: #ef4444;
        }

        .review-line-bar.review-color-orange::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          width: 3px;
          height: 100%;
          background-color: #f97316;
        }

        .review-line-bar.review-color-yellow::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          width: 3px;
          height: 100%;
          background-color: #eab308;
        }

        .review-line-bar.review-color-green::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          width: 3px;
          height: 100%;
          background-color: #22c55e;
        }

        .review-line-bar.review-color-blue::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          width: 3px;
          height: 100%;
          background-color: #3b82f6;
        }

        .review-line-bar.review-color-purple::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          width: 3px;
          height: 100%;
          background-color: #a855f7;
        }

        .review-line-bar.review-color-pink::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          width: 3px;
          height: 100%;
          background-color: #ec4899;
        }

        .review-line-bar.review-color-cyan::before {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          width: 3px;
          height: 100%;
          background-color: #06b6d4;
        }

        /* 드래그 선택 하이라이팅 */
        .code-editor-drag-selection {
          background-color: rgba(59, 130, 246, 0.2);
        }

        /* 리뷰 작성된 라인 */
        .code-editor-reviewed-line {
          background-color: rgba(250, 204, 21, 0.1);
        }

        /* 제한된 영역 하이라이팅 */
        .code-editor-restricted-area {
          background-color: rgba(249, 115, 22, 0.1);
        }

        /* 활성 리뷰 영역 */
        .code-editor-active-review {
          background-color: rgba(59, 130, 246, 0.15);
        }

        /* 의도테스트 활성 하이라이팅 */
        .code-editor-active-intent-highlight {
          background-color: rgba(59, 130, 246, 0.25);
          border-left: 3px solid rgba(59, 130, 246, 0.6);
        }
      `}</style>
    </div>
  );
}
