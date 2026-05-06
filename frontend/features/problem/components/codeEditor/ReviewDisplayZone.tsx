/**
 * 리뷰 표시 Zone
 *
 * 저장된 리뷰를 표시하고 수정/삭제 기능 제공
 */

import React from "react";
import { MessageSquare, Edit, Trash2 } from "lucide-react";
import { Review } from "./types";
import { formatLineRange } from "./utils";
import { cn } from "@/lib/utils";

interface ReviewDisplayZoneProps {
  review: Review;
  onEdit?: (id: string) => void;
  onDelete?: (id: string) => void;
  readOnly?: boolean;
}

export function ReviewDisplayZone({
  review,
  onEdit,
  onDelete,
  readOnly = false,
}: ReviewDisplayZoneProps) {
  const lineRangeText = formatLineRange(review.startLine, review.endLine);

  return (
    <div className="bg-card border border-border rounded-lg mx-4 my-2 p-3 animate-in fade-in slide-in-from-top-2 duration-200">
      {/* 헤더 */}
      <div className="flex items-center justify-between mb-2">
        <div className="flex items-center gap-2 text-sm font-medium text-foreground">
          <MessageSquare className="w-4 h-4 text-primary" />
          <span>리뷰 ({lineRangeText})</span>
        </div>

        {/* 액션 버튼 (readOnly가 아닐 때만 표시) */}
        {!readOnly && (
          <div className="flex items-center gap-1">
            {onEdit && (
              <button
                onClick={() => onEdit(review.id)}
                className={cn(
                  "p-1.5 text-muted-foreground hover:text-primary",
                  "hover:bg-accent rounded transition-colors"
                )}
                title="수정"
              >
                <Edit className="w-3.5 h-3.5" />
              </button>
            )}
            {onDelete && (
              <button
                onClick={() => onDelete(review.id)}
                className={cn(
                  "p-1.5 text-muted-foreground hover:text-destructive",
                  "hover:bg-accent rounded transition-colors"
                )}
                title="삭제"
              >
                <Trash2 className="w-3.5 h-3.5" />
              </button>
            )}
          </div>
        )}
      </div>

      {/* 리뷰 내용 */}
      <div className="text-sm text-foreground whitespace-pre-wrap">
        {review.content}
      </div>
    </div>
  );
}
