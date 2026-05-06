"use client";

import React, { useEffect } from 'react';
import type { GetExamItem } from '../api/examProblemApiTypes';
import { Check, Bug, FileCode, ShieldAlert, Brain, LucideIcon, X } from 'lucide-react';
import { convertProblemTypeserverToClient } from '@/lib/convertProblemType';
import type { ProblemType } from '@/features/problem/types/problemTypes';
import type { GetExamProblemSubmissionStatusResponse } from '../api/examSubmissionApiTypes';
import { useExamSubmissionStore } from '../stores/useExamSubmissionStore';
import { useExamId } from '../utils/examMode';

interface ExamNavigationProps {
  problems: GetExamItem[];
  currentProblemId: string;
  onProblemSelect: (problemId: string) => void;
  submissionStatuses: Map<string, GetExamProblemSubmissionStatusResponse>;
  onSubmissionComplete: (problemId: string) => Promise<void>;
}

// 문제 타입별 아이콘 매핑
const PROBLEM_TYPE_ICONS: Record<ProblemType, LucideIcon> = {
  debugging: Bug,
  assignment: FileCode,
  'review-weakness': ShieldAlert,
  'review-intent': Brain,
};

// 문제 타입별 라벨
const PROBLEM_TYPE_LABELS: Record<ProblemType, string> = {
  debugging: '디버깅',
  assignment: '과제',
  'review-weakness': '리뷰',
  'review-intent': '의도',
};

// 문제 타입별 색상
const PROBLEM_TYPE_COLORS: Record<ProblemType, string> = {
  debugging: 'text-red-500',
  assignment: 'text-blue-500',
  'review-weakness': 'text-amber-500',
  'review-intent': 'text-purple-500',
};

export default function ExamNavigation({
  problems,
  currentProblemId,
  onProblemSelect,
  submissionStatuses,
  onSubmissionComplete,
}: ExamNavigationProps) {
  const examId = useExamId();
  const checkIsSubmitted = useExamSubmissionStore((state) => state.isSubmitted);

  // 컴포넌트 마운트 시 모든 문제의 제출 상태 조회
  useEffect(() => {
    problems.forEach(problem => {
      onSubmissionComplete(problem.problemId);
    });
  }, [problems, onSubmissionComplete]);

  return (
    <div className="h-full flex flex-col">
      {/* 헤더 */}
      <div className="px-4 py-3 border-b bg-gray-50">
        <h2 className="text-sm font-semibold text-gray-700">문제 목록</h2>
      </div>

      {/* 문제 그리드 */}
      <div className="flex-1 overflow-y-auto p-4">
        <div className="grid grid-cols-3 gap-3">
          {problems.map((problem, index) => {
            const isActive = problem.problemId === currentProblemId;

            // 제출 상태 가져오기 (API 상태 + 로컬 스토어 상태)
            const submissionStatus = submissionStatuses.get(problem.problemId);
            const isSubmittedFromAPI = submissionStatus?.submitted || false;
            const isSubmittedFromStore = examId ? checkIsSubmitted(examId, problem.problemId) : false;
            const isSubmitted = isSubmittedFromAPI || isSubmittedFromStore; // 둘 중 하나라도 true면 제출된 것
            const isPassed = submissionStatus?.passed; // null, true, false

            // 문제 타입 변환 및 아이콘 가져오기
            const problemType = convertProblemTypeserverToClient(problem.problemType);
            const Icon = PROBLEM_TYPE_ICONS[problemType];
            const typeLabel = PROBLEM_TYPE_LABELS[problemType];
            const iconColor = PROBLEM_TYPE_COLORS[problemType];

            // 배경색 결정
            let bgClass = 'bg-gray-50 text-gray-700 border-2 border-gray-200 hover:bg-gray-100';
            if (isActive) {
              bgClass = 'bg-slate-700 text-white shadow-lg scale-105';
            } else if (isSubmitted) {
              if (isPassed === true) {
                // ASSIGNMENT, DEBUG 통과
                bgClass = 'bg-green-50 text-green-700 border-2 border-green-200 hover:bg-green-100';
              } else if (isPassed === false) {
                // ASSIGNMENT, DEBUG 실패
                bgClass = 'bg-red-50 text-red-700 border-2 border-red-200 hover:bg-red-100';
              } else {
                // CODE_REVIEW, INTENT (passed === null) - 제출만 완료
                bgClass = 'bg-blue-50 text-blue-700 border-2 border-blue-200 hover:bg-blue-100';
              }
            }

            return (
              <button
                key={problem.problemId}
                onClick={() => onProblemSelect(problem.problemId)}
                title={`${index + 1}번 - ${typeLabel} 테스트`}
                className={`
                  relative
                  aspect-square
                  rounded-lg
                  flex items-center justify-center
                  text-lg font-semibold
                  transition-all
                  ${bgClass}
                `}
              >
                {/* 우측 상단 아이콘 - 경계에 걸치도록 */}
                {Icon && (
                  <Icon
                    className={`absolute -top-1.5 -right-1.5 w-5 h-5 ${iconColor}`}
                  />
                )}

                {/* 문제 번호 - 중앙 */}
                <span>{index + 1}</span>

                {/* 제출 완료 배지 */}
                {isSubmitted && !isActive && (
                  <div className={`absolute -bottom-1 -right-1 rounded-full p-0.5 ${
                    isPassed === true
                      ? 'bg-green-500'
                      : isPassed === false
                      ? 'bg-red-500'
                      : 'bg-blue-500'
                  }`}>
                    {isPassed === true ? (
                      <Check className="w-3 h-3 text-white" />
                    ) : isPassed === false ? (
                      <X className="w-3 h-3 text-white" />
                    ) : (
                      <Check className="w-3 h-3 text-white" />
                    )}
                  </div>
                )}
              </button>
            );
          })}
        </div>

        {/* 범례 */}
        <div className="mt-6 pt-4 border-t space-y-3">
          <div className="text-xs font-semibold text-gray-700 mb-2">범례</div>

          {/* 상태 */}
          <div className="space-y-2">
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <div className="w-4 h-4 rounded bg-slate-700"></div>
              <span>현재 문제</span>
            </div>
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <div className="w-4 h-4 rounded bg-green-50 border-2 border-green-200 relative">
                <Check className="w-2 h-2 text-green-600 absolute -top-0.5 -right-0.5" />
              </div>
              <span>통과</span>
            </div>
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <div className="w-4 h-4 rounded bg-red-50 border-2 border-red-200 relative">
                <X className="w-2 h-2 text-red-600 absolute -top-0.5 -right-0.5" />
              </div>
              <span>실패</span>
            </div>
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <div className="w-4 h-4 rounded bg-blue-50 border-2 border-blue-200 relative">
                <Check className="w-2 h-2 text-blue-600 absolute -top-0.5 -right-0.5" />
              </div>
              <span>제출 완료</span>
            </div>
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <div className="w-4 h-4 rounded bg-gray-50 border-2 border-gray-200"></div>
              <span>미제출</span>
            </div>
          </div>

          {/* 문제 타입 */}
          <div className="pt-2 border-t space-y-2">
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <Bug className="w-4 h-4 text-red-500" />
              <span>디버깅</span>
            </div>
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <FileCode className="w-4 h-4 text-blue-500" />
              <span>과제</span>
            </div>
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <ShieldAlert className="w-4 h-4 text-amber-500" />
              <span>리뷰</span>
            </div>
            <div className="flex items-center gap-2 text-xs text-gray-600">
              <Brain className="w-4 h-4 text-purple-500" />
              <span>의도</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
