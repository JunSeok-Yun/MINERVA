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
import { useIntentDetail } from "../../../problemDetail/hooks/useDetailDescription";
import { useEvaluateIntent } from "../../hooks/useProblemSolving";
import type { IntentAnswers } from "../../types/intent";
import { IntentSubmissions } from "@/features/problem/problemDetail/components/ProblemDetailTabs/Submissions/IntentSubmissions";
import { IntentSubmissionDetail } from "./IntentSubmissionDetail";
import { CodeEditor } from "@/features/problem/components/codeEditor";
import { determineVariant } from "@/features/problem/utils/editorHelpers";
import type { ExamIntentDetail } from "@/features/candidate/exam/api/examProblemApiTypes";
import { useIsExamMode, useExamId } from "@/features/candidate/exam/utils/examMode";
import { useExamSubmissionStore } from "@/features/candidate/exam/stores/useExamSubmissionStore";

interface IntentSolvingProps {
  problemId: string;
  examData?: ExamIntentDetail;  // Exam mode에서 전달받음
}

/**
 * 의도테스트 풀이 컴포넌트
 *
 * 레이아웃:
 * - 왼쪽: 설명(위) + 에디터(아래) 수직 배치
 * - 오른쪽: Question 리스트
 *
 * 기능:
 * - Question 호버/포커스 시 에디터 하이라이팅
 * - 답변 입력 및 제출
 *
 * 모드별 동작:
 * - Practice mode: useIntentDetail로 API 호출
 * - Exam mode: examData prop 사용 (API 호출 안 함)
 */
export function IntentSolving({ problemId, examData }: IntentSolvingProps) {
  const problemType = "review-intent";

  // ========================================
  // 시험 모드 감지 및 examId 가져오기
  // ========================================
  const isExamMode = useIsExamMode();
  const examId = useExamId();
  const addSubmission = useExamSubmissionStore((state) => state.addSubmission);

  // ========================================
  // 조건부 API 호출: examData 없을 때만
  // ========================================
  const { data: practiceProblemData, isPending: practiceIsPending } = useIntentDetail(problemId, {
    enabled: !examData,  // examData 있으면 API 호출 안 함
  });

  // ========================================
  // 최종 데이터: Exam 우선, 없으면 Practice
  // ========================================
  const problemData = examData ?? practiceProblemData;
  const problemIsPending = examData ? false : practiceIsPending;

  const { submit, data: evaluateData, isPending: evaluateIsPending, isSuccess: evaluateIsSuccess, reset } = useEvaluateIntent(
    problemId
  );

  const [answers, setAnswers] = useState<IntentAnswers>({});
  const [activeHighlight, setActiveHighlight] = useState<number | null>(null);

  // 탭 상태 관리
  const [activeTab, setActiveTab] = useState<string>("solve");
  const [dynamicTabs, setDynamicTabs] = useState<DynamicTab[]>([]);

  // Highlights 추출
  const highlights = useMemo(() => {
    if (!problemData || !("highlights" in problemData)) return [];
    return problemData.highlights;
  }, [problemData]);

  // 활성 하이라이팅 영역 계산
  const activeHighlightArea = useMemo(() => {
    if (activeHighlight === null) return undefined;
    const question = highlights.find(
      (h) => h.questionNumber === activeHighlight
    );
    if (!question) return undefined;
    return {
      startLine: question.startLine,
      endLine: question.endLine,
    };
  }, [activeHighlight, highlights]);

  const answerForQuestionList = useMemo<Record<string | number, string>>(() => {
    return Object.entries(answers).reduce((acc, [key, value]) => {
      acc[Number(key)] = value;
      return acc;
    }, {} as Record<string | number, string>);
  }, [answers]);

  const handleAnswerChange = (
    questionNumber: string | number,
    value: string
  ) => {
    const numKey =
      typeof questionNumber === "string"
        ? Number(questionNumber)
        : questionNumber;
    setAnswers((prev) => ({ ...prev, [numKey]: value }));
  };

  const handleHighlight = (questionNumber: string | number | null) => {
    if (questionNumber === null) {
      setActiveHighlight(null);
    } else {
      const numKey =
        typeof questionNumber === "string"
          ? Number(questionNumber)
          : questionNumber;
      setActiveHighlight(numKey);
    }
  };

  // 제출 기록을 탭으로 확장
  const handleExpandToTab = useCallback(
    (submissionId: number | string, submissionNo: number) => {
      const tabId = `submission-${submissionId}`;

      // 이미 존재하는 탭이면 해당 탭으로 전환만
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
            <IntentSubmissionDetail
              submissionId={submissionId}
              problemId={problemId}
            />
          </div>
        ),
      };

      setDynamicTabs((prev) => [...prev, newTab]);
      setActiveTab(tabId); // 새로 생성된 탭으로 자동 전환
    },
    [dynamicTabs, highlights]
  );

  // 탭 닫기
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

  const handleSubmit = () => {
    const userComments = Object.entries(answers)
      .map(([questionNumber, comment]) => ({
        questionNumber: Number(questionNumber),
        comment,
      }))
      .sort((a, b) => a.questionNumber - b.questionNumber);

    submit({ problemId, userComments });
  };

  if (problemIsPending) return <div>로딩중</div>;
  if (!problemData) return <div>데이터가 존재하지 않습니다.</div>;

  // 왼쪽 패널: 설명 + 에디터 (수직)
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

        {/* 코드 에디터 */}
        <Panel defaultSize={88} minSize={70}>
          <div data-tour="code-editor">
            <CodeEditor
              variant={determineVariant(problemType)}
              code={problemData.content}
              language={problemData.language}
              activeHighlightArea={activeHighlightArea}
            />
          </div>
        </Panel>
      </PanelGroup>
    </div>
  );

  // 오른쪽 패널: Question 리스트
  const rightPanel = (
    <div className="h-full overflow-auto p-4" data-tour="question-list">
      <QuestionList
        mode="question"
        questions={highlights}
        answers={answerForQuestionList}
        onAnswerChange={handleAnswerChange}
        onHighlight={handleHighlight}
      />
    </div>
  );

  // 제출 기록 패널
  const submissionsPanel = (
    <div className="h-full overflow-auto p-4">
      <h2 className="text-xl font-bold mb-4">제출 기록</h2>
      <IntentSubmissions
        submissionType="mine"
        problemType="review-intent"
        problemId={problemData.problemId}
        onExpandToTab={handleExpandToTab}
      />
    </div>
  );

  return (
    <>
      <ProblemSolvingLayout
        title={problemData.title || `${problemId}`}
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

      <EvaluateResultModal
        isOpen={evaluateIsPending || evaluateIsSuccess}
        onClose={reset}
        result={evaluateData as any}
        problemType={problemType}
        isPending={evaluateIsPending}
      />
    </>
  );
}
