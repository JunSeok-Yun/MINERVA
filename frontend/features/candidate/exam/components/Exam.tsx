"use client";

import React, { useState, useCallback, useEffect } from 'react';
import ExamHeader from './ExamHeader';
import ExamNavigation from './ExamNavigation';
import { ProblemSolving } from '@/features/problem/problemSolving/components/ProblemSolving';
import type { GetExamResponse } from '../api/examProblemApiTypes';
import type { ProblemType } from '@/features/problem/types/problemTypes';
import { convertProblemTypeserverToClient } from '@/lib/convertProblemType';
import { parseUTCtoDate } from '@/lib/utils';
import { GetExamProblemSubmissionStatus } from '../api/examSubmissionApi';
import type { GetExamProblemSubmissionStatusResponse } from '../api/examSubmissionApiTypes';

interface ExamProps {
  examData: GetExamResponse;
}

export default function Exam({ examData }: ExamProps) {
  const [currentProblemId, setCurrentProblemId] = useState<string>(
    examData.problems[0]?.problemId || ""
  );

  // 문제별 제출 상태 관리 (Map<problemId, 제출상태>)
  const [submissionStatuses, setSubmissionStatuses] = useState<Map<string, GetExamProblemSubmissionStatusResponse>>(
    new Map()
  );

  // 제출 상태 업데이트 함수
  const updateSubmissionStatus = useCallback(async (problemId: string) => {
    try {
      const status = await GetExamProblemSubmissionStatus(examData.examId, Number(problemId));
      setSubmissionStatuses(prev => new Map(prev).set(problemId, status));
    } catch (error) {
      console.error('Failed to fetch submission status:', error);
    }
  }, [examData.examId]);

  // 현재 문제가 변경될 때마다 해당 문제의 제출 상태 업데이트
  useEffect(() => {
    if (currentProblemId) {
      updateSubmissionStatus(currentProblemId);
    }
  }, [currentProblemId, updateSubmissionStatus]);

  // 현재 문제 찾기
  const currentProblem = examData.problems.find(p => p.problemId === currentProblemId);

  // 시험 종료
  const handleTimeUp = () => {
    alert('시험 시간이 종료되었습니다. 자동으로 제출됩니다.');
    // TODO: 자동 제출 로직
  };

  // UTC 시간을 Date 객체로 변환
  const examStartTime = parseUTCtoDate(examData.startTime);
  const examEndTime = parseUTCtoDate(examData.endTime);

  return (
    <div className="flex h-screen flex-col">
      {/* 헤더 */}
      <ExamHeader
        examTitle={examData.examTitle}
        examStartTime={examStartTime}
        examEndTime={examEndTime}
        totalProblems={examData.problems.length}
        onTimeUp={handleTimeUp}
      />

      <div className="flex flex-1 overflow-hidden">
        {/* 좌측 사이드바 */}
        <aside className="w-48 border-r bg-white overflow-y-auto">
          <ExamNavigation
            problems={examData.problems}
            currentProblemId={currentProblemId}
            onProblemSelect={setCurrentProblemId}
            submissionStatuses={submissionStatuses}
            onSubmissionComplete={updateSubmissionStatus}
          />
        </aside>

        {/* 우측 메인 영역 */}
        <main className="flex-1 overflow-y-auto bg-gray-50">
          {currentProblem && (
            <ProblemSolving
              problemType={convertProblemTypeserverToClient(currentProblem.problemType)}
              problemId={currentProblem.problemId}
            />
          )}
        </main>
      </div>
    </div>
  );
}
