/**
 * 드래그 선택 관리 훅
 *
 * Glyph margin 버튼을 클릭하여 드래그하면 범위 선택
 */

import { useState, useEffect, useCallback, useRef } from "react";
import type * as monaco from "monaco-editor";
import { DragState, ReviewMode, RestrictedArea } from "../types";
import { normalizeLineRange, findRestrictedAreaForLine } from "../utils";

interface UseDragSelectionProps {
  editor: monaco.editor.IStandaloneCodeEditor | null;
  hoveredLine: number | null;
  fixedButtonLines: number[];
  reviewMode: ReviewMode;
  restrictedAreas?: RestrictedArea[];
  onDragComplete: (startLine: number, endLine: number) => void;
}

interface UseDragSelectionReturn {
  dragState: DragState;
}

export function useDragSelection({
  editor,
  hoveredLine,
  fixedButtonLines,
  reviewMode,
  restrictedAreas = [],
  onDragComplete,
}: UseDragSelectionProps): UseDragSelectionReturn {
  // useRef: 이벤트 핸들러 내부에서 최신 값 참조 (의존성 배열 재실행 방지)
  const dragStateRef = useRef<DragState>({
    isDragging: false,
    startLine: null,
    endLine: null,
  });

  // useState: UI 업데이트 트리거 (화살표 표시용)
  const [dragState, setDragState] = useState<DragState>({
    isDragging: false,
    startLine: null,
    endLine: null,
  });

  useEffect(() => {
    if (!editor) return;

    const monacoInstance = (window as any).monaco;
    if (!monacoInstance) return;

    // 마우스 다운: 드래그 시작
    const downDisposable = editor.onMouseDown((e) => {
      // Glyph margin 영역 클릭인지 확인
      if (
        e.target.type !==
        monacoInstance.editor.MouseTargetType.GUTTER_GLYPH_MARGIN
      ) {
        return;
      }

      const lineNumber = e.target.position?.lineNumber;
      if (!lineNumber) return;

      // 자유 모드: 호버 버튼이 있는 라인에서 클릭
      if (reviewMode === "free" && lineNumber === hoveredLine) {
        const newState = {
          isDragging: true,
          startLine: lineNumber,
          endLine: lineNumber,
        };
        dragStateRef.current = newState;
        setDragState(newState); // UI 업데이트
        return;
      }

      // 제한 모드: 고정 버튼이 있는 라인에서 클릭
      if (reviewMode === "restricted" && fixedButtonLines.includes(lineNumber)) {
        // 제한 모드에서는 드래그 불가, 해당 영역 전체 선택
        const area = findRestrictedAreaForLine(lineNumber, restrictedAreas);
        if (area) {
          onDragComplete(area.startLine, area.endLine);
        }
        return;
      }
    });

    // 마우스 이동: 드래그 중 범위 업데이트 (자유 모드만)
    const moveDisposable = editor.onMouseMove((e) => {
      if (!dragStateRef.current.isDragging || reviewMode !== "free") return;

      const lineNumber = e.target.position?.lineNumber;
      if (lineNumber && lineNumber !== dragStateRef.current.endLine) {
        dragStateRef.current.endLine = lineNumber;
        // UI 업데이트 (화살표 표시용)
        setDragState({ ...dragStateRef.current });
      }
    });

    // 마우스 업: 드래그 종료
    const upDisposable = editor.onMouseUp(() => {
      const current = dragStateRef.current;

      if (current.isDragging && current.startLine && current.endLine) {
        // 실제 드래그가 발생했을 때만 처리 (startLine !== endLine)
        // 단일 라인 클릭은 useGlyphMarginClick이 처리
        if (current.startLine !== current.endLine) {
          const [start, end] = normalizeLineRange(
            current.startLine,
            current.endLine
          );
          onDragComplete(start, end);
        }

        // 드래그 상태 초기화
        const resetState = {
          isDragging: false,
          startLine: null,
          endLine: null,
        };
        dragStateRef.current = resetState;
        setDragState(resetState); // UI 업데이트
      }
    });

    return () => {
      downDisposable.dispose();
      moveDisposable.dispose();
      upDisposable.dispose();
    };
  }, [
    editor,
    hoveredLine,
    fixedButtonLines,
    reviewMode,
    restrictedAreas,
    onDragComplete,
  ]);

  return {
    dragState,
  };
}
