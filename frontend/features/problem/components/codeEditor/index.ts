/**
 * CodeEditor 모듈 exports
 */

// 메인 컴포넌트
export { CodeEditor } from "./CodeEditor";
export { FileTreePanel } from "./FileTreePanel";

// 타입 exports
export type {
  Review,
  ReviewStatus,
  ReviewMode,
  RestrictedArea,
  EditorVariant,
  CodeEditorProps,
  FileNode,
} from "./types";

// Variant 설정 (필요시 사용)
export { VARIANT_CONFIGS, VARIANT_DESCRIPTIONS } from "./variants";

// 유틸리티 함수
export {
  removeProjectPrefix,
  buildFileTree,
  getFileName,
  getDirectoryPath,
} from "./utils/filePathUtils";
