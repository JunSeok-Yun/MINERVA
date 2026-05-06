"use client";

import { useState } from "react";
import CustomMonacoEditor from "../CodeReview/CustomMonacoEditor";
import IntentQuestionCard from "./IntentQuestionCard";
import { Highlight } from "../shared/types";

interface IntentQuestionUIProps {
  code: string;
  setCode: (code: string) => void;
  language: string;
  highlights: Highlight[];
  onHighlightsChange: (highlights: Highlight[]) => void;
}

/**
 * Intent Question UI Component
 * Shared component for both exam mode and practice mode
 * Uses "question|||answer" format in highlight.comment
 */
export default function IntentQuestionUI({
  code,
  setCode,
  language,
  highlights,
  onHighlightsChange,
}: IntentQuestionUIProps) {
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

  // INTENT 전용: 질문/정답을 "|||"로 구분하여 저장
  const updateIntentQuestion = (id: string, question: string) => {
    onHighlightsChange(
      highlights.map((h) => {
        if (h.id === id) {
          const [, answer] = (h.comment || "|||").split("|||");
          return { ...h, comment: `${question}|||${answer}` };
        }
        return h;
      })
    );
  };

  const updateIntentAnswer = (id: string, answer: string) => {
    onHighlightsChange(
      highlights.map((h) => {
        if (h.id === id) {
          const [question] = (h.comment || "|||").split("|||");
          return { ...h, comment: `${question}|||${answer}` };
        }
        return h;
      })
    );
  };

  return (
    <div className="grid grid-cols-2 gap-6">
      {/* 왼쪽: 코드 에디터 */}
      <div className="flex flex-col">
        <h3 className="text-sm font-medium text-gray-700 mb-2">코드</h3>
        <CustomMonacoEditor
          code={code}
          setCode={setCode}
          language={language}
          highlights={highlights}
          onAddHighlight={addHighlight}
          onSelectHighlight={() => {}} // INTENT에서는 Zone Widget 사용 안 함
          selectedHighlight={null}
          onUpdateHighlight={updateHighlight}
          onDeleteHighlight={deleteHighlight}
        />
      </div>

      {/* 오른쪽: 질문-답안 카드 목록 */}
      <div className="flex flex-col">
        <div className="flex items-center justify-between mb-2">
          <h3 className="text-sm font-medium text-gray-700">
            질문 목록 ({highlights.length})
          </h3>
        </div>
        <div className="space-y-4 overflow-y-auto" style={{ maxHeight: "600px" }}>
          {highlights.length === 0 ? (
            <div className="text-center py-12 text-gray-500 text-sm border border-dashed border-gray-300 rounded-lg">
              <p>코드를 드래그하여 질문을 추가하세요</p>
            </div>
          ) : (
            highlights.map((h, index) => (
              <IntentQuestionCard
                key={h.id}
                highlight={h}
                index={index}
                onUpdateQuestion={updateIntentQuestion}
                onUpdateAnswer={updateIntentAnswer}
                onDelete={deleteHighlight}
              />
            ))
          )}
        </div>
      </div>
    </div>
  );
}
