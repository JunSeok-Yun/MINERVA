"use client";

import { useState, useMemo, useCallback, useEffect } from "react";
import { Panel, PanelGroup } from "react-resizable-panels";
import {
  ProblemSolvingLayout,
  DynamicTab,
} from "../shared/ProblemSolvingLayout";
import { CustomResizeHandle } from "../shared/CustomResizeHandle";
import { QuestionList } from "../shared/QuestionList";
import { ProblemSolvingDescription } from "../shared/ProblemSolvingDescription";
import { EvaluateResultModal } from "../ui/EvaluateResultModal";
import { useWeaknessDetail } from "../../../problemDetail/hooks/useDetailDescription";
import { useEvaluateWeakness } from "../../hooks/useProblemSolving";
import type { Review } from "@/features/problem/components/codeEditor";
import { WeaknessSubmissions } from "@/features/problem/problemDetail/components/ProblemDetailTabs/Submissions/WeaknessSubmissions";
import { WeaknessSubmissionDetail } from "./WeaknessSubmissionDetail";
import { CodeEditor } from "@/features/problem/components/codeEditor";
import { determineVariant } from "@/features/problem/utils/editorHelpers";
import type { ExamWeaknessDetail } from "@/features/candidate/exam/api/examProblemApiTypes";
import { useIsExamMode, useExamId } from "@/features/candidate/exam/utils/examMode";
import { useExamSubmissionStore } from "@/features/candidate/exam/stores/useExamSubmissionStore";

interface WeaknessSolvingProps {
  problemId: string;
  examData?: ExamWeaknessDetail;  // Exam mode에서 전달받음
}
/**
 * 취약점 파악 테스트 풀이 컴포넌트
 *
 * ## 레이아웃
 * - 왼쪽: 설명(위) + 에디터(아래) 수직 배치
 * - 오른쪽: Review 리스트 (에디터에서 작성한 리뷰 표시)
 *
 * ## 핵심 기능
 * 1. 에디터에서 직접 리뷰 작성 (variant="review-weakness")
 * 2. 작성한 리뷰가 오른쪽 패널에 카드로 자동 표시
 * 3. 카드와 에디터 리뷰는 동일한 상태 공유 (**양방향 동기화**)
 *    - 에디터에서 리뷰 작성 → 카드 생성
 *    - 카드에서 내용 수정 → 에디터 리뷰 업데이트
 *
 * ## 제출 프로세스
 * 1. Review[]를 startLine 순서로 정렬
 * 2. UserComment[] 형식으로 변환 (questionNumber: 1부터 순차 부여)
 * 3. POST /api/v1/evaluations/code-review/{problemId}
 *
 * ## 모드별 동작
 * - Practice mode: useWeaknessDetail로 API 호출
 * - Exam mode: examData prop 사용 (API 호출 안 함)
 */
