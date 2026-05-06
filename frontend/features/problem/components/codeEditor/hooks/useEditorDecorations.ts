/**
 * Editor Decorations 관리 훅
 *
 * - Glyph margin 버튼
 * - 드래그 선택 하이라이팅
 * - 리뷰 영역 표시
 * - 제한 영역 하이라이팅
 */

import { useEffect, useRef } from "react";
import type * as monaco from "monaco-editor";
import { Review, DragState, RestrictedArea } from "../types";
import {
  GLYPH_CLASSES,
  DECORATION_CLASSES,
  ICONS,
  MESSAGES,
  COLOR_TO_CLASS_MAP,
} from "../constants";
import { normalizeLineRange } from "../utils";

interface UseEditorDecorationsProps {
  editor: monaco.editor.IStandaloneCodeEditor | null;
  hoveredLine: number | null;
  fixedButtonLines: number[];
  dragState: DragState;
  reviews: Review[];
  restrictedAreas?: RestrictedArea[];
  activeHighlightArea?: { startLine: number; endLine: number };
}

export function useEditorDecorations({
  editor,
  hoveredLine,
  fixedButtonLines,
  dragState,
  reviews,
  restrictedAreas = [],
  activeHighlightArea,
}: UseEditorDecorationsProps) {
  const decorationsRef = useRef<string[]>([]);

  useEffect(() => {
    if (!editor) return;

    const monacoInstance = (window as any).monaco;
    if (!monacoInstance) return;

    const newDecorations: monaco.editor.IModelDeltaDecoration[] = [];

    // 라인별 리뷰 그룹핑 (시작 라인 기준)
    const reviewsByStartLine = new Map<number, Review[]>();
    reviews.forEach((review) => {
      const lineReviews = reviewsByStartLine.get(review.startLine) || [];
      lineReviews.push(review);
      reviewsByStartLine.set(review.startLine, lineReviews);
    });

    // 1. 호버 버튼 (자유 모드)
    if (hoveredLine) {
      newDecorations.push({
        range: new monacoInstance.Range(hoveredLine, 1, hoveredLine, 1),
        options: {
          glyphMarginClassName: GLYPH_CLASSES.HOVER_BUTTON,
          glyphMarginHoverMessage: { value: MESSAGES.HOVER_MESSAGE },
        },
      });
    }

    // 2. 고정 버튼 (제한 모드)
    fixedButtonLines.forEach((lineNumber) => {
      newDecorations.push({
        range: new monacoInstance.Range(lineNumber, 1, lineNumber, 1),
        options: {
          glyphMarginClassName: GLYPH_CLASSES.FIXED_BUTTON,
          glyphMarginHoverMessage: { value: MESSAGES.RESTRICTED_MESSAGE },
        },
      });
    });

    // 3. 드래그 중 선택 영역 하이라이팅
    if (dragState.isDragging && dragState.startLine && dragState.endLine) {
      const [start, end] = normalizeLineRange(
        dragState.startLine,
        dragState.endLine
      );

      // 3-1. 하이라이팅
      for (let i = start; i <= end; i++) {
        newDecorations.push({
          range: new monacoInstance.Range(i, 1, i, 1),
          options: {
            isWholeLine: true,
            className: DECORATION_CLASSES.DRAG_SELECTION,
          },
        });
      }

      // 3-2. 화살표 표시 (GlyphMargin)
      const isDragDown = dragState.startLine <= dragState.endLine;
      newDecorations.push({
        range: new monacoInstance.Range(start, 1, start, 1),
        options: {
          glyphMarginClassName: 'code-editor-drag-arrow-start',
          glyphMarginHoverMessage: { value: isDragDown ? '드래그 시작 ↓' : '드래그 시작 ↑' },
        },
      });

      // 끝 라인에도 화살표 (단일 라인이 아닐 때만)
      if (start !== end) {
        newDecorations.push({
          range: new monacoInstance.Range(end, 1, end, 1),
          options: {
            glyphMarginClassName: 'code-editor-drag-arrow-end',
            glyphMarginHoverMessage: { value: isDragDown ? '드래그 끝 ↓' : '드래그 끝 ↑' },
          },
        });
      }
    }

    // 4. 저장된 리뷰 표시 (세로 막대 + GlyphMargin 개수 표시)
    reviews.forEach((review) => {
      // 4-1. Line Decoration: 세로 막대 (리뷰 범위 전체)
      const colorClass = COLOR_TO_CLASS_MAP[review.color] || 'review-color-blue';
      for (let i = review.startLine; i <= review.endLine; i++) {
        newDecorations.push({
          range: new monacoInstance.Range(i, 1, i, 1),
          options: {
            linesDecorationsClassName: `review-line-bar ${colorClass}`,
          },
        });
      }
    });

    // 4-2. GlyphMargin: 리뷰 개수 표시 (시작 라인에만)
    reviewsByStartLine.forEach((lineReviews, startLine) => {
      const count = lineReviews.length;

      if (count === 1) {
        // 단일 리뷰: 색깔 동그라미 (우측 패널과 동일)
        const review = lineReviews[0];
        const colorClass = COLOR_TO_CLASS_MAP[review.color] || 'review-color-blue';
        newDecorations.push({
          range: new monacoInstance.Range(startLine, 1, startLine, 1),
          options: {
            glyphMarginClassName: `code-editor-single-review-dot ${colorClass}`,
            glyphMarginHoverMessage: { value: "리뷰 보기 (클릭하여 토글)" },
          },
        });
      } else if (count >= 2) {
        // 다중 리뷰: 숫자 표시 (커스텀 클래스)
        newDecorations.push({
          range: new monacoInstance.Range(startLine, 1, startLine, 1),
          options: {
            glyphMarginClassName: `code-editor-review-count-${count}`,
            glyphMarginHoverMessage: { value: `${count}개의 리뷰 (클릭하여 확인)` },
          },
        });
      }
    });

    // 5. 제한된 영역 하이라이팅 (review-intent 모드)
    // 레거시로 남겨놓음
    restrictedAreas.forEach((area) => {
      for (let i = area.startLine; i <= area.endLine; i++) {
        newDecorations.push({
          range: new monacoInstance.Range(i, 1, i, 1),
          options: {
            isWholeLine: true,
            className: DECORATION_CLASSES.RESTRICTED_AREA,
          },
        });
      }
    });

    // 6. 활성 하이라이팅 (의도테스트 전용)
    // - Question 호버/포커스 시 해당 영역 하이라이팅
    // - activeHighlightArea가 있으면 restrictedAreas보다 우선
    if (activeHighlightArea) {
      for (
        let i = activeHighlightArea.startLine;
        i <= activeHighlightArea.endLine;
        i++
      ) {
        newDecorations.push({
          range: new monacoInstance.Range(i, 1, i, 1),
          options: {
            isWholeLine: true,
            className: DECORATION_CLASSES.ACTIVE_INTENT_HIGHLIGHT,
          },
        });
      }
    }

    // Decorations 업데이트
    decorationsRef.current = editor.deltaDecorations(
      decorationsRef.current,
      newDecorations
    );
  }, [
    editor,
    hoveredLine,
    fixedButtonLines,
    dragState,
    reviews,
    restrictedAreas,
    activeHighlightArea,
  ]);
}
