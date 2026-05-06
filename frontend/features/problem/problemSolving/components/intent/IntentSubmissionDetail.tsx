"use client";

import { useMemo } from "react";
import { QuestionList } from "../shared/QuestionList";
import { useIntentSubmissionsDetail } from "../../../problemDetail/hooks/useSubmissions";
import { useProblemDetail } from "@/features/problem/problemDetail/hooks/useDetailDescription";
import { useParams, usePathname } from "next/navigation";
import { useIntentDetail } from "@/features/problem/problemDetail/hooks/useDetailDescription";
import type { IntentQuestion } from "../../types/intent";
import { formatDateTime } from "@/lib/utils";
import { useExamId } from "@/features/candidate/exam/utils/examMode";
import { useExam } from "@/features/candidate/exam/hooks/useExam";
import type { ExamIntentDetail } from "@/features/candidate/exam/api/examProblemApiTypes";

interface IntentSubmissionDetailProps {
  submissionId: number | string;
  problemId?: string;  // Optional: 전달되지 않으면 useParams()로 fallback
}

/**
 * 의도테스트 제출 상세 컴포넌트
 *
 * 제출된 답변을 readonly 모드로 표시:
 * - highlights로부터 질문 정보 가져오기
 * - useIntentSubmissionsDetail로부터 제출된 답변 가져오기
 * - QuestionList를 readonly 모드로 렌더링
 *
 * 모드별 동작:
 * - Practice mode: useProblemDetail로 highlights 조회
 * - Exam mode: useExam으로 examData에서 highlights 가져오기
 */
export function IntentSubmissionDetail({
  submissionId,
  problemId: problemIdProp,
}: IntentSubmissionDetailProps) {
  const { data, isPending, error } = useIntentSubmissionsDetail({
    submissionId,
  });

  // 시험 모드 감지
  const pathname = usePathname();
  const isExam = pathname.includes("/exam");
  const examId = useExamId();

  // problemId: props로 받거나 URL params에서 가져오기
  const params = useParams();
  const problemId = problemIdProp || (params.problemId as string);

  // 시험 모드: examData에서 highlights 가져오기
  const { data: examData } = useExam(examId || "", {
    enabled: isExam && !!examId,
  });

  // 연습 모드: useIntentDetail로 highlights 가져오기
  const {
    data: detailData,
    isPending: isDetailLoading,
    error: isDetailError,
  } = useIntentDetail(problemId, {
    enabled: !isExam && !!problemId,  // 시험 모드면 비활성화
  });

  // highlights 가져오기: 모드에 따라 다른 소스 사용
  const questions = useMemo<IntentQuestion[]>(() => {
    if (isExam && examData) {
      // 시험 모드: examData에서 현재 문제 찾기
      const currentProblem = examData.problems.find(
        (p) => p.problemId === problemId
      ) as ExamIntentDetail | undefined;

      return currentProblem?.highlights || [];
    }

    // 연습 모드: detailData에서 가져오기
    if (!detailData || !("highlights" in detailData)) return [];
    return detailData.highlights;
  }, [isExam, examData, detailData, problemId]);

  // answers를 Record<string | number, string>으로 변환
  const answers = useMemo<Record<string | number, string>>(() => {
    if (!data) return {};

    // 시험 모드: comments 필드 사용
    // 연습 모드: intentComments 필드 사용
    const comments = "comments" in data ? data.comments : "intentComments" in data ? data.intentComments : [];
    if (!comments) return {};

    return comments.reduce((acc, item) => {
      acc[item.questionNumber] = item.comment;
      return acc;
    }, {} as Record<string | number, string>);
  }, [data]);

  // 로딩, 에러 처리
  const isLoading = isPending || (!isExam && isDetailLoading);
  if (isLoading) {
    return (
      <div className="h-full flex items-center justify-center">
        <div className="text-muted-foreground">로딩중...</div>
      </div>
    );
  }

  // 에러 처리: 제출 데이터 에러 또는 연습 모드에서 문제 상세 에러
  const hasError = error || (!isExam && (isDetailError || !detailData));
  if (hasError || !data) {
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
      questions={questions}
      answers={answers}
      onAnswerChange={() => {}}
      onHighlight={() => {}}
      readonly={true}
    />
  );
}
