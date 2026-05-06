"use client";

import { useState, useMemo, useEffect, useCallback } from "react";
import { useAssignmentDetail } from "../../../problemDetail/hooks/useDetailDescription";
import { useEvaluateAssignment } from "../../hooks/useProblemSolving";
import {
  CodeEditor,
  FileTreePanel,
  buildFileTree,
  removeProjectPrefix,
  type FileNode,
} from "@/features/problem/components/codeEditor";
import type { FileItem } from "../../api/ProblemSolvingApiTypes";
import {
  ProblemSolvingLayout,
  DynamicTab,
} from "../shared/ProblemSolvingLayout";
import { ProblemSolvingDescription } from "../shared/ProblemSolvingDescription";
import { EvaluateResultModal } from "../ui/EvaluateResultModal";
import { AssignmentSubmissions } from "@/features/problem/problemDetail/components/ProblemDetailTabs/Submissions/AssignmentSubmissions";
import { AssignmentSubmissionDetail } from "./AssignmentSubmissionDetail";
import { ChevronRight } from "lucide-react";
import { EvaluateUnionResponse } from "../../api/ProblemSolvingApiTypes";
import type { ExamAssignmentDetail } from "@/features/candidate/exam/api/examProblemApiTypes";
import { useIsExamMode, useExamId } from "@/features/candidate/exam/utils/examMode";
import { useExamSubmissionStore } from "@/features/candidate/exam/stores/useExamSubmissionStore";

interface AssignmentSolvingProps {
  problemId: string;
  examData?: ExamAssignmentDetail;  // Exam mode에서 전달받음
}

/**
 * 과제 테스트 풀이 컴포넌트
 *
 * ## 레이아웃
 * - 왼쪽 패널: 문제 설명 전체
 * - 오른쪽 패널: 파일 트리 + 에디터
 *
 * ## 핵심 기능
 * 1. 다중 파일 편집
 * 2. 파일 선택 시 에디터 내용 자동 전환
 * 3. 코드 수정 시 실시간 상태 업데이트
 * 4. 전체 파일 제출
 *
 * ## 모드별 동작
 * - Practice mode: useAssignmentDetail로 API 호출
 * - Exam mode: examData prop 사용 (API 호출 안 함)
 */
