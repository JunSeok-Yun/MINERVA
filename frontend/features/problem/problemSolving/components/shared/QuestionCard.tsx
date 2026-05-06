"use client";

import { useRef } from "react";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Textarea } from "@/components/ui/textarea";
import type { IntentQuestion } from "../../types/intent";
import type { Review } from "@/features/problem/components/codeEditor";

// IntentQuestion 또는 Review를 받을 수 있음
type CardQuestion = IntentQuestion | Review;

// 타입 가드: IntentQuestion인지 확인
function isIntentQuestion(q: CardQuestion): q is IntentQuestion {
  return "question" in q && "questionNumber" in q;
}

interface QuestionCardProps {
  question: CardQuestion; // IntentQuestion | Review
  answer: string;
  onAnswerChange: (value: string) => void;
  onHighlight: (highlight: boolean) => void;
  onClick?: () => void; // 카드 클릭 시 호출
  readonly?: boolean;
}

/**
 * Question 카드 컴포넌트
 *
 * 의도테스트와 취약점 테스트에서 공통으로 사용
 * - 질문 표시
 * - 답변 입력 (textarea)
 * - 호버/포커스 시 하이라이팅 트리거
 */
export function QuestionCard({
  question,
  answer,
  onAnswerChange,
  onHighlight,
  onClick,
  readonly = false,
}: QuestionCardProps) {
  const hoverTimerRef = useRef<NodeJS.Timeout | null>(null);

  const handleMouseEnter = () => {
    if (readonly) return;
    hoverTimerRef.current = setTimeout(() => {
      onHighlight(true);
    }, 150);
  };

  const handleMouseLeave = () => {
    if (readonly) return;
    if (hoverTimerRef.current) {
      clearTimeout(hoverTimerRef.current);
      hoverTimerRef.current = null;
    }
    onHighlight(false);
  };

  const handleFocus = () => {
    if (readonly) return;
    if (hoverTimerRef.current) {
      clearTimeout(hoverTimerRef.current);
      hoverTimerRef.current = null;
    }
    onHighlight(true);
  };

  const handleBlur = () => {
    if (readonly) return;
    onHighlight(false);
  };

  const isIntent = isIntentQuestion(question);

  // 뱃지 텍스트: Intent는 "Q1", Review는 "리뷰 L5-7"
  const badgeText = isIntent
    ? `Q${question.questionNumber + 1}`
    : `리뷰 L${question.startLine}${
        question.startLine !== question.endLine
          ? `-${question.endLine}`
          : ""
      }`;

  // Review의 색깔 (Review 타입인 경우에만)
  const reviewColor = !isIntent ? (question as Review).color : undefined;

  return (
    <Card
      className="mb-4 transition-shadow hover:shadow-md cursor-pointer"
      onMouseEnter={handleMouseEnter}
      onMouseLeave={handleMouseLeave}
      onClick={onClick}
    >
      <CardHeader className="">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            {/* 색깔 인디케이터 (Review만) */}
            {reviewColor && (
              <div
                className="w-3 h-3 rounded-full flex-shrink-0"
                style={{ backgroundColor: reviewColor }}
              />
            )}
            <Badge variant="outline" className="text-sm">
              {badgeText}
            </Badge>
          </div>
          <span className="text-sm text-muted-foreground">
            라인 {question.startLine}-{question.endLine}
          </span>
        </div>
      </CardHeader>
      <CardContent className="space-y-3">
        {/* IntentQuestion일 때만 질문 표시 */}
        {isIntent && (
          <p className="text-md leading-relaxed">{question.question}</p>
        )}

        {readonly ? (
          <div className="flex min-h-[100px] w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background">
            <div className="w-full whitespace-pre-wrap">
              {answer || (
                <span className="text-muted-foreground">
                  {isIntent ? "답변이 없습니다." : "내용이 없습니다."}
                </span>
              )}
            </div>
          </div>
        ) : (
          <Textarea
            value={answer}
            onChange={(e) => onAnswerChange(e.target.value)}
            onFocus={handleFocus}
            onBlur={handleBlur}
            placeholder={
              isIntent
                ? "답변을 입력하세요..."
                : "취약점에 대한 설명을 입력하세요..."
            }
            className="min-h-[100px] resize-y"
          />
        )}
      </CardContent>
    </Card>
  );
}
