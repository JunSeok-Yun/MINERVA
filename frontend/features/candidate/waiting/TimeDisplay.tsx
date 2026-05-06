"use client";

import React, { memo } from 'react';
import type { TimeRemaining } from '../hooks/useCountdown';

interface TimeDisplayProps {
  timeRemaining: TimeRemaining;
}

const TimeDisplay = memo(function TimeDisplay({ timeRemaining }: TimeDisplayProps) {
  const { days, hours, minutes, seconds } = timeRemaining;

  const timeUnits = [
    { value: days, label: '일' },
    { value: hours, label: '시간' },
    { value: minutes, label: '분' },
    { value: seconds, label: '초' },
  ];

  return (
    <div className="flex justify-center items-center gap-4">
      {timeUnits.map((unit, index) => (
        <React.Fragment key={unit.label}>
          <div className="flex flex-col items-center">
            <div className="bg-white rounded-lg shadow-lg p-4 min-w-[80px]">
              <div className="text-4xl font-bold text-blue-600 text-center">
                {String(unit.value).padStart(2, '0')}
              </div>
            </div>
            <div className="text-sm text-gray-600 mt-2">{unit.label}</div>
          </div>
          {index < timeUnits.length - 1 && (
            <div className="text-3xl font-bold text-gray-400 pb-6">:</div>
          )}
        </React.Fragment>
      ))}
    </div>
  );
});

export default TimeDisplay;
