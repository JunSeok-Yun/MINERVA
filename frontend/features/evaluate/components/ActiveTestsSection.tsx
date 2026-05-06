"use client";

import { Test } from "@/features/evaluate/types/evaluateTypes";
import TestCard from "@/features/evaluate/components/TestCard";

interface ActiveTestsSectionProps {
  tests: Test[];
  isLoading: boolean;
  onTestClick: (testId: string) => void;
}

export default function ActiveTestsSection({ tests, isLoading, onTestClick }: ActiveTestsSectionProps) {
  return (
    <section>
      {isLoading ? (
        <div className="flex justify-center items-center h-48 bg-white rounded-xl shadow-sm">
          <p className="text-gray-500">로딩 중...</p>
        </div>
      ) : tests.length === 0 ? (
        <div className="bg-white rounded-xl shadow-sm p-8 text-center">
          <div className="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center mx-auto mb-4">
            <svg
              className="w-8 h-8 text-blue-600"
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
          <p className="text-gray-500">대기 중이거나 진행중인 시험이 없습니다.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {tests.map((test) => (
            <TestCard key={test.id} test={test} onClick={onTestClick} />
          ))}
        </div>
      )}
    </section>
  );
}
