"use client";

import { use, useState, useMemo, useEffect } from "react";
import { useRouter } from "next/navigation";
import { getGradingData, saveProblemGrading } from "@/features/evaluate/api/gradingApi";
import type { GradingData, Problem, SubmittedFile, TestCaseResult } from "@/features/evaluate/types/gradingTypes";
import { ProblemType, GradingStatus } from "@/features/evaluate/types/gradingTypes";
import CustomMonacoEditor from "@/features/createproblem/CodeReview/CustomMonacoEditor";
import type { Highlight } from "@/features/createproblem/shared/types";
import type { FileNode } from "@/features/createproblem/MonacoEditor/types";

// 언어 감지 함수
const detectLanguage = (filename: string): string => {
  const ext = filename.split('.').pop()?.toLowerCase();
  const languageMap: Record<string, string> = {
    'js': 'javascript',
    'ts': 'typescript',
    'jsx': 'javascript',
    'tsx': 'typescript',
    'py': 'python',
    'java': 'java',
    'cpp': 'cpp',
    'c': 'c',
    'go': 'go',
    'rs': 'rust',
    'rb': 'ruby',
    'php': 'php',
    'swift': 'swift',
    'kt': 'kotlin',
  };
  return languageMap[ext || ''] || 'plaintext';
};

// 파일 트리 컴포넌트
function FileTreeComponent({
  nodes,
  onSelect,
  currentFile,
  depth = 0,
}: {
  nodes: FileNode[];
  onSelect: (file: FileNode) => void;
  currentFile: FileNode | null;
  depth?: number;
}) {
  const [expanded, setExpanded] = useState<Set<string>>(new Set());

  const toggleExpand = (path: string) => {
    const newExpanded = new Set(expanded);
    newExpanded.has(path) ? newExpanded.delete(path) : newExpanded.add(path);
    setExpanded(newExpanded);
  };

  return (
    <div className="text-sm">
      {nodes.map((node) => (
        <div key={node.path}>
          <div
            className={`flex items-center gap-1 px-2 py-1 cursor-pointer hover:bg-gray-200 rounded ${
              currentFile?.path === node.path ? "bg-blue-100" : ""
            }`}
            style={{ paddingLeft: `${depth * 12 + 8}px` }}
            onClick={() => {
              if (node.type === "directory") {
                toggleExpand(node.path);
              } else {
                onSelect(node);
              }
            }}
          >
            <span className="w-4">
              {node.type === "directory"
                ? expanded.has(node.path)
                  ? "📂"
                  : "📁"
                : "📄"}
            </span>
            <span>{node.name}</span>
          </div>
          {node.type === "directory" &&
            expanded.has(node.path) &&
            node.children && (
              <FileTreeComponent
                nodes={node.children}
                onSelect={onSelect}
                currentFile={currentFile}
                depth={depth + 1}
              />
            )}
        </div>
      ))}
    </div>
  );
}

