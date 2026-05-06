"use client";

import { useState, useMemo, useCallback } from "react";
import {
  CodeEditor,
  FileTreePanel,
  buildFileTree,
  removeProjectPrefix,
  type FileNode,
} from "@/features/problem/components/codeEditor";
import { fileStructure, TestCasesItem } from "../../../api/DetailDescription/DetailDescriptionApiTypes";
import { Language } from "@/features/problem/types/problemTypes";
import { MarkdownRenderer } from "@/components/ui/markdown-renderer";
import { TestCaseCard } from "@/features/problem/components/ui/TestCaseCard";

interface DebuggingDetailDescriptionProps {
  description: string;
  fileStructures: fileStructure[];
  language: Language;
  testCases: TestCasesItem[]
  timeoutMs: number
  memoryLimitMb: number
}

/**
 * 디버깅 테스트 문제 설명 컴포넌트
 *
 * ## 기능
 * - 다중 파일 표시 (read-only)
 * - 파일 트리 네비게이션
 * - 파일 선택 시 에디터 내용 전환
 */
export function DebuggingDetailDescription({
  description,
  fileStructures,
  language,
  testCases,
  timeoutMs,
  memoryLimitMb,
}: DebuggingDetailDescriptionProps) {
  // 파일 선택 상태
  const [selectedFilePath, setSelectedFilePath] = useState<string | null>(null);

  // 파일 목록 변환 (경로 접두사 제거)
  const files = useMemo(() => {
    return fileStructures.map((f) => ({
      path: removeProjectPrefix(f.filePath),
      content: f.content,
    }));
  }, [fileStructures]);

  // 파일 트리 생성
  const fileTree = useMemo<FileNode[]>(() => {
    if (files.length === 0) return [];
    return buildFileTree(files);
  }, [files]);

  // 현재 선택된 파일 경로 (사용자 선택 or 첫 번째 파일)
  const currentFilePath = selectedFilePath ?? files[0]?.path ?? "";

  // 현재 파일 찾기
  const currentFile = useMemo(() => {
    return files.find((f) => f.path === currentFilePath);
  }, [files, currentFilePath]);

  // 파일 선택 핸들러
  const handleFileSelect = useCallback((path: string) => {
    setSelectedFilePath(path);
  }, []);

  return (
    <div className="space-y-8">
      {/* 문제 설명 제목 */}
      <h2 className="text-2xl font-bold text-foreground">문제</h2>

      {/* 설명 텍스트 - Markdown 렌더링 */}
      <MarkdownRenderer content={description} />

      {/* 테스트 케이스 목록 */}
      <div>
        <h2 className="text-2xl font-bold text-foreground mb-4">테스트 케이스</h2>
        <div className="grid grid-cols-2 gap-4">
          {testCases.map((testCase) => (
            <TestCaseCard
              key={testCase.testCaseNumber}
              testCaseNumber={testCase.testCaseNumber}
              inputData={testCase.inputData}
              outputData={testCase.outputData}
            />
          ))}
        </div>
      </div>

      {/* 코드 섹션 */}
      <div>
        <h2 className="text-2xl font-bold text-foreground mb-4">코드</h2>

        {/* 파일 트리 + 에디터 */}
        <div className="flex border rounded-lg overflow-hidden" style={{ height: "500px" }}>
          {/* 파일 트리 패널 */}
          <div className="flex-shrink-0">
            <FileTreePanel
              fileTree={fileTree}
              currentFilePath={currentFilePath}
              onFileSelect={handleFileSelect}
            />
          </div>

          {/* 에디터 */}
          <div className="flex-1">
            <CodeEditor
              variant="problem-description"
              code={currentFile?.content || ""}
              language={language}
              height="100%"
            />
          </div>
        </div>
      </div>
    </div>
  );
}
