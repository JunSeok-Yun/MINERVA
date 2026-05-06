"use client";

import { useRouter } from "next/navigation";

interface DraftTest {
  id: string;
  testName: string;
  startTime: string;
  endTime: string;
  questions: any[];
  lastSaved: string;
}

interface DraftTestsSectionProps {
  draftTests: DraftTest[];
  onDeleteDraft: (id: string) => void;
}

export default function DraftTestsSection({ draftTests, onDeleteDraft }: DraftTestsSectionProps) {
  const router = useRouter();

  if (draftTests.length === 0) {
    return (
      <section>
        <div className="bg-white rounded-xl shadow-sm p-8 text-center">
          <div className="w-16 h-16 bg-yellow-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <svg
              className="w-8 h-8 text-yellow-600"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
              />
            </svg>
          </div>
          <p className="text-gray-500">임시저장된 시험이 없습니다.</p>
        </div>
      </section>
    );
  }

  return (
    <section>
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {draftTests.map((draft) => (
          <div
            key={draft.id}
            className="bg-yellow-50 border-2 border-yellow-200 rounded-xl shadow-sm p-4 hover:shadow-md transition-shadow"
          >
            <div className="flex items-start justify-between mb-2">
              <h3 className="text-lg font-semibold text-gray-900">
                {draft.testName || "제목 없음"}
              </h3>
              <span className="text-xs bg-yellow-200 text-yellow-800 px-2 py-1 rounded-full font-semibold">
                임시저장
              </span>
            </div>
            <div className="text-sm text-gray-600 space-y-1 mb-4">
              <p>문제 수: {draft.questions.length}개</p>
              <p>
                마지막 저장:{" "}
                {new Date(draft.lastSaved).toLocaleString("ko-KR", {
                  year: "numeric",
                  month: "2-digit",
                  day: "2-digit",
                  hour: "2-digit",
                  minute: "2-digit",
                })}
              </p>
            </div>
            <div className="flex space-x-2">
              <button
                onClick={() =>
                  router.push(`/company/dashboard/create?draftId=${draft.id}`)
                }
                className="flex-1 px-3 py-2 bg-yellow-600 hover:bg-yellow-700 text-white text-sm rounded-lg transition-colors"
              >
                이어서 작성
              </button>
              <button
                onClick={() => onDeleteDraft(draft.id)}
                className="px-3 py-2 bg-red-600 hover:bg-red-700 text-white text-sm rounded-lg transition-colors"
              >
                삭제
              </button>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
