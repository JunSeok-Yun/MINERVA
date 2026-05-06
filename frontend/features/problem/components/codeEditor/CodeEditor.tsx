/**
 * CodeEditor - Variant 라우터
 *
 * Variant 패턴을 사용하여 문제 타입별 사전 설정 제공
 */

"use client";

import React from "react";
import { CodeEditorProps } from "./types";
import { getVariantConfig } from "./variants";
import { CodeEditorImpl } from "./CodeEditorImpl";

export function CodeEditor(props: CodeEditorProps) {
  // Custom variant: props를 그대로 전달
  if (props.variant === "custom") {
    return <CodeEditorImpl {...props} />;
  }

  // 사전 정의된 variant: 설정 병합
  const variantConfig = getVariantConfig(props.variant);

  // Variant 설정과 props 병합 (props가 우선순위)
  const mergedProps = {
    ...props,
    editable: props.editable ?? variantConfig.editable,
    reviewEnabled: props.reviewEnabled ?? variantConfig.reviewEnabled,
    reviewMode: props.reviewMode ?? variantConfig.reviewMode,
    showHints: props.showHints ?? variantConfig.showHints,
    showHighlights: props.showHighlights ?? variantConfig.showHighlights,
  };

  return <CodeEditorImpl {...mergedProps} />;
}
