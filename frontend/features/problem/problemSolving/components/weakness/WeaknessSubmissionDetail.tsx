"use client";

import { useMemo } from "react";
import { QuestionList } from "../shared/QuestionList";
import { useWeaknessSubmissionsDetail } from "../../../problemDetail/hooks/useSubmissions";
import type { Review } from "@/features/problem/components/codeEditor";
import { REVIEW_COLOR_PALETTE } from "@/features/problem/components/codeEditor/constants";
import { formatDateTime } from "@/lib/utils";

interface WeaknessSubmissionDetailProps {
  submissionId: number | string;
}

export function WeaknessSubmissionDetail({
  submissionId,
}: WeaknessSubmissionDetailProps) {
  const { data, isPending, error } = useWeaknessSubmissionsDetail({
    submissionId,
  });

  // 수정: codeReviewComments로 변경
  const reviews = useMemo<Review[]>(() => {
    if (!data) return [];

    // 시험 모드: comments 필드 사용
    // 연습 모드: codeReviewComments 필드 사용
    const comments = "comments" in data ? data.comments : "codeReviewComments" in data ? data.codeReviewComments : [];
    if (!comments) return [];

    return comments.map((item, index) => ({
      id: `review-${item.questionNumber}`,
      startLine: item.startLine, //  서버가 제공
      endLine: item.endLine, // 서버가 제공
      content: item.comment,
      status: "saved" as const,
      color: REVIEW_COLOR_PALETTE[index % REVIEW_COLOR_PALETTE.length],
      isVisible: true,
    }));
  }, [data]);

  const answers = useMemo(() => {
    return reviews.reduce((acc, review) => {
      acc[review.id] = review.content;
      return acc;
    }, {} as Record<string, string>);
  }, [reviews]);

  if (isPending) {
    return (
      <div className="h-full flex items-center justify-center">
        <div className="text-muted-foreground">로딩중...</div>
      </div>
    );
  }

  if (error || !data) {
    return (
      <div className="h-full flex items-center justify-center">
        <div className="text-muted-foreground">
          제출 상세 정보를 불러올 수 없습니다.
        </div>
      </div>
    );
  }

  return (
    <QuestionList
      questions={reviews}
      answers={answers}
      onAnswerChange={() => {}}
      onHighlight={() => {}}
      readonly={true}
    />
  );
}
