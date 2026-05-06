/**
 * Glyph Margin 버튼 관리 훅
 *
 * - 자유 모드: 마우스를 따라 이동하는 호버 버튼
 * - 제한 모드: 각 제한 영역의 시작 라인에 고정 버튼
 */

import { useState, useEffect, useMemo } from "react";
import type * as monaco from "monaco-editor";
import { ReviewMode, RestrictedArea } from "../types";
import { isLineInRestrictedArea } from "../utils";

// 빈 배열을 컴포넌트 외부 상수로 정의 (참조 안정성)
const EMPTY_ARRAY: number[] = [];

interface UseGlyphMarginButtonProps {
  editor: monaco.editor.IStandaloneCodeEditor | null;
  reviewMode: ReviewMode;
  restrictedAreas?: RestrictedArea[];
}

interface UseGlyphMarginButtonReturn {
  /** 현재 hover 중인 라인 (자유 모드) */
  hoveredLine: number | null;
  /** 고정 버튼을 표시할 라인들 (제한 모드) */
  fixedButtonLines: number[];
}

export function useGlyphMarginButton({
  editor,
  reviewMode,
  restrictedAreas = EMPTY_ARRAY as unknown as RestrictedArea[],  // 상수 사용
}: UseGlyphMarginButtonProps): UseGlyphMarginButtonReturn {
  const [hoveredLine, setHoveredLine] = useState<number | null>(null);
  const [fixedButtonLines, setFixedButtonLines] = useState<number[]>(EMPTY_ARRAY);

  // useMemo로 라인 배열 계산 (restrictedAreas 내용이 바뀔 때만)
  const calculatedLines = useMemo(() => {
    if (reviewMode === "restricted" && restrictedAreas.length > 0) {
      return restrictedAreas.map((area) => area.startLine);
    }
    return EMPTY_ARRAY;
  }, [reviewMode, restrictedAreas]);

  // calculatedLines가 바뀔 때만 state 업데이트
  useEffect(() => {
    setFixedButtonLines(calculatedLines);
  }, [calculatedLines]);

  // 자유 모드: 마우스 움직임 추적
  useEffect(() => {
    if (!editor || reviewMode !== "free") {
      setHoveredLine(null);
      return;
    }

    // Monaco의 전역 인스턴스 가져오기
    const monacoInstance = (window as any).monaco;
    if (!monacoInstance) return;

    // 마우스 이동 감지
    const moveDisposable = editor.onMouseMove((e) => {
      // Glyph Margin 영역에 hover 중인지 확인
      if (
        e.target.type ===
        monacoInstance.editor.MouseTargetType.GUTTER_GLYPH_MARGIN
      ) {
        const lineNumber = e.target.position?.lineNumber;
        if (lineNumber) {
          setHoveredLine(lineNumber);
        }
      } else {
        setHoveredLine(null);
      }
    });

    // 마우스가 에디터를 벗어나면 호버 해제
    const leaveDisposable = editor.onMouseLeave(() => {
      setHoveredLine(null);
    });

    return () => {
      moveDisposable.dispose();
      leaveDisposable.dispose();
    };
  }, [editor, reviewMode]);

  return {
    hoveredLine,
    fixedButtonLines,
  };
}
