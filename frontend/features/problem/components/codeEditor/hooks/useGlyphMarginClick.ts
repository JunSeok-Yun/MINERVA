/**
 * GlyphMargin 클릭 이벤트 핸들러
 *
 * 리뷰 개수에 따라 다른 동작 수행:
 * - 0개: 새 리뷰 생성
 * - 1개: 가시성 토글
 * - 2개+: 모든 리뷰 토글 (표시/숨김)
 */

import { useEffect, useRef } from "react";
import type * as Monaco from "monaco-editor";
import { Review } from "../types";

interface UseGlyphMarginClickProps {
  editor: Monaco.editor.IStandaloneCodeEditor | null;
  reviews: Review[];
  addReview: (startLine: number, endLine: number) => string;
  toggleReviewVisibility: (id: string) => void;
  setReviews: React.Dispatch<React.SetStateAction<Review[]>>;
}

export function useGlyphMarginClick({
  editor,
  reviews,
  addReview,
  toggleReviewVisibility,
  setReviews,
}: UseGlyphMarginClickProps) {
  // 클릭 시작 라인 저장 (드래그와 구분하기 위함)
  const clickStartLineRef = useRef<number | null>(null);

  useEffect(() => {
    if (!editor) return;

    const monacoInstance = (window as Window & typeof globalThis & { monaco: typeof Monaco }).monaco;
    if (!monacoInstance) return;

    /**
     * GlyphMargin 클릭 핸들러
     */
    const handleGlyphMarginClick = (lineNumber: number) => {
      // 해당 라인의 모든 리뷰 찾기 (startLine 기준)
      const reviewsAtLine = reviews.filter((r) => r.startLine === lineNumber);

      if (reviewsAtLine.length === 0) {
        // Case 1: 리뷰 없음 → 새 리뷰 생성
        addReview(lineNumber, lineNumber);
      } else if (reviewsAtLine.length === 1) {
        // Case 2: 리뷰 1개 → 가시성 토글
        toggleReviewVisibility(reviewsAtLine[0].id);
      } else {
        // Case 3: 리뷰 2개 이상 → 전체 토글 (표시만, 편집 모드 아님)
        // 모두 보이면 모두 숨김, 하나라도 숨겨져 있으면 모두 표시
        const reviewIds = reviewsAtLine.map((r) => r.id);
        const allVisible = reviewsAtLine.every((r) => r.isVisible);

        setReviews((prev) =>
          prev.map((review) => {
            if (reviewIds.includes(review.id)) {
              // 모두 보이면 숨김, 아니면 표시
              return { ...review, isVisible: !allVisible };
            }
            return review;
          })
        );

        // 편집 모드로 전환하지 않음 - 저장된 리뷰 상태로만 표시
      }
    };

    /**
     * MouseDown 이벤트: 클릭 시작 위치 기록
     */
    const downDisposable = editor.onMouseDown((e) => {
      if (e.target.type === monacoInstance.editor.MouseTargetType.GUTTER_GLYPH_MARGIN) {
        const lineNumber = e.target.position?.lineNumber;
        if (lineNumber) {
          clickStartLineRef.current = lineNumber;
        }
      }
    });

    /**
     * MouseUp 이벤트: 클릭 감지 및 핸들러 호출
     */
    const upDisposable = editor.onMouseUp((e) => {
      if (e.target.type === monacoInstance.editor.MouseTargetType.GUTTER_GLYPH_MARGIN) {
        const upLine = e.target.position?.lineNumber;

        // 클릭 감지: mouseDown과 mouseUp이 같은 라인에서 발생
        if (
          clickStartLineRef.current !== null &&
          upLine === clickStartLineRef.current
        ) {
          handleGlyphMarginClick(upLine);
        }

        // 클릭 상태 초기화
        clickStartLineRef.current = null;
      } else {
        // GlyphMargin 외부 클릭 시 초기화
        clickStartLineRef.current = null;
      }
    });

    // Cleanup
    return () => {
      downDisposable.dispose();
      upDisposable.dispose();
    };
  }, [editor, reviews, addReview, toggleReviewVisibility, setReviews]);
}
