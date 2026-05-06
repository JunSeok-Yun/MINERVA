"use client";

import { useState, useImperativeHandle, forwardRef } from "react";
import { v4 as uuidv4 } from "uuid";
import CreateProblemTitle from "@/features/createproblem/CreateProblemTitle";
import ProblemTypeSelector from "@/features/createproblem/ProblemTypeSelector";
import MarkdownSection from "@/features/createproblem/MarkdownSection";
import TestCaseSection, { TestCase } from "@/features/createproblem/TestCaseSection";
import ProblemConstraintsSection from "@/features/createproblem/BaseInfo/ProblemConstraintsSection";
import MonacoCodeEditor from "@/features/createproblem/MonacoEditor/MonacoCodeEditor";
import CustomMonacoEditor from "@/features/createproblem/CodeReview/CustomMonacoEditor";
import IntentQuestionCard from "@/features/createproblem/IntentQuestion/IntentQuestionCard";
import HelperTooltip from "@/features/createproblem/components/HelperTooltip";
import { Highlight } from "@/features/createproblem/shared/types";
import {
  Question,
  convertQuestionTypeToProblemType,
  convertProblemTypeToQuestionType,
  convertSolutionReviewToHighlight,
  convertHighlightToSolutionReview,
} from "./types";
import { FileStructure, TestCase as ExamTestCase } from "@/features/evaluate/api/examApi";

interface QuestionEditorProps {
  question: Question;
  onSave: (question: Question) => void;
  onCancel: () => void;
}

export interface QuestionEditorHandle {
  handleCancel: () => void;
}