export function WeaknessSolving({ problemId, examData }: WeaknessSolvingProps) {
  const problemType = "review-weakness";

  // ========================================
  // 시험 모드 감지 및 examId 가져오기
  // ========================================
  const isExamMode = useIsExamMode();
  const examId = useExamId();
  const addSubmission = useExamSubmissionStore((state) => state.addSubmission);

  // ========================================
  // 조건부 API 호출: examData 없을 때만
  // ========================================
  const { data: practiceProblemData, isPending: practiceIsPending } = useWeaknessDetail(problemId, {
    enabled: !examData,  // examData 있으면 API 호출 안 함
  });

  // ========================================
  // 최종 데이터: Exam 우선, 없으면 Practice
  // ========================================
  const problemData = examData ?? practiceProblemData;
  const problemIsPending = examData ? false : practiceIsPending;

  const { submit, data: evaluateData, isPending: evaluateIsPending, isSuccess: evaluateIsSuccess, reset } = useEvaluateWeakness(
    problemId
  );

  // =============================================
  // 핵심 상태: 에디터에서 작성한 리뷰 목록
  // =============================================
  const [reviews, setReviews] = useState<Review[]>([]);

  // =============================================
  // 우측 패널 연동: 카드 호버 시 에디터 하이라이팅
  // =============================================
  const [highlightedReviewId, setHighlightedReviewId] = useState<string | null>(null);

  // =============================================
  // 우측 패널 연동: 카드 클릭 시 에디터 스크롤
  // =============================================
  const [scrollToLine, setScrollToLine] = useState<number | undefined>(undefined);

  // =============================================
  // 결과 모달: 힌트 보기 상태
  // =============================================
  const [isHintVisible, setIsHintVisible] = useState<boolean>(false);

  // 탭 상태 관리
  const [activeTab, setActiveTab] = useState<string>("solve");
  const [dynamicTabs, setDynamicTabs] = useState<DynamicTab[]>([]);

  // =============================================
  // 핵심 핸들러 1: 에디터 → 카드 동기화
  // =============================================
  /**
   * 에디터에서 리뷰를 추가/삭제/수정하면 이 함수가 호출됨
   * - 에디터 내부 상태가 변경되면 부모 컴포넌트도 업데이트
   * - 오른쪽 QuestionList가 자동으로 re-render
   */
  const handleReviewsChange = useCallback((newReviews: Review[]) => {
    setReviews(newReviews);
  }, []);

  // =============================================
  // 핵심 핸들러 2: 카드 → 에디터 동기화
  // =============================================
  /**
   * 사용자가 오른쪽 패널의 카드에서 텍스트를 수정하면 호출됨
   * - reviews 상태를 업데이트
   * - 에디터의 initialReviews prop이 변경됨
   * - 에디터가 re-render되어 새로운 내용 반영
   */
  const handleReviewContentChange = useCallback(
    (reviewId: string | number, newContent: string) => {
      setReviews((prev) =>
        prev.map((review) =>
          review.id === reviewId ? { ...review, content: newContent } : review
        )
      );
    },
    []
  );

  // =============================================
  // 핵심 데이터 변환: Review[] → answers
  // =============================================
  /**
   * QuestionList가 기대하는 { [key]: content } 형식으로 변환
   */
  const reviewAnswers = useMemo(() => {
    return reviews.reduce((acc, review) => {
      acc[review.id] = review.content;
      return acc;
    }, {} as Record<string, string>);
  }, [reviews]);

  // =============================================
  // 우측 패널 연동: 카드 호버 → 에디터 하이라이팅
  // =============================================
  /**
   * 카드에 마우스를 올리면 에디터에서 해당 영역 하이라이팅
   */
  const handleHighlight = useCallback((reviewId: string | number | null) => {
    setHighlightedReviewId(reviewId as string | null);
  }, []);

  /**
   * 하이라이팅할 영역 계산
   */
  const activeHighlightArea = useMemo(() => {
    if (!highlightedReviewId) return undefined;
    const review = reviews.find((r) => r.id === highlightedReviewId);
    return review
      ? { startLine: review.startLine, endLine: review.endLine }
      : undefined;
  }, [highlightedReviewId, reviews]);

  /**
   * 카드 클릭 시: 리뷰 ViewZone 토글 + 에디터 스크롤
   */
  const handleCardClick = useCallback(
    (reviewId: string | number) => {
      const review = reviews.find((r) => r.id === reviewId);
      if (!review) return;

      const willBeVisible = !review.isVisible;

      // 1. ViewZone 토글 (가시성 전환)
      setReviews((prev) =>
        prev.map((r) =>
          r.id === reviewId ? { ...r, isVisible: !r.isVisible } : r
        )
      );

      // 2. 에디터 스크롤 (보이지 않는 리뷰를 열 때만)
      if (willBeVisible) {
        // ViewZone이 DOM에 추가될 때까지 대기
        // requestAnimationFrame 2번으로 충분한 대기 시간 확보
        requestAnimationFrame(() => {
          requestAnimationFrame(() => {
            setScrollToLine(review.startLine);
            // 스크롤 후 상태 초기화 (다음 클릭을 위해)
            setTimeout(() => setScrollToLine(undefined), 100);
          });
        });
      }
    },
    [reviews, setReviews]
  );

  // =============================================
  // 제출 기록 탭 관리
  // =============================================
  const handleExpandToTab = useCallback(
    (submissionId: number | string, submissionNo: number) => {
      const tabId = `submission-${submissionId}`;

      // 이미 열린 탭이면 해당 탭으로 전환만
      if (dynamicTabs.some((tab) => tab.id === tabId)) {
        setActiveTab(tabId);
        return;
      }

      // 새로운 탭 생성
      const newTab: DynamicTab = {
        id: tabId,
        label: `제출 #${submissionNo}`,
        content: (
          <div className="h-full overflow-auto p-4">
            <WeaknessSubmissionDetail submissionId={submissionId} />
          </div>
        ),
      };

      setDynamicTabs((prev) => [...prev, newTab]);
      setActiveTab(tabId);
    },
    [dynamicTabs]
  );

  const handleCloseTab = useCallback(
    (tabId: string) => {
      setDynamicTabs((prev) => prev.filter((tab) => tab.id !== tabId));

      // 닫는 탭이 현재 활성 탭이면 solve 탭으로 전환
      if (activeTab === tabId) {
        setActiveTab("solve");
      }
    },
    [activeTab]
  );

  // ========================================
  // 시험 모드: 제출 완료 시 스토어 업데이트
  // ========================================
  useEffect(() => {
    if (isExamMode && examId && evaluateIsSuccess && evaluateData) {
      addSubmission(examId, problemId);
    }
  }, [isExamMode, examId, problemId, evaluateIsSuccess, evaluateData, addSubmission]);

  // =============================================
  // 제출 핸들러: Review[] → UserComment[]
  // =============================================
  /**
   * 제출 프로세스:
   * 1. 빈 리뷰 제외 (content.trim() === "")
   * 2. startLine 순서대로 정렬
   * 3. questionNumber를 1부터 순차 부여
   * 4. API 호출
   */
  const handleSubmit = () => {
    const sortedReviews = [...reviews]
      .filter((review) => review.content.trim() !== "")
      .sort((a, b) => a.startLine - b.startLine);

    const userComments = sortedReviews.map((review, index) => ({
      questionNumber: index + 1,
      comment: review.content,
    }));

    submit({ problemId, userComments });
  };

  // =============================================
  // saved 리뷰 계산 (Hook이므로 early return 전에 위치)
  // =============================================
  const savedReviews = reviews.filter((r) => r.status === "saved");
  const savedReviewAnswers = useMemo(() => {
    return savedReviews.reduce((acc, review) => {
      acc[review.id] = review.content;
      return acc;
    }, {} as Record<string, string>);
  }, [savedReviews]);

  // =============================================
  // 상세 정보 로딩/에러 처리
  // =============================================
  if (problemIsPending) return <div>로딩중</div>;
  if (!problemData) return <div>데이터가 존재하지 않습니다.</div>;

  // =============================================
  // 왼쪽 패널: 설명 + 에디터 (수직 분할)
  // =============================================
  const leftPanel = (
    <div className="h-full w-full">
      <PanelGroup direction="vertical">
        {/* 문제 설명 */}
        <Panel
          defaultSize={12}
          minSize={12}
          maxSize={30}
          className="overflow-y-auto p-4"
        >
          <ProblemSolvingDescription description={problemData.description} />
        </Panel>

        {/* 세로 리사이즈 핸들 */}
        <CustomResizeHandle direction="vertical" />

        {/* 코드 에디터: variant="review-weakness" */}
        <Panel defaultSize={88} minSize={70}>
          <div data-tour="code-editor" className="relative h-full">
            <CodeEditor
              variant={determineVariant(problemType)}
              code={problemData.content}
              language={problemData.language}
              initialReviews={reviews} // 양방향 동기화
              onReviewsChange={handleReviewsChange}
              activeHighlightArea={activeHighlightArea} // 카드 호버 시 하이라이팅
              scrollToLine={scrollToLine} // 카드 클릭 시 스크롤
            />

            {/* Glyph Margin 가이드 오버레이 (투어용) */}
            <div
              data-tour="review-button"
              className="absolute left-0 top-1/2 -translate-y-1/2 w-16 h-32 pointer-events-none opacity-0"
              aria-hidden="true"
            />

            {/* Review Input 가이드 오버레이 (투어용) */}
            <div
              data-tour="review-input"
              className="absolute left-20 top-1/2 -translate-y-1/2 w-96 h-24 pointer-events-none opacity-0"
              aria-hidden="true"
            />
          </div>
        </Panel>
      </PanelGroup>
    </div>
  );

  // =============================================
  // 오른쪽 패널: Review 리스트 (카드 형태)
  // =============================================

  const rightPanel = (
    <div className="h-full overflow-auto p-4" data-tour="review-list">
      <QuestionList
        mode="review"
        questions={savedReviews}
        answers={savedReviewAnswers}
        onAnswerChange={handleReviewContentChange}
        onHighlight={handleHighlight} // 카드 호버 시 에디터 하이라이팅
        onClick={handleCardClick} // 카드 클릭 시 리뷰 토글 + 스크롤
        readonly={true} // 저장된 리뷰는 ViewZone에서 수정
      />
    </div>
  );

  // =============================================
  // 제출 기록 패널
  // =============================================
  const submissionsPanel = (
    <div className="h-full overflow-auto p-4">
      <h2 className="text-xl font-bold mb-4">제출 기록</h2>
      <WeaknessSubmissions
        submissionType="mine"
        problemType="review-weakness"
        problemId={problemData.problemId}
        onExpandToTab={handleExpandToTab}
      />
    </div>
  );

  return (
    <>
      <ProblemSolvingLayout
        title={problemData.title || `문제 ${problemId}`}
        problemType={problemType}
        leftPanel={leftPanel}
        rightPanel={rightPanel}
        submissionsPanel={submissionsPanel}
        onSubmit={handleSubmit}
        activeTab={activeTab}
        onTabChange={setActiveTab}
        dynamicTabs={dynamicTabs}
        onCloseTab={handleCloseTab}
      />

      {/* 제출 결과 모달 */}
      <EvaluateResultModal
        isOpen={evaluateIsPending || evaluateIsSuccess}
        onClose={reset}
        result={evaluateData as any}
        problemType={problemType}
        isPending={evaluateIsPending}
        // 시험 모드가 아닐 때만 힌트 보기 제공
        {...(!examData && {
          isHintVisible: isHintVisible,
          onHintVisibleChange: setIsHintVisible,
        })}
      />
    </>
  );
}
