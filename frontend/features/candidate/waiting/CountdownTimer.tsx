"use client"

import React from 'react';
import { useCountdown } from '@/features/candidate/hooks/useCountdown';

interface CountdownTimerProps {
  targetDate: Date;
  onComplete: () => void;
  title?: string;
}

/**
 * 카운트다운 타이머 컴포넌트
 */
export const CountdownTimer: React.FC<CountdownTimerProps> = ({
  targetDate,
  onComplete,
  title = '시험 시작까지',
}) => {
  const { timeRemaining, isExpired } = useCountdown({ 
    targetTime: targetDate, 
    onComplete 
  });

  if (isExpired) {
    return (
      <div className="bg-green-50 border-2 border-green-500 rounded-lg p-8 text-center">
        <p className="text-2xl font-bold text-green-700">
          시험이 시작되었습니다!
        </p>
        <p className="text-sm text-green-600 mt-2">잠시 후 자동으로 이동합니다...</p>
      </div>
    );
  }

  return (
    <div className="bg-blue-50 border-2 border-blue-500 rounded-lg p-8">
      <h3 className="text-center text-lg font-semibold text-blue-900 mb-6">
        {title}
      </h3>

      <div className="grid grid-cols-4 gap-4">
        <TimeUnit value={timeRemaining.days} label="일" />
        <TimeUnit value={timeRemaining.hours} label="시간" />
        <TimeUnit value={timeRemaining.minutes} label="분" />
        <TimeUnit value={timeRemaining.seconds} label="초" />
      </div>

      {timeRemaining.days === 0 && timeRemaining.hours === 0 && timeRemaining.minutes < 5 && (
        <div className="mt-6 text-center">
          <p className="text-sm text-orange-600 font-medium">
            ⚠️ 곧 시험이 시작됩니다. 준비해 주세요.
          </p>
        </div>
      )}
    </div>
  );
};

interface TimeUnitProps {
  value: number;
  label: string;
}

const TimeUnit: React.FC<TimeUnitProps> = ({ value, label }) => {
  return (
    <div className="flex flex-col items-center">
      <div className="bg-white rounded-lg shadow-md px-4 py-6 w-full">
        <p className="text-4xl font-bold text-blue-600 text-center">
          {String(value).padStart(2, '0')}
        </p>
      </div>
      <p className="text-sm text-gray-600 mt-2">{label}</p>
    </div>
  );
};
