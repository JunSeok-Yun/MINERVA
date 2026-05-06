"use client";

import React, { useEffect, useMemo, useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import TimeDisplay from './TimeDisplay';
import WaitingInfo from './WaitingInfo';
import { useCountdown } from '../hooks';

interface WaitingRoomProps {
  examStartTime: Date;
  examTitle: string;
}

export default function WaitingRoom({ examStartTime, examTitle }: WaitingRoomProps) {
  const router = useRouter();
  
  // 시험 시작 1분 후로 자동 전환 시간 설정
  const autoStartTime = useMemo(() => 
    new Date(examStartTime.getTime() + 60 * 1000),
    [examStartTime]
  );

  // 현재 시간 state
  const [currentTime, setCurrentTime] = useState(new Date());

  // 시험 페이지로 이동하는 콜백
  const handleComplete = useCallback(() => {
    router.push('/auth/candidate/exam');
  }, [router]);

  const { timeRemaining, isComplete } = useCountdown({
    targetTime: autoStartTime,
    onComplete: handleComplete,
  });

  // 현재 시간 업데이트 (1초마다)
  useEffect(() => {
    const timer = setInterval(() => {
      setCurrentTime(new Date());
    }, 1000);

    return () => clearInterval(timer);
  }, []);

  const formatTime = useCallback((date: Date) => {
    return date.toLocaleTimeString('ko-KR', {
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    });
  }, []);

  const formatDate = useCallback((date: Date) => {
    return date.toLocaleDateString('ko-KR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      weekday: 'long',
    });
  }, []);

  return (
    <div className="min-h-screen bg-gradient-to-b from-blue-50 to-gray-50 py-12 px-4">
      <div className="max-w-6xl mx-auto space-y-8">
        {/* 헤더 */}
        <div className="text-center space-y-2">
          <h1 className="text-4xl font-bold text-gray-800">{examTitle}</h1>
          <p className="text-gray-600">시험 대기실</p>
          <div className="text-sm text-gray-500">
            현재 시간: {formatTime(currentTime)}
          </div>
        </div>

        {/* 시험 시작 시간 */}
        <div className="bg-white rounded-xl shadow-lg p-8 text-center">
          <div className="mb-2 text-gray-600">시험 시작 시간</div>
          <div className="text-3xl font-bold text-blue-600 mb-1">
            {formatDate(examStartTime)}
          </div>
          <div className="text-4xl font-bold text-blue-600">
            {formatTime(examStartTime)}
          </div>
        </div>

        {/* 카운트다운 */}
        <div className="bg-gradient-to-r from-blue-600 to-blue-700 rounded-xl shadow-lg p-8">
          <div className="text-center mb-6">
            <h2 className="text-2xl font-bold text-white mb-2">
              {isComplete ? '시험을 시작합니다!' : '시험 시작까지 남은 시간'}
            </h2>
            {!isComplete && (
              <p className="text-blue-100">
                시험 시작 1분 후 자동으로 시험 페이지로 이동합니다.
              </p>
            )}
          </div>
          <TimeDisplay timeRemaining={timeRemaining} />
        </div>

        {/* 안내사항 */}
        <WaitingInfo />

        {/* 대기 상태 표시 */}
        {!isComplete && (
          <div className="text-center">
            <div className="inline-flex items-center space-x-2 text-gray-600">
              <div className="animate-pulse w-3 h-3 bg-blue-600 rounded-full"></div>
              <span>대기 중...</span>
            </div>
          </div>
        )}

        {/* 시험 시작 준비 완료 */}
        {isComplete && (
          <div className="text-center">
            <div className="inline-flex items-center space-x-2 text-green-600 font-semibold">
              <div className="w-6 h-6 bg-green-600 rounded-full flex items-center justify-center text-white">
                ✓
              </div>
              <span>시험 페이지로 이동 중...</span>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
