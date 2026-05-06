/**
 * 파일 트리 패널 컴포넌트
 *
 * 과제 테스트에서 다중 파일을 트리 구조로 표시하고
 * 파일 선택 기능을 제공합니다.
 */

"use client";

import React, { useState, useEffect } from "react";
import { ChevronLeft } from "lucide-react";
import type { FileNode } from "./types";

// ============================================
// 유틸리티 함수
// ============================================

/**
 * 파일 경로를 기반으로 펼쳐져야 할 상위 폴더 경로들을 반환
 *
 * @example
 * getInitialExpandedPaths("src/main/java/Solution.java")
 * // Returns: Set(["src", "src/main", "src/main/java"])
 */
function getInitialExpandedPaths(filePath: string): Set<string> {
  if (!filePath) return new Set();

  const parts = filePath.split('/');
  const paths = new Set<string>();

  // 마지막은 파일이므로 제외하고 폴더들만 추가
  for (let i = 0; i < parts.length - 1; i++) {
    const path = parts.slice(0, i + 1).join('/');
    paths.add(path);
  }

  return paths;
}

// ============================================
// Props 인터페이스
// ============================================

export interface FileTreePanelProps {
  /** 파일 트리 데이터 */
  fileTree: FileNode[];
  /** 현재 선택된 파일 경로 */
  currentFilePath: string;
  /** 파일 선택 시 호출되는 콜백 */
  onFileSelect: (path: string) => void;
  /** 접기 버튼 클릭 핸들러 (선택사항) */
  onToggleCollapse?: () => void;
}

interface FileTreeProps {
  nodes: FileNode[];
  onSelect: (path: string) => void;
  currentFilePath: string;
  depth?: number;
}

// ============================================
// 재귀 FileTree 컴포넌트
// ============================================

function FileTree({
  nodes,
  onSelect,
  currentFilePath,
  depth = 0,
}: FileTreeProps) {
  // 초기 상태: currentFilePath 기반으로 필요한 폴더들만 펼침
  const [expanded, setExpanded] = useState<Set<string>>(() => {
    return getInitialExpandedPaths(currentFilePath);
  });

  // currentFilePath가 변경되면 확장 상태도 업데이트
  useEffect(() => {
    const pathsToExpand = getInitialExpandedPaths(currentFilePath);
    setExpanded(prev => {
      const newExpanded = new Set(prev);
      pathsToExpand.forEach(path => newExpanded.add(path));
      return newExpanded;
    });
  }, [currentFilePath]);

  const toggleExpand = (path: string) => {
    const newExpanded = new Set(expanded);
    if (newExpanded.has(path)) {
      newExpanded.delete(path);
    } else {
      newExpanded.add(path);
    }
    setExpanded(newExpanded);
  };

  return (
    <div className="text-sm">
      {nodes.map((node) => (
        <div key={node.path}>
          {/* 파일/폴더 아이템 */}
          <div
            className={`flex items-center gap-1 px-2 py-1 cursor-pointer hover:bg-accent rounded transition-colors ${
              currentFilePath === node.path ? "bg-accent text-accent-foreground" : ""
            }`}
            style={{ paddingLeft: `${depth * 12 + 8}px` }}
            onClick={() => {
              if (node.type === "directory") {
                toggleExpand(node.path);
              } else {
                onSelect(node.path);
              }
            }}
          >
            {/* 아이콘 */}
            <span className="w-4">
              {node.type === "directory"
                ? expanded.has(node.path)
                  ? "📂"
                  : "📁"
                : "📄"}
            </span>
            {/* 이름 */}
            <span>{node.name}</span>
          </div>

          {/* 하위 노드 (폴더가 열려있을 때만) */}
          {node.type === "directory" &&
            expanded.has(node.path) &&
            node.children && (
              <FileTree
                nodes={node.children}
                onSelect={onSelect}
                currentFilePath={currentFilePath}
                depth={depth + 1}
              />
            )}
        </div>
      ))}
    </div>
  );
}

// ============================================
// 메인 FileTreePanel 컴포넌트
// ============================================

export function FileTreePanel({
  fileTree,
  currentFilePath,
  onFileSelect,
  onToggleCollapse,
}: FileTreePanelProps) {
  return (
    <div className="w-64 border border-border rounded-lg bg-background flex flex-col h-full">
      {/* 헤더 */}
      <div className="p-3 border-b border-border bg-muted font-semibold text-sm text-foreground flex items-center justify-between">
        <span>📁 Files</span>
        {onToggleCollapse && (
          <button
            onClick={onToggleCollapse}
            className="p-1 hover:bg-accent rounded transition-colors"
            aria-label="파일 트리 접기"
          >
            <ChevronLeft className="w-4 h-4" />
          </button>
        )}
      </div>

      {/* 파일 트리 */}
      {fileTree.length > 0 ? (
        <div className="p-2 overflow-y-auto flex-1">
          <FileTree
            nodes={fileTree}
            onSelect={onFileSelect}
            currentFilePath={currentFilePath}
          />
        </div>
      ) : (
        <div className="flex-1 flex items-center justify-center p-4 text-center text-sm text-muted-foreground">
          <p>파일이 없습니다.</p>
        </div>
      )}
    </div>
  );
}
