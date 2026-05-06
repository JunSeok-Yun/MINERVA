"use client";

import { Highlight } from "../shared/types";

interface IntentQuestionCardProps {
  highlight: Highlight;
  index: number;
  onUpdateQuestion: (id: string, question: string) => void;
  onUpdateAnswer: (id: string, answer: string) => void;
  onDelete: (id: string) => void;
}

export default function IntentQuestionCard({
  highlight,
  index,
  onUpdateQuestion,
  onUpdateAnswer,
  onDelete,
}: IntentQuestionCardProps) {
  // highlight.comment는 "질문|||정답" 형식으로 저장
  const [question, answer] = (highlight.comment || "|||").split("|||");

  return (
    <div className="border border-gray-300 rounded-lg p-4 bg-gray-50">
      {/* 헤더 */}
      <div className="flex items-center justify-between mb-3">
        <div>
          <div className="text-sm font-semibold text-gray-700">질문 {index + 1}</div>
          <div className="text-xs text-gray-500">
            Line {highlight.start.line}
            {highlight.end.line !== highlight.start.line && `-${highlight.end.line}`}
          </div>
        </div>
        <button
          onClick={() => onDelete(highlight.id)}
          className="text-red-600 hover:text-red-800 text-sm font-medium"
        >
          삭제
        </button>
      </div>

      {/* 질문 입력 */}
      <div className="mb-3">
        <label className="block text-xs font-medium text-gray-700 mb-1">질문</label>
        <textarea
          value={question}
          onChange={(e) => onUpdateQuestion(highlight.id, e.target.value)}
          placeholder="이 코드의 의도를 설명하는 질문을 입력하세요..."
          className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 focus:border-transparent resize-none"
          rows={2}
        />
      </div>

      {/* 정답 입력 */}
      <div>
        <label className="block text-xs font-medium text-gray-700 mb-1">모범 답안</label>
        <textarea
          value={answer}
          onChange={(e) => onUpdateAnswer(highlight.id, e.target.value)}
          placeholder="이 질문에 대한 모범 답안을 입력하세요..."
          className="w-full px-3 py-2 bg-blue-50 border border-blue-200 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 focus:border-transparent resize-none"
          rows={3}
        />
      </div>
    </div>
  );
}
