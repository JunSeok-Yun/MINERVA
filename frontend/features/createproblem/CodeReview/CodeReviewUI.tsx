"use client";

import { useState } from "react";
import CustomMonacoEditor from "./CustomMonacoEditor";
import { Highlight } from "../shared/types";

interface CodeReviewUIProps {
  code: string;
  setCode: (code: string) => void;
  language: string;
  highlights: Highlight[];
  onHighlightsChange: (highlights: Highlight[]) => void;
}

/**
 * Code Review UI Component
 * Shared component for both exam mode and practice mode
 * Uses inline comment zones (GitHub-style)
 */
export default function CodeReviewUI({
  code,
  setCode,
  language,
  highlights,
  onHighlightsChange,
}: CodeReviewUIProps) {
  const [selectedHighlight, setSelectedHighlight] = useState<Highlight | null>(null);

  const addHighlight = (newHighlight: Highlight) => {
    onHighlightsChange([...highlights, newHighlight]);
  };

  const updateHighlight = (id: string, updates: Partial<Highlight>) => {
    onHighlightsChange(
      highlights.map((h) => (h.id === id ? { ...h, ...updates } : h))
    );
  };

  const deleteHighlight = (id: string) => {
    onHighlightsChange(highlights.filter((h) => h.id !== id));
    if (selectedHighlight?.id === id) {
      setSelectedHighlight(null);
    }
  };

  return (
    <div className="space-y-4">
      <CustomMonacoEditor
        code={code}
        setCode={setCode}
        language={language}
        highlights={highlights}
        onAddHighlight={addHighlight}
        onSelectHighlight={setSelectedHighlight}
        selectedHighlight={selectedHighlight}
        onUpdateHighlight={updateHighlight}
        onDeleteHighlight={deleteHighlight}
      />

      {/* 하이라이트 목록 */}
      <div>
        <h3 className="text-sm font-medium text-gray-700 mb-2">
          리뷰 목록 ({highlights.length})
        </h3>
        <div className="space-y-2">
          {highlights.map((h) => (
            <div
              key={h.id}
              className={`p-3 border rounded-lg cursor-pointer transition-colors ${
                selectedHighlight?.id === h.id
                  ? "bg-blue-50 border-blue-300"
                  : "bg-gray-50 border-gray-200 hover:bg-gray-100"
              }`}
              onClick={() => setSelectedHighlight(h)}
            >
              <div className="flex items-start justify-between">
                <div className="flex-1">
                  <div className="text-xs text-gray-500 mb-1">
                    Line {h.start.line}-{h.end.line}
                  </div>
                  <div className="text-sm text-gray-800">{h.comment || "코멘트 없음"}</div>
                </div>
                <button
                  onClick={(e) => {
                    e.stopPropagation();
                    deleteHighlight(h.id);
                  }}
                  className="text-red-600 hover:text-red-800 ml-2"
                >
                  삭제
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
