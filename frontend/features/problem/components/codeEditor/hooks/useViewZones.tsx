/**
 * View Zones 관리 훅
 *
 * Monaco Editor의 View Zone을 사용하여 라인 사이에 리뷰 UI를 삽입
 */

import { useEffect, useRef } from "react";
import { createRoot, Root } from "react-dom/client";
import type * as monaco from "monaco-editor";
import { Review, ReviewMode } from "../types";
import { ReviewInputZone } from "../ReviewInputZone";
import { ReviewDisplayZone } from "../ReviewDisplayZone";
import { VIEW_ZONE_HEIGHT } from "../constants";

/**
 * 리뷰 내용 기반 동적 높이 계산
 * 줄 수에 따라 높이를 조정
 */
function calculateDynamicHeight(content: string, isActive: boolean): number {
  if (isActive) {
    // 입력 모드: 고정 높이 (textarea, 버튼 등)
    return VIEW_ZONE_HEIGHT.INPUT;
  }

  // 표시 모드: 내용 줄 수 기반 높이 계산
  // ReviewDisplayZone 실제 높이 구성:
  // - margin (my-2): 16px
  // - border: 2px
  // - padding (p-3): 24px
  // - 헤더 (icon + text + mb-2): ~36px
  // - 내용: lineCount * 21px (text-sm, line-height 1.5)
  const lineCount = content.split("\n").length;
  const baseHeight = 78; // margin(16) + border(2) + padding(24) + 헤더(36)
  const lineHeight = 21; // text-sm line-height 1.5 (14px * 1.5)

  return baseHeight + (lineCount * lineHeight);
}

interface UseViewZonesProps {
  editor: monaco.editor.IStandaloneCodeEditor | null;
  reviews: Review[];
  activeReviewId: string | null;
  reviewMode: ReviewMode;
  onUpdate: (id: string, content: string) => void;
  onSave: (id: string) => void;
  onEdit: (id: string) => void;
  onDelete: (id: string) => void;
  onCancel: () => void;
}

export function useViewZones({
  editor,
  reviews,
  activeReviewId,
  reviewMode,
  onUpdate,
  onSave,
  onEdit,
  onDelete,
  onCancel,
}: UseViewZonesProps) {
  const viewZonesRef = useRef<Map<string, string>>(new Map());
  const rootsRef = useRef<Map<string, Root>>(new Map());

  const isReadOnly = reviewMode === "readonly";

  useEffect(() => {
    if (!editor) return;

    editor.changeViewZones((changeAccessor) => {
      // 기존 View Zones 제거
      viewZonesRef.current.forEach((zoneId) => {
        changeAccessor.removeZone(zoneId);
      });

      // 기존 React roots 정리 (비동기로 처리하여 race condition 방지)
      const oldRoots = Array.from(rootsRef.current.values());
      queueMicrotask(() => {
        oldRoots.forEach((root) => {
          root.unmount();
        });
      });

      viewZonesRef.current.clear();
      rootsRef.current.clear();

      // 새로운 View Zones 추가
      // GitLab 스타일: isVisible이 true인 리뷰만 표시
      const visibleReviews = reviews.filter((review) => review.isVisible);

      visibleReviews.forEach((review) => {
        const domNode = document.createElement("div");

        // ✅ ContentWidget 방식 참고: 이벤트 리스너 제거
        // CSS만으로 처리 (createproblem/ComacoEditor 참고)
        domNode.style.zIndex = "1000";

        const root = createRoot(domNode);

        // 현재 활성 리뷰이거나 draft 상태인 경우 입력 UI 표시
        const isActive = review.id === activeReviewId || review.status === "draft";

        if (isActive) {
          // 입력/편집 모드
          root.render(
            <ReviewInputZone
              review={review}
              onUpdate={onUpdate}
              onSave={onSave}
              onCancel={onCancel}
            />
          );
        } else {
          // 표시 모드
          root.render(
            <ReviewDisplayZone
              review={review}
              onEdit={isReadOnly ? undefined : onEdit}
              onDelete={isReadOnly ? undefined : onDelete}
              readOnly={isReadOnly}
            />
          );
        }

        // View Zone 높이 결정 (동적 계산)
        const heightInPx = calculateDynamicHeight(review.content, isActive);

        // View Zone 추가
        const zoneId = changeAccessor.addZone({
          afterLineNumber: review.endLine,
          heightInPx,
          domNode,
        });

        viewZonesRef.current.set(review.id, zoneId);
        rootsRef.current.set(review.id, root);
      });
    });

    // Cleanup - viewZonesRef와 rootsRef는 clear하지 않음!
    // (다음 useEffect에서 이전 ViewZone을 제거하려면 ID가 필요함)
    return () => {
      // 아무것도 하지 않음 - 정리는 다음 useEffect에서 수행
    };
  }, [
    editor,
    reviews,
    activeReviewId,
    reviewMode,
    isReadOnly,
    onUpdate,
    onSave,
    onEdit,
    onDelete,
    onCancel,
  ]);
}