const QuestionEditor = forwardRef<QuestionEditorHandle, QuestionEditorProps>(
  ({ question, onSave, onCancel }, ref) => {
  const [title, setTitle] = useState(question.title);
  const [problemType, setProblemType] = useState(
    convertQuestionTypeToProblemType(question.type)
  );
  const [description, setDescription] = useState(question.description || "");

  // 테스트 케이스 (디버그, 과제 유형)
  const [testCases, setTestCases] = useState<TestCase[]>(() => {
    // 저장된 testCases가 있으면 복원
    if (question.testCases && question.testCases.length > 0) {
      return question.testCases.map((tc, index) => ({
        id: `tc-${index}`,
        input: tc.inputData,
        output: tc.outputData,
        hidden: tc.isHidden,
      }));
    }
    return [{ id: uuidv4(), input: "", output: "", hidden: false }];
  });

  // Monaco 에디터 상태 (리뷰 유형)
  const [code, setCode] = useState(question.solutionCode || "");
  const [highlights, setHighlights] = useState<Highlight[]>(() => {
    // 저장된 solutionReviews를 Highlight 형태로 복원
    return question.solutionReviews
      .map((review) => convertSolutionReviewToHighlight(review))
      .filter((h): h is Highlight => h !== null);
  });
  const [language, setLanguage] = useState(question.language || "java");
  const [selectedHighlight, setSelectedHighlight] = useState<Highlight | null>(null);

  // 파일 구조 (디버그, 과제 유형)
  const [fileStructures, setFileStructures] = useState<FileStructure[]>(
    question.fileStructures || []
  );

  // 제약 조건 (디버그 유형)
  const [timeoutMs, setTimeoutMs] = useState(question.timeoutMs || 3000);
  const [memoryLimitMb, setMemoryLimitMb] = useState(question.memoryLimitMb || 256);

  const problemTypes = ["디버그", "과제", "리뷰-의도", "리뷰-취약점"];

  // 문제 유형 변경 시 확인 및 초기화
  const handleProblemTypeChange = (newType: string) => {
    // 현재 유형과 같으면 변경할 필요 없음
    if (newType === problemType) return;

    // 작성된 내용이 있는지 확인
    const hasContent =
      code.trim() !== "" ||
      highlights.length > 0 ||
      description.trim() !== "" ||
      (testCases.length > 1 || testCases[0].input !== "" || testCases[0].output !== "");

    if (hasContent) {
      const confirmed = confirm(
        "문제 유형을 변경하면 작성한 내용이 모두 초기화됩니다.\n계속하시겠습니까?"
      );
      if (!confirmed) return;
    }

    // 상태 초기화
    setProblemType(newType);
    setCode("");
    setHighlights([]);
    setTestCases([{ id: uuidv4(), input: "", output: "", hidden: false }]);
    setSelectedHighlight(null);
    setDescription("");
    setFileStructures([]);
    setTimeoutMs(3000);
    setMemoryLimitMb(256);
  };

  const needsTestCases = problemType === "디버그";
  const needsFileUpload = problemType === "디버그" || problemType === "과제";
  const isReviewType = problemType === "리뷰-의도" || problemType === "리뷰-취약점";

  const addTestCase = () => {
    setTestCases((prev) => [
      ...prev,
      { id: uuidv4(), input: "", output: "", hidden: false },
    ]);
  };

  const updateTestCase = (id: string, field: keyof TestCase, value: string | boolean) => {
    setTestCases((prev) => prev.map((tc) => (tc.id === id ? { ...tc, [field]: value } : tc)));
  };

  const deleteTestCase = (id: string) => {
    setTestCases((prev) => prev.filter((tc) => tc.id !== id));
  };

  const addHighlight = (newHighlight: Highlight) => {
    setHighlights((prev) => [...prev, newHighlight]);
  };

  const updateHighlight = (id: string, updates: Partial<Highlight>) => {
    setHighlights((prev) =>
      prev.map((h) => (h.id === id ? { ...h, ...updates } : h))
    );
  };

  const deleteHighlight = (id: string) => {
    setHighlights((prev) => prev.filter((h) => h.id !== id));
    if (selectedHighlight?.id === id) {
      setSelectedHighlight(null);
    }
  };

  // INTENT 전용: 질문/정답을 "|||"로 구분하여 저장
  const updateIntentQuestion = (id: string, question: string) => {
    setHighlights((prev) =>
      prev.map((h) => {
        if (h.id === id) {
          const [, answer] = (h.comment || "|||").split("|||");
          return { ...h, comment: `${question}|||${answer}` };
        }
        return h;
      })
    );
  };

  const updateIntentAnswer = (id: string, answer: string) => {
    setHighlights((prev) =>
      prev.map((h) => {
        if (h.id === id) {
          const [question] = (h.comment || "|||").split("|||");
          return { ...h, comment: `${question}|||${answer}` };
        }
        return h;
      })
    );
  };

  // 변경사항 확인
  const hasChanges = () => {
    // 제목이 변경되었는지
    if (title !== question.title) return true;

    // 설명이 변경되었는지
    if (description !== (question.description || "")) return true;

    // 코드가 변경되었는지
    if (code !== (question.solutionCode || "")) return true;

    // 하이라이트(리뷰)가 변경되었는지
    if (highlights.length !== question.solutionReviews.length) return true;

    return false;
  };

  const handleCancel = () => {
    if (hasChanges()) {
      const confirmed = confirm(
        "작성 중인 내용이 저장되지 않았습니다.\n변경 사항을 무시하고 닫으시겠습니까?"
      );
      if (!confirmed) return;
    }
    onCancel();
  };

  // 부모 컴포넌트에서 handleCancel을 호출할 수 있도록 노출
  useImperativeHandle(ref, () => ({
    handleCancel,
  }));

  const handleSave = () => {
    // 문제 유형 변환
    const questionType = convertProblemTypeToQuestionType(problemType);

    // highlights를 solutionReviews로 변환
    const solutionReviews = highlights
      .filter((h) => h.comment && h.comment.trim() !== "") // 댓글이 있는 것만
      .map((h) => convertHighlightToSolutionReview(h));

    // 리뷰 유형인 경우 최소 1개 이상의 정답 코멘트가 필요
    if (isReviewType && solutionReviews.length === 0) {
      alert("최소 1개 이상의 정답 코멘트를 추가해주세요!");
      return;
    }

    // testCases를 ExamTestCase 형식으로 변환 (DEBUGGING용)
    const convertedTestCases: ExamTestCase[] | undefined = needsTestCases
      ? testCases.map((tc, index) => ({
          testCaseNumber: index + 1,
          isHidden: tc.hidden,
          inputData: tc.input,
          outputData: tc.output,
        }))
      : undefined;

    onSave({
      ...question,
      title,
      type: questionType,
      description,
      solutionCode: code,
      solutionReviews,
      fileStructures: needsFileUpload ? fileStructures : undefined,
      testCases: convertedTestCases,
      language,
      timeoutMs: problemType === "디버그" ? timeoutMs : undefined,
      memoryLimitMb: problemType === "디버그" ? memoryLimitMb : undefined,
    });
  };

  return (
    <div className="bg-white rounded-xl shadow-md p-6">
      <div className="mb-6">
        <h2 className="text-xl font-bold text-gray-900">문제 생성</h2>
      </div>

      <div className="space-y-6">
        {/* 문제 제목 */}
        <CreateProblemTitle label="문제 제목" title={title} setTitle={setTitle} />

        {/* 문제 유형 선택 */}
        <ProblemTypeSelector
          problemTypes={problemTypes}
          selectedType={problemType}
          onChange={handleProblemTypeChange}
        />

        {/* 문제 설명 */}
        <MarkdownSection value={description} onChange={setDescription} />

        {/* 코드 에디터 (디버그, 과제) */}
        {needsFileUpload && (
          <div className="space-y-4">
            {/* 디버그/과제 타입: 폴더 구조 가이드 */}
            <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-3">
              <div className="flex items-start gap-2">
                <div className="text-blue-600 mt-0.5">
                  <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clipRule="evenodd" />
                  </svg>
                </div>
                <div className="flex-1">
                  <h4 className="text-sm font-semibold text-blue-900 mb-2">📁 폴더 구조 규칙 (필수)</h4>
                  <div className="text-sm text-blue-800 space-y-1">
                    <div className="font-mono bg-white rounded px-2 py-1.5 mb-2">
                      <div>{problemType === "디버그" ? "debugging" : "assignment"}/</div>
                      <div className="ml-4">├── problem/ <span className="text-gray-500">← 응시자에게 보여질 문제 파일 (읽기 전용)</span></div>
                      <div className="ml-4">└── answer/ <span className="text-gray-500">← 정답 코드 (응시자가 작성할 파일, 숨김)</span></div>
                    </div>
                    <ul className="list-disc list-inside space-y-1 text-xs">
                      <li><strong>problem/</strong> 폴더의 파일은 응시자에게 트리 구조로 보여집니다</li>
                      <li><strong>answer/</strong> 폴더의 파일은 응시자가 직접 작성하게 됩니다</li>
                      <li>두 폴더는 반드시 {problemType === "디버그" ? "debugging" : "assignment"} 폴더 바로 아래에 위치해야 합니다</li>
                    </ul>
                  </div>
                </div>
              </div>
            </div>

            <div className="mb-3">
              <HelperTooltip
                title="문제 만드는 법?"
                content={
                  problemType === "디버그"
                    ? [
                        "좌측 하단의 '📂 폴더 업로드' 버튼을 클릭하세요",
                        "위 폴더 구조 규칙에 맞는 프로젝트 폴더를 선택하세요",
                        "왼쪽 파일 트리에서 파일을 선택하여 코드를 확인할 수 있습니다",
                        "테스트 케이스를 추가하여 채점 기준을 설정하세요"
                      ]
                    : [
                        "좌측 하단의 '📂 폴더 업로드' 버튼을 클릭하세요",
                        "테스트할 프로젝트 폴더를 선택하세요",
                        "왼쪽 파일 트리에서 파일을 선택하여 코드를 확인할 수 있습니다",
                        "프로젝트 파일을 확인하세요"
                      ]
                }
              />
            </div>
            <MonacoCodeEditor
              mode="create"
              problemType={problemType}
              initialCode={code}
              language={language}
              initialFileStructures={fileStructures}
              onCodeChange={setCode}
              onFileStructureChange={setFileStructures}
            />
          </div>
        )}

        {/* 테스트 케이스 (디버그만) - 코드 에디터 바로 아래 */}
        {needsTestCases && (
          <TestCaseSection
            testCases={testCases}
            onAdd={addTestCase}
            onUpdate={updateTestCase}
            onRemove={deleteTestCase}
          />
        )}

        {/* 제약 조건 (디버그만) */}
        {problemType === "디버그" && (
          <ProblemConstraintsSection
            memoryLimitMb={memoryLimitMb}
            timeoutMs={timeoutMs}
            onUpdateMemoryLimit={setMemoryLimitMb}
            onUpdateTimeout={setTimeoutMs}
          />
        )}

        {/* 코드 에디터 + 리뷰 패널 (리뷰 유형) */}
        {isReviewType && (
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                언어: Java
              </label>
            </div>

            {/* CODE_REVIEW: 인라인 댓글 방식 */}
            {problemType === "리뷰-취약점" && (
              <>
                <div className="mb-3">
                  <HelperTooltip
                    title="문제 만드는 법?"
                    content={[
                      "코드 에디터에서 취약점이 있는 여러 줄을 드래그하세요",
                      "우측 상단에 나타나는 '✍️ 정답 코멘트 달기' 버튼을 클릭하세요",
                      "코드 아래 나타난 입력창에 정답 설명을 작성하세요",
                      "저장 버튼을 눌러 정답 코멘트를 등록하세요",
                      "여러 개의 취약점을 찾아 각각 코멘트를 달 수 있습니다"
                    ]}
                  />
                </div>
                <CustomMonacoEditor
                  code={code}
                  setCode={setCode}
                  language={language}
                  highlights={highlights}
                  onAddHighlight={addHighlight}
                  onSelectHighlight={setSelectedHighlight}
                  selectedHighlight={selectedHighlight}
                  onUpdateHighlight={updateHighlight}
                  onDeleteHighlight={deleteHighlight}
                />

                {/* 하이라이트 목록 */}
                <div>
                  <h3 className="text-sm font-medium text-gray-700 mb-2">
                    리뷰 목록 ({highlights.length})
                  </h3>
                  <div className="space-y-2">
                    {highlights.map((h) => (
                      <div
                        key={h.id}
                        className={`p-3 border rounded-lg cursor-pointer transition-colors ${
                          selectedHighlight?.id === h.id
                            ? "bg-blue-50 border-blue-300"
                            : "bg-gray-50 border-gray-200 hover:bg-gray-100"
                        }`}
                        onClick={() => setSelectedHighlight(h)}
                      >
                        <div className="flex items-start justify-between">
                          <div className="flex-1">
                            <div className="text-xs text-gray-500 mb-1">
                              Line {h.start.line}-{h.end.line}
                            </div>
                            <div className="text-sm text-gray-800">{h.comment || "코멘트 없음"}</div>
                          </div>
                          <button
                            onClick={(e) => {
                              e.stopPropagation();
                              deleteHighlight(h.id);
                            }}
                            className="text-red-600 hover:text-red-800 ml-2"
                          >
                            삭제
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </>
            )}

            {/* INTENT: 좌우 2단 레이아웃 */}
            {problemType === "리뷰-의도" && (
              <>
                <div className="mb-3">
                  <HelperTooltip
                    title="문제 만드는 법?"
                    content={[
                      "왼쪽 코드 에디터에서 질문하고 싶은 코드 영역을 드래그하세요",
                      "우측 상단에 나타나는 '✍️ 정답 코멘트 달기' 버튼을 클릭하세요",
                      "오른쪽 패널에 질문 카드가 생성됩니다",
                      "질문 입력란에 응시자에게 물어볼 질문을 작성하세요",
                      "모범 답안 입력란에 올바른 답변을 작성하세요"
                    ]}
                  />
                </div>
                <div className="grid grid-cols-2 gap-6">
                  {/* 왼쪽: 코드 에디터 */}
                  <div className="flex flex-col">
                    <h3 className="text-sm font-medium text-gray-700 mb-2">코드</h3>
                    <CustomMonacoEditor
                      code={code}
                      setCode={setCode}
                      language={language}
                      highlights={highlights}
                      onAddHighlight={addHighlight}
                      onSelectHighlight={() => {}} // INTENT에서는 Zone Widget 사용 안 함
                      selectedHighlight={null}
                      onUpdateHighlight={updateHighlight}
                      onDeleteHighlight={deleteHighlight}
                    />
                  </div>

                {/* 오른쪽: 질문-답안 카드 목록 */}
                <div className="flex flex-col">
                  <div className="flex items-center justify-between mb-2">
                    <h3 className="text-sm font-medium text-gray-700">
                      질문 목록 ({highlights.length})
                    </h3>
                  </div>
                  <div className="space-y-4 overflow-y-auto" style={{ maxHeight: "600px" }}>
                    {highlights.length === 0 ? (
                      <div className="text-center py-12 text-gray-500 text-sm border border-dashed border-gray-300 rounded-lg">
                        <p>코드를 드래그하여 질문을 추가하세요</p>
                      </div>
                    ) : (
                      highlights.map((h, index) => (
                        <IntentQuestionCard
                          key={h.id}
                          highlight={h}
                          index={index}
                          onUpdateQuestion={updateIntentQuestion}
                          onUpdateAnswer={updateIntentAnswer}
                          onDelete={deleteHighlight}
                        />
                      ))
                    )}
                  </div>
                </div>
              </div>
              </>
            )}
          </div>
        )}

        {/* 저장/취소 버튼 */}
        <div className="flex justify-end space-x-3 pt-4 border-t mt-6">
          <button
            onClick={handleCancel}
            className="px-6 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors"
          >
            취소
          </button>
          <button
            onClick={handleSave}
            disabled={!title}
            className={`px-6 py-2 rounded-lg transition-colors ${
              title
                ? "bg-blue-600 hover:bg-blue-700 text-white"
                : "bg-gray-300 text-gray-500 cursor-not-allowed"
            }`}
          >
            저장
          </button>
        </div>
      </div>
    </div>
  );
});

QuestionEditor.displayName = "QuestionEditor";

export default QuestionEditor;
