/**
 * 리뷰 입력 Zone
 *
 * View Zone에 삽입되어 라인 사이에 표시되는 입력 UI
 */

import React, { useState, useEffect, useRef } from "react";
import { MessageSquare, X, Save } from "lucide-react";
import { Review } from "./types";
import { formatLineRange } from "./utils";
import { cn } from "@/lib/utils";

interface ReviewInputZoneProps {
  review: Review;
  onUpdate: (id: string, content: string) => void;
  onSave: (id: string) => void;
  onCancel: () => void;
}

export function ReviewInputZone({
  review,
  onUpdate,
  onSave,
  onCancel,
}: ReviewInputZoneProps) {
  const [content, setContent] = useState(review.content);
  const [prevReviewId, setPrevReviewId] = useState(review.id);
  const textareaRef = useRef<HTMLTextAreaElement>(null);

  // 다른 리뷰로 전환될 때만 content 동기화 (review.id가 바뀔 때)
  // React 19: 렌더링 중 조건부 setState 허용
  if (review.id !== prevReviewId) {
    setContent(review.content);
    setPrevReviewId(review.id);
  }

  // 마운트 시 textarea에 focus
  useEffect(() => {
    if (textareaRef.current) {
      textareaRef.current.focus();
    }
  }, []);

  // textarea blur 방지 (Monaco가 포커스를 뺏어가는 것 방지)
  const handleBlur = () => {
    // 짧은 지연 후 포커스 복원
    setTimeout(() => {
      if (textareaRef.current) {
        const activeElement = document.activeElement;
        // 현재 포커스가 ReviewInputZone 내부가 아니면 복원
        const container = textareaRef.current.closest('div');
        if (container && !container.contains(activeElement)) {
          textareaRef.current.focus();
        }
      }
    }, 10);
  };

  const handleContentChange = (value: string) => {
    // 로컬 state만 업데이트 (저장 버튼 누를 때까지 부모에게 알리지 않음)
    setContent(value);
  };

  const handleSave = () => {
    if (!content.trim()) {
      return;
    }
    // 저장 시에만 부모에게 알림
    onUpdate(review.id, content);
    onSave(review.id);
  };

  const lineRangeText = formatLineRange(review.startLine, review.endLine);

  return (
    <div className="bg-card border border-border rounded-lg shadow-sm mx-4 my-2 p-3 max-w-xl animate-in fade-in slide-in-from-top-2 duration-200">
      {/* 헤더 */}
      <div className="flex items-center justify-between mb-2">
        <div className="flex items-center gap-2 text-sm font-medium text-foreground">
          <MessageSquare className="w-4 h-4" />
          <span>리뷰 작성 ({lineRangeText})</span>
        </div>
        <button
          onClick={onCancel}
          className="text-muted-foreground hover:text-foreground transition-colors"
          title="취소"
        >
          <X className="w-4 h-4" />
        </button>
      </div>

      {/* 입력창 */}
      <textarea
        ref={textareaRef}
        value={content}
        onChange={(e) => handleContentChange(e.target.value)}
        onBlur={handleBlur}
        placeholder="리뷰를 입력하세요..."
        className={cn(
          "w-full px-3 py-2 text-sm bg-muted text-foreground border border-border rounded",
          "focus:outline-none focus:ring-2 focus:ring-ring focus:border-transparent",
          "resize-none placeholder:text-muted-foreground"
        )}
        rows={3}
      />

      {/* 액션 버튼 */}
      <div className="flex items-center justify-end gap-2 mt-2">
        <button
          onClick={onCancel}
          className={cn(
            "px-3 py-1.5 text-sm font-medium text-foreground",
            "border border-border rounded",
            "hover:bg-accent transition-colors"
          )}
        >
          취소
        </button>
        <button
          onClick={handleSave}
          disabled={!content.trim()}
          className={cn(
            "px-3 py-1.5 text-sm font-medium text-primary-foreground",
            "bg-primary rounded",
            "hover:bg-primary/90 transition-colors",
            "disabled:bg-muted disabled:text-muted-foreground disabled:cursor-not-allowed",
            "flex items-center gap-1.5"
          )}
        >
          <Save className="w-3.5 h-3.5" />
          저장
        </button>
      </div>
    </div>
  );
}
