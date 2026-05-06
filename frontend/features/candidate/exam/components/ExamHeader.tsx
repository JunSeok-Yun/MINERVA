"use client";

import React, { useState, useMemo } from 'react';
import { useRouter } from 'next/navigation';
import { useCountdown } from '@/features/candidate/hooks';
import { useNetworkStatus } from '@/features/candidate/hooks';
import { ExamFinishModal } from '@/features/candidate/dashboard/components/ExamFinishModal';
import { Wifi, WifiOff, Clock } from 'lucide-react';

interface ExamHeaderProps {
  examTitle: string;
  examStartTime: Date;
  examEndTime: Date;
  totalProblems: number;
  onTimeUp?: () => void;
}

export default function ExamHeader({
  examTitle,
  examStartTime,
  examEndTime,
  totalProblems,
  onTimeUp,
}: ExamHeaderProps) {
  const router = useRouter();
  const [isFinishModalOpen, setIsFinishModalOpen] = useState(false);

  const memoizedEndTime = useMemo(() => examEndTime, [examEndTime]);

  const { timeRemaining } = useCountdown({
    targetTime: memoizedEndTime,
    onComplete: onTimeUp,
  });

  const networkStatus = useNetworkStatus();

  const formatTime = (date: Date) => {
    return date.toLocaleTimeString('ko-KR', {
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const formatTimeRemaining = () => {
    const { hours, minutes, seconds } = timeRemaining;
    return `${String(hours).padStart(2, '0')}:${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
  };

  const isTimeWarning = timeRemaining.total > 0 && timeRemaining.total < 10 * 60 * 1000; // 10분 미만
  const isTimeCritical = timeRemaining.total > 0 && timeRemaining.total < 5 * 60 * 1000; // 5분 미만

  const handleFinishExam = () => {
    // TODO: submitExam API 호출
    // 시험 종료 후 대시보드로 이동
    router.push('/auth/candidate');
  };

  return (
    <header className="bg-white border-b shadow-sm sticky top-0 z-20">
      <div className="px-6 py-3">
        {/* 1행: 메타 정보 */}
        <div className="flex items-center justify-between mb-2">
          <div className="flex items-center gap-4">
            <h1 className="text-lg font-semibold text-gray-800">{examTitle}</h1>
            <span className="text-sm text-gray-500">총 {totalProblems}문제</span>
            <span className="text-sm text-gray-500">
              <Clock className="w-3 h-3 inline mr-1" />
              종료: {formatTime(examEndTime)}
            </span>
          </div>
        </div>

        {/* 2행: 중요 정보 */}
        <div className="flex items-center justify-between">
          {/* 좌측: 네트워크 상태 */}
          <div className="flex items-center gap-2">
            {networkStatus.isOnline ? (
              <div className="flex items-center gap-1.5 text-green-600">
                <Wifi className="w-4 h-4" />
                <span className="text-xs font-medium">온라인</span>
              </div>
            ) : (
              <div className="flex items-center gap-1.5 text-red-600 animate-pulse">
                <WifiOff className="w-4 h-4" />
                <span className="text-xs font-medium">오프라인</span>
              </div>
            )}
          </div>

          {/* 중앙: 남은 시간 */}
          <div className="flex items-center gap-3">
            <span className="text-sm text-gray-600 font-medium">남은 시간</span>
            <div
              className={`text-3xl font-bold font-mono px-4 py-1.5 rounded-lg ${
                isTimeCritical
                  ? 'text-white bg-red-600 animate-pulse'
                  : isTimeWarning
                  ? 'text-white bg-orange-500'
                  : 'text-slate-700 bg-slate-100'
              }`}
            >
              {formatTimeRemaining()}
            </div>
          </div>

          {/* 우측: 종료 버튼 */}
          <button
            onClick={() => setIsFinishModalOpen(true)}
            className="
              px-6 py-2
              bg-red-600 text-white
              rounded-lg
              text-sm font-medium
              hover:bg-red-700
              transition-colors
              shadow-sm hover:shadow-md
            "
          >
            시험 종료
          </button>
        </div>
      </div>

      {/* 시험 종료 확인 모달 */}
      <ExamFinishModal
        isOpen={isFinishModalOpen}
        onClose={() => setIsFinishModalOpen(false)}
        onFinish={handleFinishExam}
        totalProblems={totalProblems}
      />
    </header>
  );
}
