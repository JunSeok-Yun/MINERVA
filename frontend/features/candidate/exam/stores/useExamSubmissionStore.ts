"use client";

import { create } from "zustand";
import { persist } from "zustand/middleware";

interface ExamSubmissionState {
  // 제출된 문제 ID들 (examId를 키로 사용)
  submissions: Record<string, Set<string>>;

  // 제출 추가
  addSubmission: (examId: string, problemId: string) => void;

  // 제출 여부 확인
  isSubmitted: (examId: string, problemId: string) => boolean;

  // 특정 시험의 제출 상태 초기화
  clearExamSubmissions: (examId: string) => void;

  // 모든 제출 상태 초기화
  clearAll: () => void;
}

export const useExamSubmissionStore = create<ExamSubmissionState>()(
  persist(
    (set, get) => ({
      submissions: {},

      addSubmission: (examId, problemId) => {
        set((state) => {
          const examSubmissions = state.submissions[examId] || new Set();
          const newSubmissions = new Set(examSubmissions);
          newSubmissions.add(problemId);

          return {
            submissions: {
              ...state.submissions,
              [examId]: newSubmissions,
            },
          };
        });
      },

      isSubmitted: (examId, problemId) => {
        const state = get();
        const examSubmissions = state.submissions[examId];
        return examSubmissions ? examSubmissions.has(problemId) : false;
      },

      clearExamSubmissions: (examId) => {
        set((state) => {
          const { [examId]: _, ...rest } = state.submissions;
          return { submissions: rest };
        });
      },

      clearAll: () => {
        set({ submissions: {} });
      },
    }),
    {
      name: "exam-submission-storage",
      // Set을 JSON으로 직렬화/역직렬화
      partialize: (state) => ({
        submissions: Object.fromEntries(
          Object.entries(state.submissions).map(([examId, problemIds]) => [
            examId,
            Array.from(problemIds),
          ])
        ),
      }),
      onRehydrateStorage: () => (state) => {
        if (state) {
          // Array를 Set으로 복원
          state.submissions = Object.fromEntries(
            Object.entries(state.submissions).map(([examId, problemIds]) => [
              examId,
              new Set(Array.isArray(problemIds) ? problemIds : Array.from(problemIds)),
            ])
          );
        }
      },
    }
  )
);