// 테스트 케이스 카드 컴포넌트
function TestCaseCard({ testCase, index }: { testCase: TestCaseResult; index: number }) {
  return (
    <div className={`border rounded-lg p-4 ${
      testCase.passed ? "bg-green-50 border-green-200" : "bg-red-50 border-red-200"
    }`}>
      <div className="flex items-center justify-between mb-2">
        <div className="flex items-center gap-2">
          <span className="text-sm font-semibold text-gray-700">
            테스트 케이스 {index + 1}
          </span>
          {testCase.hidden && (
            <span className="text-xs bg-purple-100 text-purple-700 px-2 py-0.5 rounded-full">
              Hidden
            </span>
          )}
        </div>
        <div className="flex items-center gap-2">
          <span className="text-xs text-gray-500">{testCase.executionTimeMs}ms</span>
          <span className={`text-xs font-medium px-2 py-0.5 rounded-full ${
            testCase.passed
              ? "bg-green-100 text-green-700"
              : "bg-red-100 text-red-700"
          }`}>
            {testCase.passed ? "✓ 통과" : "✗ 실패"}
          </span>
        </div>
      </div>

      {testCase.io && (
        <div className="space-y-2 text-xs">
          <div>
            <div className="font-medium text-gray-600 mb-1">입력:</div>
            <div className="bg-white p-2 rounded border border-gray-200 font-mono whitespace-pre-wrap">
              {testCase.io.input || "(없음)"}
            </div>
          </div>
          <div>
            <div className="font-medium text-gray-600 mb-1">실제 출력:</div>
            <div className="bg-white p-2 rounded border border-gray-200 font-mono whitespace-pre-wrap">
              {testCase.io.output || "(없음)"}
            </div>
          </div>
          <div>
            <div className="font-medium text-gray-600 mb-1">기대 출력:</div>
            <div className="bg-white p-2 rounded border border-gray-200 font-mono whitespace-pre-wrap">
              {testCase.io.expected || "(없음)"}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default function GradingPage({
  params,
}: {
  params: Promise<{ testId: string; candidateId: string }>;
}) {
  const router = useRouter();
  const resolvedParams = use(params);
  const [gradingData, setGradingData] = useState<GradingData | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [correctAnswers, setCorrectAnswers] = useState<number>(0);
  const [selectedProblemId, setSelectedProblemId] = useState<number | null>(null);
  const [intentAnswers, setIntentAnswers] = useState<Record<string, boolean>>({});
  const [gradedProblems, setGradedProblems] = useState<Set<number>>(new Set());
  const [selectedFile, setSelectedFile] = useState<FileNode | null>(null);

  // API 호출하여 채점 데이터 가져오기
  useEffect(() => {
    const fetchGradingData = async () => {
      try {
        setIsLoading(true);
        setError(null);
        const examId = resolvedParams.testId.replace('test-', '');
        const candidateId = parseInt(resolvedParams.candidateId.replace('c', ''), 10);
        const data = await getGradingData(examId, candidateId);
        setGradingData(data);

        // 첫 번째 문제를 기본 선택
        if (data.problems.length > 0) {
          setSelectedProblemId(data.problems[0].problemId);
        }

        // 이미 채점된 문제들 설정
        const graded = new Set(
          data.problems
            .filter((p) => p.gradingStatus === GradingStatus.GRADED)
            .map((p) => p.problemId)
        );
        setGradedProblems(graded);
      } catch (err) {
        console.error('Failed to fetch grading data:', err);
        setError(err instanceof Error ? err.message : '채점 데이터를 불러오는데 실패했습니다.');
      } finally {
        setIsLoading(false);
      }
    };

    fetchGradingData();
  }, [resolvedParams.testId, resolvedParams.candidateId]);

  const selectedProblem = gradingData?.problems.find((p) => p.problemId === selectedProblemId);

  // CODE_REVIEW 문제의 solutionReviews를 Highlight[]로 변환
  const solutionHighlights = useMemo<Highlight[]>(() => {
    if (!selectedProblem || selectedProblem.problemType !== ProblemType.CODE_REVIEW) return [];

    return selectedProblem.solutionReviews.map((review, index) => ({
      id: `solution-${index}`,
      start: { line: review.startLine, column: 1 },
      end: { line: review.endLine, column: 1 },
      comment: review.comment,
    }));
  }, [selectedProblem]);

  // CODE_REVIEW 문제의 candidateCodeReviewComments를 Highlight[]로 변환
  const submittedHighlights = useMemo<Highlight[]>(() => {
    if (!selectedProblem || selectedProblem.problemType !== ProblemType.CODE_REVIEW) return [];
    if (!selectedProblem.candidateCodeReviewComments) return [];

    return selectedProblem.candidateCodeReviewComments.map((review, index) => ({
      id: `submitted-${index}`,
      start: { line: review.startLine, column: 1 },
      end: { line: review.endLine, column: 1 },
      comment: review.comment,
    }));
  }, [selectedProblem]);

  // SubmittedFile[]을 FileNode[]로 변환
  const convertFilesToTree = (files: SubmittedFile[]): FileNode[] => {
    const fileMap = new Map<string, FileNode>();
    const rootNodes: FileNode[] = [];

    files.forEach((file) => {
      const actualPath = file.path;
      const actualContent = file.content;

      const pathParts = actualPath.split("/");
      let currentPath = "";

      pathParts.forEach((part, index) => {
        const parentPath = currentPath;
        currentPath = currentPath ? `${currentPath}/${part}` : part;

        if (!fileMap.has(currentPath)) {
          const isFile = index === pathParts.length - 1;
          const node: FileNode = {
            name: part,
            path: currentPath,
            type: isFile ? "file" : "directory",
            content: isFile ? actualContent : undefined,
            children: isFile ? undefined : [],
          };
          fileMap.set(currentPath, node);

          if (parentPath === "") {
            rootNodes.push(node);
          } else {
            const parent = fileMap.get(parentPath);
            if (parent && parent.children) {
              parent.children.push(node);
            }
          }
        }
      });
    });

    return rootNodes;
  };

  // ASSIGNMENT/DEBUG의 파일 트리
  const candidateFileTree = useMemo<FileNode[]>(() => {
    if (!selectedProblem) return [];
    if (selectedProblem.problemType === ProblemType.ASSIGNMENT) {
      return selectedProblem.candidateSubmittedFiles
        ? convertFilesToTree(selectedProblem.candidateSubmittedFiles)
        : [];
    }
    if (selectedProblem.problemType === ProblemType.DEBUG) {
      return selectedProblem.candidateSubmittedFiles
        ? convertFilesToTree(selectedProblem.candidateSubmittedFiles)
        : [];
    }
    return [];
  }, [selectedProblem]);

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50">
        <main className="container mx-auto px-6 py-10">
          <p className="text-gray-500">로딩 중...</p>
        </main>
      </div>
    );
  }

  if (error || !gradingData) {
    return (
      <div className="min-h-screen bg-gray-50">
        <main className="container mx-auto px-6 py-10">
          <p className="text-red-500">{error || '데이터를 찾을 수 없습니다.'}</p>
        </main>
      </div>
    );
  }

  const handleSubmitGrade = async (isCorrect: boolean) => {
    // 채점 완료 처리
    if (selectedProblem && gradingData) {
      const totalQuestions = selectedProblem.problemType === ProblemType.CODE_REVIEW
        ? selectedProblem.totalQuestionCount
        : selectedProblem.problemType === ProblemType.INTENT
        ? selectedProblem.totalQuestionCount
        : 0;

      // INTENT 타입은 체크박스로 채점
      let correctCount = correctAnswers;
      if (selectedProblem.problemType === ProblemType.INTENT) {
        correctCount = Object.values(intentAnswers).filter(Boolean).length;
      }

      try {
        // API 호출
        await saveProblemGrading({
          examId: gradingData.examId,
          candidateId: gradingData.candidateId,
          problemId: selectedProblem.problemId,
          correctQuestionCount: correctCount,
          totalQuestionCount: totalQuestions,
          passed: isCorrect,
        });

        // 채점 완료 상태 업데이트
        setGradedProblems((prev) => new Set(prev).add(selectedProblem.problemId));

        const result = isCorrect ? "정답" : "오답";
        alert(
          `문제 ${selectedProblem.problemId} ${result}으로 기록: ${correctCount}/${totalQuestions} (세부 점수)`
        );

        setCorrectAnswers(0); // 다음 문제를 위해 초기화
        setIntentAnswers({}); // INTENT 체크박스 초기화
      } catch (error) {
        console.error('Failed to save grading:', error);
        alert('채점 결과 저장에 실패했습니다. 다시 시도해주세요.');
      }
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-10">
        {/* 헤더 */}
        <div className="bg-white rounded-xl shadow-md p-6 mb-6">
          <div className="flex justify-between items-center">
            <div>
              <h1 className="text-2xl font-bold text-gray-900 mb-2">시험 #{gradingData.examId} - 채점</h1>
              <div className="text-sm text-gray-600 space-y-1">
                <p>
                  <span className="font-medium">응시자:</span> {gradingData.candidateName} ({gradingData.candidateEmail})
                </p>
              </div>
            </div>
            <button
              onClick={() => router.push(`/company/dashboard`)}
              className="text-gray-600 hover:text-gray-900 px-4 py-2 rounded-lg hover:bg-gray-100 transition-colors"
            >
              돌아가기
            </button>
          </div>
        </div>

        {/* 문제 선택 및 채점 영역 */}
        <div className="grid grid-cols-4 gap-6 mb-6">
          {/* 왼쪽: 문제 목록 */}
          <div className="col-span-1">
            <div className="bg-white rounded-xl shadow-md p-4">
              <h3 className="text-lg font-bold text-gray-900 mb-4">문제 목록</h3>
              <div className="text-xs text-gray-500 mb-3">
                채점 완료: {gradedProblems.size}/{gradingData.problems.length}
              </div>
              <ul className="space-y-2">
                {gradingData.problems.map((problem) => {
                  const isGraded = gradedProblems.has(problem.problemId);

                  // 자동 채점 결과 확인 (ASSIGNMENT, DEBUG)
                  const hasAutoGradingResult =
                    (problem.problemType === ProblemType.ASSIGNMENT || problem.problemType === ProblemType.DEBUG)
                    && problem.gradingResult !== null;
                  const autoGradingPassed = hasAutoGradingResult ? problem.gradingResult?.passed : null;

                  // 수동 채점 결과 확인 (CODE_REVIEW, INTENT)
                  const hasManualGradingResult =
                    (problem.problemType === ProblemType.CODE_REVIEW || problem.problemType === ProblemType.INTENT)
                    && isGraded && problem.passed !== null;
                  const manualGradingPassed = hasManualGradingResult ? problem.passed : null;

                  // 최종 pass/fail 상태
                  const isPassed = autoGradingPassed ?? manualGradingPassed;
                  const hasResult = hasAutoGradingResult || hasManualGradingResult;

                  return (
                    <li key={problem.problemId}>
                      <button
                        onClick={() => setSelectedProblemId(problem.problemId)}
                        className={`w-full text-left p-3 rounded-lg transition-all relative ${
                          selectedProblemId === problem.problemId
                            ? "bg-blue-100 outline outline-2 outline-blue-500 text-blue-900 font-medium"
                            : "bg-gray-50 hover:bg-gray-100 text-gray-700"
                        }`}
                      >
                        <div className="flex items-center justify-between mb-1">
                          <div className="text-sm font-medium flex items-center gap-2">
                            <span>문제 {problem.problemId}</span>
                            {hasResult && (
                              isPassed ? (
                                <svg
                                  className="w-4 h-4 text-green-600"
                                  fill="currentColor"
                                  viewBox="0 0 20 20"
                                >
                                  <path
                                    fillRule="evenodd"
                                    d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z"
                                    clipRule="evenodd"
                                  />
                                </svg>
                              ) : (
                                <svg
                                  className="w-4 h-4 text-red-600"
                                  fill="currentColor"
                                  viewBox="0 0 20 20"
                                >
                                  <path
                                    fillRule="evenodd"
                                    d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z"
                                    clipRule="evenodd"
                                  />
                                </svg>
                              )
                            )}
                          </div>
                          {hasResult && (
                            <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${
                              isPassed
                                ? "bg-green-100 text-green-700"
                                : "bg-red-100 text-red-700"
                            }`}>
                              {isPassed ? "정답" : "오답"}
                            </span>
                          )}
                        </div>
                        <div className="text-xs text-gray-500">{problem.problemType}</div>
                      </button>
                    </li>
                  );
                })}
              </ul>
            </div>
          </div>

          {/* 오른쪽: 채점 내용 */}
          <div className="col-span-3">
            <div className="bg-white rounded-xl shadow-md p-6">
              <h2 className="text-xl font-bold text-gray-900 mb-2">{selectedProblem?.title}</h2>
              <div className="flex items-center gap-2 mb-6">
                <span className="text-xs bg-purple-100 text-purple-800 px-2 py-1 rounded-full font-medium">
                  {selectedProblem?.problemType}
                </span>
              </div>

              {/* CODE_REVIEW 타입: 코드 비교 화면 */}
              {selectedProblem?.problemType === ProblemType.CODE_REVIEW && (
                <div className="grid grid-cols-2 gap-6">
                  {/* 왼쪽: 모범 답안 */}
                  <div className="flex flex-col">
                    <div className="flex items-center justify-between mb-3">
                      <h3 className="text-lg font-semibold text-gray-800">모범 답안</h3>
                      <span className="text-xs bg-blue-100 text-blue-800 px-2 py-1 rounded-full font-medium">
                        정답 리뷰: {selectedProblem.problemType === ProblemType.CODE_REVIEW ? selectedProblem.solutionReviews.length : 0}개
                      </span>
                    </div>
                    {selectedProblem?.problemType === ProblemType.CODE_REVIEW && selectedProblem.problemCode ? (
                      <CustomMonacoEditor
                        key={`solution-${selectedProblem.problemId}`}
                        code={selectedProblem.problemCode}
                        setCode={() => {}} // 읽기 전용
                        language={selectedProblem.language}
                        highlights={solutionHighlights}
                        onAddHighlight={() => {}} // 읽기 전용
                        onSelectHighlight={() => {}} // 읽기 전용
                        selectedHighlight={null}
                        onUpdateHighlight={() => {}} // 읽기 전용
                        onDeleteHighlight={() => {}} // 읽기 전용
                        readOnly={true}
                      />
                    ) : (
                      <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                        모범 답안이 없습니다.
                      </div>
                    )}
                  </div>

                  {/* 오른쪽: 사용자 답안 */}
                  <div className="flex flex-col">
                    <div className="flex items-center justify-between mb-3">
                      <h3 className="text-lg font-semibold text-gray-800">사용자 답안</h3>
                      <span className="text-xs bg-green-100 text-green-800 px-2 py-1 rounded-full font-medium">
                        제출 리뷰: {selectedProblem.problemType === ProblemType.CODE_REVIEW && selectedProblem.candidateCodeReviewComments ? selectedProblem.candidateCodeReviewComments.length : 0}개
                      </span>
                    </div>
                    {selectedProblem.problemType === ProblemType.CODE_REVIEW && selectedProblem.problemCode ? (
                      <CustomMonacoEditor
                        key={`submitted-${selectedProblem.problemId}`}
                        code={selectedProblem.problemCode}
                        setCode={() => {}} // 읽기 전용
                        language={selectedProblem.language}
                        highlights={submittedHighlights}
                        onAddHighlight={() => {}} // 읽기 전용
                        onSelectHighlight={() => {}} // 읽기 전용
                        selectedHighlight={null}
                        onUpdateHighlight={() => {}} // 읽기 전용
                        onDeleteHighlight={() => {}} // 읽기 전용
                        readOnly={true}
                      />
                    ) : (
                      <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                        제출된 코드가 없습니다.
                      </div>
                    )}
                  </div>
                </div>
              )}

              {/* INTENT 타입: 코드 + 질문-답안 폼 */}
              {selectedProblem?.problemType === ProblemType.INTENT && (
                <div className="grid grid-cols-2 gap-6">
                  {/* 왼쪽: 코드 */}
                  <div className="flex flex-col">
                    <div className="flex items-center justify-between mb-3">
                      <h3 className="text-lg font-semibold text-gray-800">코드</h3>
                    </div>
                    {selectedProblem?.problemCode ? (
                      <CustomMonacoEditor
                        key={`intent-${selectedProblem.problemId}`}
                        code={selectedProblem.problemCode}
                        setCode={() => {}} // 읽기 전용
                        language={selectedProblem.language}
                        highlights={[]} // 하이라이트 없음
                        onAddHighlight={() => {}} // 읽기 전용
                        onSelectHighlight={() => {}} // 읽기 전용
                        selectedHighlight={null}
                        onUpdateHighlight={() => {}} // 읽기 전용
                        onDeleteHighlight={() => {}} // 읽기 전용
                        readOnly={true}
                      />
                    ) : (
                      <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                        코드가 없습니다.
                      </div>
                    )}
                  </div>

                  {/* 오른쪽: 질문-답안 폼 */}
                  <div className="flex flex-col">
                    <div className="flex items-center justify-between mb-3">
                      <h3 className="text-lg font-semibold text-gray-800">의도 설명 비교</h3>
                      <span className="text-xs bg-blue-100 text-blue-800 px-2 py-1 rounded-full font-medium">
                        질문 {selectedProblem.problemType === ProblemType.INTENT ? selectedProblem.solutionIntentComments.length : 0}개
                      </span>
                    </div>
                    <div className="space-y-4 overflow-y-auto" style={{ maxHeight: "600px" }}>
                      {selectedProblem.problemType === ProblemType.INTENT && selectedProblem.solutionIntentComments.map((solution, index) => {
                        // 같은 questionNumber의 사용자 답안 찾기
                        const userAnswer = selectedProblem.candidateIntentComments?.find(
                          (c) => c.questionNumber === solution.questionNumber
                        );

                        return (
                          <div
                            key={solution.questionNumber}
                            className="border border-gray-300 rounded-lg p-4 bg-gray-50"
                          >
                            {/* 헤더 - IntentQuestionCard 스타일 */}
                            <div className="flex items-center justify-between mb-3">
                              <div>
                                <div className="text-sm font-semibold text-gray-700">질문 {solution.questionNumber}</div>
                                <div className="text-xs text-gray-500">
                                  Line {solution.startLine}
                                  {solution.endLine !== solution.startLine && `-${solution.endLine}`}
                                </div>
                              </div>
                            </div>

                            {/* 질문 - IntentQuestionCard 스타일 (읽기 전용) */}
                            <div className="mb-3">
                              <label className="block text-xs font-medium text-gray-700 mb-1">질문</label>
                              <div className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm bg-white text-gray-800">
                                {solution.question || "코드의 의도를 설명하시오"}
                              </div>
                            </div>

                            {/* 모범 답안 - IntentQuestionCard 스타일 (읽기 전용) */}
                            <div className="mb-3">
                              <label className="block text-xs font-medium text-gray-700 mb-1">모범 답안</label>
                              <div className="w-full px-3 py-2 bg-blue-50 border border-blue-200 rounded-lg text-sm text-gray-800">
                                {solution.comment}
                              </div>
                            </div>

                            {/* 사용자 답안 */}
                            <div className="mb-3">
                              <label className="block text-xs font-medium text-gray-700 mb-1">사용자 답안</label>
                              <div
                                className={`w-full px-3 py-2 border rounded-lg text-sm ${
                                  userAnswer
                                    ? "bg-green-50 border-green-200 text-gray-800"
                                    : "bg-gray-100 border-gray-300 text-gray-400"
                                }`}
                              >
                                {userAnswer ? userAnswer.comment : "답안 없음"}
                              </div>
                            </div>

                            {/* 채점 체크박스 */}
                            <div className="pt-3 border-t border-gray-300">
                              <label className="flex items-center cursor-pointer group">
                                <input
                                  type="checkbox"
                                  checked={intentAnswers[solution.questionNumber] || false}
                                  onChange={(e) => {
                                    setIntentAnswers((prev) => ({
                                      ...prev,
                                      [solution.questionNumber]: e.target.checked,
                                    }));
                                  }}
                                  className="w-4 h-4 text-blue-600 rounded focus:ring-2 focus:ring-blue-500"
                                />
                                <span className="ml-2 text-sm text-gray-700 group-hover:text-gray-900">
                                  정답
                                </span>
                              </label>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                </div>
              )}

              {/* ASSIGNMENT/DEBUG 타입: 파일 트리 + 테스트 케이스 결과 */}
              {(selectedProblem?.problemType === ProblemType.ASSIGNMENT ||
                selectedProblem?.problemType === ProblemType.DEBUG) && (
                <div className="grid grid-cols-2 gap-6">
                  {/* 왼쪽: 파일 트리 + 코드 */}
                  <div className="flex flex-col">
                    <div className="flex items-center justify-between mb-3">
                      <h3 className="text-lg font-semibold text-gray-800">제출 파일</h3>
                      <span className="text-xs bg-green-100 text-green-800 px-2 py-1 rounded-full font-medium">
                        {candidateFileTree.length > 0 ? `${candidateFileTree.length}개 파일` : "제출 없음"}
                      </span>
                    </div>
                    {candidateFileTree.length > 0 ? (
                      <div className="flex gap-3" style={{ height: "800px" }}>
                        {/* 파일 트리 */}
                        <div className="w-64 border rounded-lg bg-gray-50 overflow-y-auto">
                          <FileTreeComponent
                            nodes={candidateFileTree}
                            onSelect={setSelectedFile}
                            currentFile={selectedFile}
                          />
                        </div>
                        {/* 코드 에디터 */}
                        <div className="flex-1">
                          {selectedFile && selectedFile.type === "file" ? (
                            <CustomMonacoEditor
                              key={`file-${selectedProblem.problemId}-${selectedFile.path}`}
                              code={selectedFile.content || ""}
                              setCode={() => {}}
                              language={detectLanguage(selectedFile.name)}
                              highlights={[]}
                              onAddHighlight={() => {}}
                              onSelectHighlight={() => {}}
                              selectedHighlight={null}
                              onUpdateHighlight={() => {}}
                              onDeleteHighlight={() => {}}
                              readOnly={true}
                            />
                          ) : (
                            <div className="h-full flex items-center justify-center border border-gray-300 rounded-lg bg-gray-50">
                              <p className="text-gray-500">파일을 선택하세요</p>
                            </div>
                          )}
                        </div>
                      </div>
                    ) : (
                      <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                        제출된 파일이 없습니다.
                      </div>
                    )}
                  </div>

                  {/* 오른쪽: 테스트 케이스 결과 */}
                  <div className="flex flex-col">
                    <div className="flex items-center justify-between mb-3">
                      <h3 className="text-lg font-semibold text-gray-800">테스트 결과</h3>
                      {selectedProblem.problemType === ProblemType.ASSIGNMENT && selectedProblem.gradingResult && (
                        <span className={`text-xs px-2 py-1 rounded-full font-medium ${
                          selectedProblem.gradingResult.passed
                            ? "bg-green-100 text-green-800"
                            : "bg-red-100 text-red-800"
                        }`}>
                          {selectedProblem.gradingResult.totalCorrectCount}/{selectedProblem.gradingResult.totalCount} 통과
                        </span>
                      )}
                      {selectedProblem.problemType === ProblemType.DEBUG && selectedProblem.gradingResult && (
                        <span className={`text-xs px-2 py-1 rounded-full font-medium ${
                          selectedProblem.gradingResult.passed
                            ? "bg-green-100 text-green-800"
                            : "bg-red-100 text-red-800"
                        }`}>
                          {selectedProblem.gradingResult.totalCorrectCount}/{selectedProblem.gradingResult.totalCount} 통과
                        </span>
                      )}
                    </div>
                    <div className="space-y-3 overflow-y-auto" style={{ maxHeight: "800px" }}>
                      {selectedProblem.problemType === ProblemType.ASSIGNMENT && selectedProblem.gradingResult ? (
                        selectedProblem.gradingResult.testCases.map((testCase, index) => (
                          <TestCaseCard key={index} testCase={testCase} index={index} />
                        ))
                      ) : selectedProblem.problemType === ProblemType.DEBUG && selectedProblem.gradingResult ? (
                        selectedProblem.gradingResult.testCases.map((testCase, index) => (
                          <TestCaseCard key={index} testCase={testCase} index={index} />
                        ))
                      ) : (
                        <div className="text-center py-8 text-gray-500 border border-gray-200 rounded-lg">
                          테스트 결과가 없습니다.
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>

        {/* 채점 폼 */}
        <div className="bg-white rounded-xl shadow-md p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4">
            채점하기
            {selectedProblemId && gradedProblems.has(selectedProblemId) && (
              <span className="ml-2 text-sm text-green-600 font-normal">
                (이미 채점 완료된 문제입니다)
              </span>
            )}
          </h2>
          <div className="space-y-4">
            {selectedProblem?.problemType === ProblemType.ASSIGNMENT ||
             selectedProblem?.problemType === ProblemType.DEBUG ? (
              selectedProblem.gradingResult ? (
                selectedProblem.gradingResult.passed ? (
                  <div className="px-4 py-6 bg-green-50 border border-green-200 rounded-lg text-center">
                    <div className="text-sm font-medium text-green-900 mb-2">
                      ✅ 정답
                    </div>
                    <p className="text-xs text-green-700">
                      모든 테스트 케이스를 통과했습니다. ({selectedProblem.gradingResult.totalCorrectCount}/{selectedProblem.gradingResult.totalCount})
                    </p>
                  </div>
                ) : (
                  <div className="px-4 py-6 bg-red-50 border border-red-200 rounded-lg text-center">
                    <div className="text-sm font-medium text-red-900 mb-2">
                      ❌ 오답
                    </div>
                    <p className="text-xs text-red-700">
                      일부 테스트 케이스를 통과하지 못했습니다. ({selectedProblem.gradingResult.totalCorrectCount}/{selectedProblem.gradingResult.totalCount})
                    </p>
                  </div>
                )
              ) : (
                <div className="px-4 py-6 bg-gray-50 border border-gray-200 rounded-lg text-center">
                  <div className="text-sm font-medium text-gray-900 mb-2">
                    ⏳ 채점 대기 중
                  </div>
                  <p className="text-xs text-gray-700">
                    아직 채점되지 않았습니다.
                  </p>
                </div>
              )
            ) : selectedProblem?.problemType === ProblemType.INTENT ? (
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  체크된 정답 개수
                </label>
                <div className="px-4 py-3 bg-gray-50 border border-gray-300 rounded-lg">
                  <span className="text-lg font-semibold text-blue-600">
                    {Object.values(intentAnswers).filter(Boolean).length}
                  </span>
                  <span className="text-gray-600">
                    {" "}
                    / {selectedProblem.problemType === ProblemType.INTENT ? selectedProblem.solutionIntentComments.length : 0}
                  </span>
                </div>
                <p className="mt-2 text-xs text-gray-500">
                  위의 각 질문에서 체크박스를 선택하여 정답을 표시하세요
                </p>
              </div>
            ) : (
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  정답 개수 (0-{selectedProblem?.problemType === ProblemType.CODE_REVIEW ? selectedProblem.solutionReviews.length : 0})
                </label>
                <input
                  type="number"
                  min="0"
                  max={selectedProblem?.problemType === ProblemType.CODE_REVIEW ? selectedProblem.solutionReviews.length : 0}
                  value={correctAnswers}
                  onChange={(e) => setCorrectAnswers(Number(e.target.value))}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  placeholder="정답 개수를 입력하세요"
                />
              </div>
            )}
            <div className="flex justify-between items-center">
              <div className="text-sm text-gray-600">
                진행률: {gradedProblems.size}/{gradingData.problems.length} 문제 완료
              </div>
              <div className="flex space-x-3">
                <button
                  onClick={() => handleSubmitGrade(false)}
                  disabled={
                    selectedProblem?.problemType !== ProblemType.CODE_REVIEW &&
                    selectedProblem?.problemType !== ProblemType.INTENT
                  }
                  className={`px-6 py-2 rounded-lg transition-colors ${
                    selectedProblem?.problemType === ProblemType.CODE_REVIEW ||
                    selectedProblem?.problemType === ProblemType.INTENT
                      ? "bg-red-600 hover:bg-red-700 text-white"
                      : "bg-gray-300 text-gray-500 cursor-not-allowed"
                  }`}
                >
                  오답으로 기록
                </button>
                <button
                  onClick={() => handleSubmitGrade(true)}
                  disabled={
                    selectedProblem?.problemType !== ProblemType.CODE_REVIEW &&
                    selectedProblem?.problemType !== ProblemType.INTENT
                  }
                  className={`px-6 py-2 rounded-lg transition-colors ${
                    selectedProblem?.problemType === ProblemType.CODE_REVIEW ||
                    selectedProblem?.problemType === ProblemType.INTENT
                      ? "bg-green-600 hover:bg-green-700 text-white"
                      : "bg-gray-300 text-gray-500 cursor-not-allowed"
                  }`}
                >
                  정답으로 기록
                </button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}
