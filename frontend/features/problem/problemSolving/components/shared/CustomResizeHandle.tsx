"use client";

import { PanelResizeHandle } from "react-resizable-panels";
import { GripVertical, GripHorizontal } from "lucide-react";

interface CustomResizeHandleProps {
  /**
   * 리사이즈 방향
   * - "horizontal": 좌우 패널 구분 (세로 핸들, 가로로 드래그)
   * - "vertical": 상하 패널 구분 (가로 핸들, 세로로 드래그)
   */
  direction?: "horizontal" | "vertical";
}

/**
 * 커스텀 리사이즈 핸들
 *
 * react-resizable-panels의 PanelResizeHandle을 시각적으로 개선한 버전
 *
 * 주요 기능:
 * - 중앙에 그립 아이콘 표시 (드래그 가능함을 시각적으로 표현)
 * - 호버 시 배경색 변경 및 아이콘 강조
 * - 방향에 따른 커서 자동 변경 (col-resize / row-resize)
 * - 부드러운 transition 효과
 */
export function CustomResizeHandle({
  direction = "horizontal",
}: CustomResizeHandleProps) {
  const isHorizontal = direction === "horizontal";

  // 방향에 따른 스타일
  const sizeClass = isHorizontal ? "w-4" : "h-2";
  const cursorClass = isHorizontal ? "cursor-col-resize" : "cursor-row-resize";
  const Icon = isHorizontal ? GripVertical : GripHorizontal;
  const iconSize = isHorizontal ? "h-6 w-6" : "h-4 w-4";

  return (
    <PanelResizeHandle
      className={`relative ${sizeClass} bg-border/50 hover:bg-primary/20 transition-all duration-200 group ${cursorClass} flex items-center justify-center`}
    >
      {/* 그립 아이콘 */}
      <div className="absolute inset-0 flex items-center justify-center">
        <Icon
          className={`${iconSize} text-muted-foreground group-hover:text-primary transition-colors duration-200`}
        />
      </div>
    </PanelResizeHandle>
  );
}