export function AssignmentSolving({ problemId, examData }: AssignmentSolvingProps) {
  const problemType = "assignment";

  // ========================================
  // 시험 모드 감지 및 examId 가져오기
  // ========================================
  const isExamMode = useIsExamMode();
  const examId = useExamId();
  const addSubmission = useExamSubmissionStore((state) => state.addSubmission);

  // ========================================
  // 조건부 API 호출: examData 없을 때만
  // ========================================
  const { data: practiceProblemData, isPending: practiceIsPending } =
    useAssignmentDetail(problemId, {
      enabled: !examData,  // examData 있으면 API 호출 안 함
    });

  // ========================================
  // 최종 데이터: Exam 우선, 없으면 Practice
  // ========================================
  const problemData = examData ?? practiceProblemData;
  const problemIsPending = examData ? false : practiceIsPending;

  // 제출 API
  const {
    submit,
    data: evaluateData,
    isPending: evaluateIsPending,
    isSuccess: evaluateIsSuccess,
    reset,
  } = useEvaluateAssignment(problemId);

  // 상태 관리
  const [fileEdits, setFileEdits] = useState<Record<string, string>>({});
  const [selectedFilePath, setSelectedFilePath] = useState<string | null>(null);
  const [activeTab, setActiveTab] = useState<string>("solve");
  const [dynamicTabs, setDynamicTabs] = useState<DynamicTab[]>([]);
  const [isFileTreeCollapsed, setIsFileTreeCollapsed] = useState(false);

  // 파일 목록 (원본 + 수정 사항 병합)
  const files = useMemo<FileItem[]>(() => {
    if (!problemData) return [];

    return problemData.fileStructures.map((f) => {
      const path = removeProjectPrefix(f.filePath);
      return {
        path,
        content: fileEdits[path] ?? f.content, // 수정본 우선, 없으면 원본
      };
    });
  }, [problemData, fileEdits]);

  const currentFilePath = selectedFilePath ?? files[0]?.path ?? "";

  // 파일 트리 생성 (useMemo로 최적화)
  const fileTree = useMemo<FileNode[]>(() => {
    if (files.length === 0) return [];
    return buildFileTree(files);
  }, [files]);

  // 현재 파일 찾기
  const currentFile = useMemo(() => {
    return files.find((f) => f.path === currentFilePath);
  }, [files, currentFilePath]);

  // 파일 선택 핸들러
  const handleFileSelect = useCallback((path: string) => {
    setSelectedFilePath(path);
  }, []);

  // 코드 변경 핸들러
  const handleCodeChange = useCallback(
    (newCode: string) => {
      setFileEdits((prev) => ({
        ...prev,
        [currentFilePath]: newCode,
      }));
    },
    [currentFilePath]
  );

  // 제출 핸들러
  const handleSubmit = useCallback(() => {
    if (!problemData) return;

    submit({
      problemId,
      language: problemData.language,
      files: files,
    });
  }, [problemId, problemData, files, submit]);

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
            <AssignmentSubmissionDetail submissionId={submissionId} />
          </div>
        ),
      };

      setDynamicTabs((prev) => [...prev, newTab]);
      setActiveTab(tabId); // 새로 생성된 탭으로 자동 전환
    },
    [dynamicTabs]
  );

  // 탭 닫기 핸들러
  const handleCloseTab = useCallback(
    (tabId: string) => {
      setDynamicTabs((prev) => prev.filter((t) => t.id !== tabId));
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
  // 상세 정보 로딩/에러 처리
  // =============================================
  if (problemIsPending) return <div>로딩중</div>;
  if (!problemData) return <div>데이터가 존재하지 않습니다.</div>;

  // =============================================
  // 왼쪽 패널: 문제 설명만
  // =============================================
  const leftPanel = (
    <div className="h-full w-full overflow-y-auto p-6">
      <ProblemSolvingDescription description={problemData.description} />
      {/* 과제 테스트는 테스트 케이스가 숨겨져 있음 */}
      <div className="mt-6 p-4 bg-yellow-50 border border-yellow-200 rounded-lg" data-tour="test-cases">
        <p className="text-sm text-yellow-800">
          ⚠️ 이 문제는 테스트 케이스가 숨겨져 있습니다. 제출 후 통과한 테스트 개수만 확인할 수 있습니다.
        </p>
      </div>
    </div>
  );

  // =============================================
  // 오른쪽 패널: 파일 트리 + 에디터
  // =============================================
  const rightPanel = (
    <div className="h-full flex">
      {/* 파일 트리 - 애니메이션 적용 */}
      <div
        className={`flex-shrink-0 transition-all duration-300 ease-in-out overflow-hidden ${
          isFileTreeCollapsed ? "w-0 opacity-0" : "w-64 opacity-100"
        }`}
        data-tour="file-tree"
      >
        <FileTreePanel
          fileTree={fileTree}
          currentFilePath={currentFilePath}
          onFileSelect={handleFileSelect}
          onToggleCollapse={() => setIsFileTreeCollapsed(true)}
        />
      </div>

      {/* 코드 에디터 */}
      <div className="flex-1 relative" data-tour="code-editor">
        {/* 파일 트리가 접혔을 때 펼치기 버튼 표시 */}
        <button
          onClick={() => setIsFileTreeCollapsed(!isFileTreeCollapsed)}
          className={`absolute top-2 left-2 z-10 p-2 bg-muted hover:bg-accent rounded-md border border-border shadow-sm transition-all duration-200 ${
            isFileTreeCollapsed ? "opacity-100" : "opacity-0 pointer-events-none"
          }`}
          aria-label="파일 트리 펼치기"
        >
          <ChevronRight className="w-4 h-4" />
        </button>
        <CodeEditor
          variant="assignment"
          code={currentFile?.content || ""}
          language={problemData.language}
          height="100%"
          onCodeChange={handleCodeChange}
        />
      </div>
    </div>
  );

  // 제출 기록 패널
  const submissionsPanel = (
    <div className="h-full overflow-auto p-4">
      <h2 className="text-xl font-bold mb-4">제출 기록</h2>
      <AssignmentSubmissions
        submissionType="mine"
        problemType="assignment"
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

      {/* 결과 모달 */}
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
