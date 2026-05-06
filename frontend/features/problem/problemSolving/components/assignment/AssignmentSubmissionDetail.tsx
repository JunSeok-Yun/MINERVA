"use client";

import { useState, useMemo } from "react";
import {
  CodeEditor,
  FileTreePanel,
  buildFileTree,
  removeProjectPrefix,
  type FileNode,
} from "@/features/problem/components/codeEditor";
import { useAssignmentSubmissionsDetail } from "../../../problemDetail/hooks/useSubmissions";
import { detectLanguageFromFileName } from "@/lib/languageDetector";

interface AssignmentSubmissionDetailProps {
  submissionId: number | string;
}

/**
 * 과제 테스트 제출 상세 컴포넌트
 *
 * 제출된 코드를 readonly 모드로 표시:
 * - API 응답의 files로부터 파일 트리 생성
 * - FileTreePanel + CodeEditor를 읽기 전용 모드로 렌더링
 */
export function AssignmentSubmissionDetail({
  submissionId,
}: AssignmentSubmissionDetailProps) {
  const { data, isPending, error } = useAssignmentSubmissionsDetail({
    submissionId,
  });

  // 파일 선택 상태
  const [selectedFilePath, setSelectedFilePath] = useState<string | null>(null);

  // API 응답에서 파일 목록 가져오기 (프로젝트 prefix 제거)
  const files = useMemo(() => {
    if (!data?.files) return [];
    return data.files.map((f) => ({
      path: removeProjectPrefix(f.path),
      content: f.content,
    }));
  }, [data]);

  // 현재 선택된 파일 경로 (선택 안됐으면 첫 번째 파일)
  const currentFilePath = selectedFilePath ?? files[0]?.path ?? "";

  // 파일 트리 생성
  const fileTree = useMemo<FileNode[]>(() => {
    if (files.length === 0) return [];
    return buildFileTree(files);
  }, [files]);

  // 현재 파일 찾기
  const currentFile = useMemo(() => {
    return files.find((f) => f.path === currentFilePath);
  }, [files, currentFilePath]);

  // 파일 선택 핸들러
  const handleFileSelect = (path: string) => {
    setSelectedFilePath(path);
  };

  // 로딩, 에러 처리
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
    <div className="h-full flex">
      {/* 파일 트리 */}
      <div className="flex-shrink-0">
        <FileTreePanel
          fileTree={fileTree}
          currentFilePath={currentFilePath}
          onFileSelect={handleFileSelect}
        />
      </div>

      {/* 코드 에디터 (읽기 전용) */}
      <div className="flex-1">
        <CodeEditor
          variant="problem-description"
          code={currentFile?.content || ""}
          language={data.language}
          height="100%"
        />
      </div>
    </div>
  );
}
