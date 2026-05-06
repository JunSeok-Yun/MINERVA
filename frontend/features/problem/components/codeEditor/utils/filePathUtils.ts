/**
 * 파일 경로 변환 유틸리티
 *
 * 과제 테스트에서 서버로부터 받은 파일 경로를 처리하고
 * 파일 트리 구조로 변환하는 기능 제공
 */

import type { FileItem } from "@/features/problem/problemSolving/api/ProblemSolvingApiTypes";
import type { FileNode } from "../types";

/**
 * 파일 경로에서 "problem-project/" 접두사 제거
 *
 * @param filePath - 원본 파일 경로
 * @returns "problem-project/" 접두사가 제거된 경로
 *
 * @example
 * removeProjectPrefix("problem-project/src/main/java/Solution.java")
 * // → "src/main/java/Solution.java"
 *
 * removeProjectPrefix("src/main/java/Solution.java")
 * // → "src/main/java/Solution.java" (접두사 없으면 그대로 반환)
 */
export function removeProjectPrefix(filePath: string): string {
  return filePath.replace(/^problem-project\//, "");
}

/**
 * 평탄한 파일 목록을 트리 구조로 변환
 *
 * @param files - FileItem 배열 (path, content)
 * @returns FileNode 배열 (트리 구조)
 *
 * @example
 * const files = [
 *   { path: "src/Main.java", content: "..." },
 *   { path: "src/utils/Helper.java", content: "..." },
 *   { path: "test/MainTest.java", content: "..." }
 * ];
 *
 * buildFileTree(files)
 * // →
 * // [
 * //   {
 * //     name: "src",
 * //     path: "src",
 * //     type: "directory",
 * //     children: [
 * //       { name: "Main.java", path: "src/Main.java", type: "file" },
 * //       {
 * //         name: "utils",
 * //         path: "src/utils",
 * //         type: "directory",
 * //         children: [
 * //           { name: "Helper.java", path: "src/utils/Helper.java", type: "file" }
 * //         ]
 * //       }
 * //     ]
 * //   },
 * //   {
 * //     name: "test",
 * //     path: "test",
 * //     type: "directory",
 * //     children: [
 * //       { name: "MainTest.java", path: "test/MainTest.java", type: "file" }
 * //     ]
 * //   }
 * // ]
 */
export function buildFileTree(files: FileItem[]): FileNode[] {
  const root: FileNode[] = [];

  files.forEach((file) => {
    const parts = file.path.split("/");
    let currentLevel = root;

    parts.forEach((part, index) => {
      const isFile = index === parts.length - 1;
      const path = parts.slice(0, index + 1).join("/");

      // 현재 레벨에서 같은 이름의 노드 찾기
      let node = currentLevel.find((n) => n.name === part);

      if (!node) {
        // 노드가 없으면 새로 생성
        node = {
          name: part,
          path: path,
          type: isFile ? "file" : "directory",
          children: isFile ? undefined : [],
        };
        currentLevel.push(node);
      }

      // 디렉토리인 경우 하위 레벨로 이동
      if (!isFile && node.children) {
        currentLevel = node.children;
      }
    });
  });

  return root;
}

/**
 * 파일 경로에서 파일명 추출
 *
 * @param filePath - 파일 경로
 * @returns 파일명
 *
 * @example
 * getFileName("src/main/java/Solution.java") // → "Solution.java"
 * getFileName("Main.java") // → "Main.java"
 */
export function getFileName(filePath: string): string {
  const parts = filePath.split("/");
  return parts[parts.length - 1] || "";
}

/**
 * 파일 경로에서 디렉토리 경로 추출
 *
 * @param filePath - 파일 경로
 * @returns 디렉토리 경로 (파일명 제외)
 *
 * @example
 * getDirectoryPath("src/main/java/Solution.java") // → "src/main/java"
 * getDirectoryPath("Main.java") // → ""
 */
export function getDirectoryPath(filePath: string): string {
  const parts = filePath.split("/");
  parts.pop();
  return parts.join("/");
}
