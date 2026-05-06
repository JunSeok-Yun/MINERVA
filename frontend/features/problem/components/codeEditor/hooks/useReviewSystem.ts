/**
 * 리뷰 시스템 상태 관리 훅
 *
 * 리뷰 CRUD 및 활성 리뷰 관리
 */

import { useState, useCallback, useEffect, useRef } from "react";
import { Review, ReviewMode } from "../types";
import { generateId, sortReviewsByLine } from "../utils";
import { REVIEW_COLOR_PALETTE } from "../constants";

interface UseReviewSystemProps {
  initialReviews?: Review[];
  reviewMode: ReviewMode;
  onReviewsChange?: (reviews: Review[]) => void;
}

interface UseReviewSystemReturn {
  reviews: Review[];
  activeReviewId: string | null;
  addReview: (startLine: number, endLine: number) => string;
  updateReview: (id: string, content: string) => void;
  saveReview: (id: string) => void;
  deleteReview: (id: string) => void;
  editReview: (id: string) => void;
  cancelEdit: () => void;
  toggleReviewVisibility: (id: string) => void;
  setReviews: React.Dispatch<React.SetStateAction<Review[]>>;
}

export function useReviewSystem({
  initialReviews = [],
  reviewMode,
  onReviewsChange,
}: UseReviewSystemProps): UseReviewSystemReturn {
  const [reviews, setReviews] = useState<Review[]>(
    sortReviewsByLine(initialReviews)
  );
  const [activeReviewId, setActiveReviewId] = useState<string | null>(null);

  // 중복 호출 방지용 (디바운싱)
  const lastAddRef = useRef<{ startLine: number; endLine: number; timestamp: number } | null>(null);

  // 무한 루프 방지: onReviewsChange로 인한 업데이트인지 확인
  const isInternalUpdateRef = useRef(false);

  const isReadOnly = reviewMode === "readonly";

  // initialReviews 변경 감지: 외부에서 reviews를 업데이트할 때 동기화
  // (단, onReviewsChange로 인한 업데이트는 무시)
  useEffect(() => {
    if (isInternalUpdateRef.current) {
      isInternalUpdateRef.current = false;
      return;
    }
    setReviews(sortReviewsByLine(initialReviews));
  }, [initialReviews]);

  // 리뷰 변경 시 부모 컴포넌트에 알림
  useEffect(() => {
    if (!onReviewsChange) return;
    isInternalUpdateRef.current = true;
    onReviewsChange(reviews);
  }, [reviews, onReviewsChange]);

  /**
   * 새 리뷰 추가
   */
  const addReview = useCallback(
    (startLine: number, endLine: number): string => {
      if (isReadOnly) {
        console.warn("Cannot add review in readonly mode");
        return "";
      }

      // 중복 호출 방지 (50ms 이내 같은 위치 클릭 무시)
      const now = Date.now();
      const last = lastAddRef.current;
      if (last && last.startLine === startLine && last.endLine === endLine && now - last.timestamp < 50) {
        return "";
      }
      lastAddRef.current = { startLine, endLine, timestamp: now };

      let resultId = "";

      // 모든 로직을 하나의 setReviews 함수형 업데이트 안에서 처리
      // (setState는 비동기이므로 분리하면 이전 값을 읽게 됨)
      setReviews((currentReviews) => {
        // 1. 기존 draft 제거 (입력창은 한 번에 하나만)
        const withoutDraft = currentReviews.filter((r) => r.status !== "draft");

        // 2. 해당 라인에 saved 리뷰가 있는지 확인 (최신 상태에서)
        const existingReview = withoutDraft.find(
          (r) => r.startLine === startLine && r.endLine === endLine
        );

        if (existingReview) {
          // 기존 리뷰 편집 모드로 전환
          resultId = existingReview.id;
          setActiveReviewId(existingReview.id);
          return withoutDraft; // 배열 변경 없음 (draft만 제거된 상태)
        }

        // 3. 새 draft 리뷰 추가
        // 색상 할당: 현재 리뷰 개수를 기반으로 팔레트에서 순환 선택
        const colorIndex = withoutDraft.length % REVIEW_COLOR_PALETTE.length;
        const newReview: Review = {
          id: generateId(),
          startLine,
          endLine,
          content: "",
          status: "draft",
          color: REVIEW_COLOR_PALETTE[colorIndex],
          isVisible: true, // draft 리뷰는 항상 표시
        };

        resultId = newReview.id;
        setActiveReviewId(newReview.id);
        const result = sortReviewsByLine([...withoutDraft, newReview]);
        return result;
      });

      return resultId;
    },
    [isReadOnly]
  );

  /**
   * 리뷰 내용 업데이트
   */
  const updateReview = useCallback(
    (id: string, content: string) => {
      if (isReadOnly) return;

      setReviews((prev) =>
        prev.map((review) =>
          review.id === id ? { ...review, content } : review
        )
      );
    },
    [isReadOnly]
  );

  /**
   * 리뷰 저장 (draft → saved)
   * GitLab 스타일: 저장 후 ViewZone 숨김
   */
  const saveReview = useCallback(
    (id: string) => {
      if (isReadOnly) return;

      setReviews((prev) =>
        prev.map((review) =>
          review.id === id
            ? { ...review, status: "saved" as const, isVisible: false }
            : review
        )
      );
      setActiveReviewId(null);
    },
    [isReadOnly]
  );

  /**
   * 리뷰 삭제
   */
  const deleteReview = useCallback(
    (id: string) => {
      if (isReadOnly) return;

      setReviews((prev) => prev.filter((review) => review.id !== id));

      // 삭제하려는 리뷰가 현재 활성 리뷰라면 활성 상태 해제
      if (activeReviewId === id) {
        setActiveReviewId(null);
      }
    },
    [isReadOnly, activeReviewId]
  );

  /**
   * 리뷰 편집 모드 진입
   */
  const editReview = useCallback(
    (id: string) => {
      if (isReadOnly) return;

      setActiveReviewId(id);
    },
    [isReadOnly]
  );

  /**
   * 편집 취소
   */
  const cancelEdit = useCallback(() => {
    if (isReadOnly) return;

    // draft 상태인 리뷰가 있으면 삭제 (저장되지 않은 새 리뷰)
    setReviews((prev) => prev.filter((review) => review.status !== "draft"));
    setActiveReviewId(null);
  }, [isReadOnly]);

  /**
   * 리뷰 ViewZone 토글 (GitLab 스타일)
   * GlyphMargin 버튼 클릭 시 호출
   */
  const toggleReviewVisibility = useCallback((id: string) => {
    setReviews((prev) =>
      prev.map((review) =>
        review.id === id
          ? { ...review, isVisible: !review.isVisible }
          : review
      )
    );
  }, []);

  return {
    reviews,
    activeReviewId,
    addReview,
    updateReview,
    saveReview,
    deleteReview,
    editReview,
    cancelEdit,
    toggleReviewVisibility,
    setReviews,
  };
}
