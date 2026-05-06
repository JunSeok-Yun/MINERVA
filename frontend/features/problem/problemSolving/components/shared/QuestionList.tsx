"use client";

import { useMemo, ReactNode } from "react";
import { ScrollArea } from "@/components/ui/scroll-area";
import { QuestionCard } from "./QuestionCard";
import type { IntentQuestion, IntentAnswers } from "../../types/intent";
import type { Review } from "@/features/problem/components/codeEditor";

type QuestionOrReview = IntentQuestion | Review;

// 타입 가드
function isIntentQuestion(q: QuestionOrReview): q is IntentQuestion {
  return "question" in q && "questionNumber" in q;
}

interface QuestionListProps {
  questions: QuestionOrReview[];
  answers: Record<string | number, string>;
  onAnswerChange: (key: string | number, value: string) => void;
  onHighlight: (key: string | number | null) => void;
  onClick?: (key: string | number) => void; // 카드 클릭 핸들러
  title?: string;
  description?: ReactNode; // string → ReactNode
  readonly?: boolean;
  mode?: "review" | "question"; // 명시적 모드 지정
}

/**
 * Question 리스트 컴포넌트
 *
 * 의도테스트와 취약점 테스트에서 공통으로 사용
 * - 질문 목록 표시
 * - questionNumber 순서대로 정렬
 * - 스크롤 가능
 */
export function QuestionList({
  questions,
  answers,
  onAnswerChange,
  onHighlight,
  onClick,
  title,
  description,
  readonly = false,
  mode,
}: QuestionListProps) {
  // 명시적 mode가 있으면 사용, 없으면 타입으로 추론
  const isReviewMode = mode
    ? mode === "review"
    : questions.length > 0 && !isIntentQuestion(questions[0]);

  const defaultTitle = readonly
    ? "제출한 리뷰"
    : isReviewMode
    ? "리뷰 목록"
    : "질문 목록";
  const defaultDescription = readonly
    ? "코드 에디터의 라인 넘버를 클릭하여 리뷰를 시작하세요"
    : isReviewMode
    ? (
        <>
          <span className="font-semibold text-foreground">라인 번호 옆 버튼</span>
          을 클릭하여 리뷰를 작성하세요
        </>
      )
    : "각 질문에 대한 답변을 작성하세요";

  const displayTitle = title ?? defaultTitle;
  const displayDescription = description ?? defaultDescription;
  const sortedQuestions = useMemo(() => {
    return [...questions].sort((a, b) => {
      // IntentQuestion은 questionNumber로 정렬
      if (isIntentQuestion(a) && isIntentQuestion(b)) {
        return a.questionNumber - b.questionNumber;
      }
      // Review는 startLine으로 정렬
      return a.startLine - b.startLine;
    });
  }, [questions]);
  const getQuestionKey = (q: QuestionOrReview): string | number => {
    return isIntentQuestion(q) ? q.questionNumber : (q as Review).id;
  };

  return (
    <div className="h-full flex flex-col overflow-hidden">
      <div className="border-b px-4 py-3 bg-muted/50 shrink-0 min-h-[76px] flex flex-col justify-center">
        <h2 className="text-lg font-semibold leading-tight">{displayTitle}</h2>
        <p className="text-sm text-muted-foreground mt-1 leading-tight">
          {displayDescription}
        </p>
      </div>
      <ScrollArea className="flex-1 min-h-0">
        <div className="py-4 px-4">
          {sortedQuestions.length === 0 ? (
            <div className="text-center text-muted-foreground py-8">
              {/* 변경: 타입별 empty 메시지 */}
              {isReviewMode ? "작성된 리뷰가 없습니다" : "질문이 없습니다"}
            </div>
          ) : (
            sortedQuestions.map((question) => {
              // 추가: 동적 key 생성
              const key = getQuestionKey(question);

              return (
                <QuestionCard
                  key={key}
                  question={question}
                  answer={answers[key] || ""}
                  onAnswerChange={(value) => onAnswerChange(key, value)}
                  onHighlight={(highlight) =>
                    onHighlight(highlight ? key : null)
                  }
                  onClick={onClick ? () => onClick(key) : undefined}
                  readonly={readonly}
                />
              );
            })
          )}
        </div>
      </ScrollArea>
    </div>
  );
}
