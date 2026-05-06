"use client"

import React from 'react';
import type { ExamInfo } from '@/features/candidate/types/candidate.types';

interface ExamInfoCardProps {
  examInfo: ExamInfo;
}

/**
 * 시험 정보 카드 컴포넌트
 */
export const ExamInfoCard: React.FC<ExamInfoCardProps> = ({ examInfo }) => {
  const formatDateTime = (date: Date) => {
    return new Date(date).toLocaleString('ko-KR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  return (
    <div className="bg-white rounded-lg shadow-md p-6 space-y-4">
      <h2 className="text-2xl font-bold text-gray-900">{examInfo.title}</h2>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <InfoItem
          label="시험 시작"
          value={formatDateTime(examInfo.startTime)}
          icon="🕐"
        />
        <InfoItem
          label="시험 종료"
          value={formatDateTime(examInfo.endTime)}
          icon="🕐"
        />
        <InfoItem
          label="시험 시간"
          value={`${examInfo.duration}분`}
          icon="⏱️"
        />
        <InfoItem
          label="총 문제 수"
          value={`${examInfo.totalProblems}문제`}
          icon="📝"
        />
      </div>
    </div>
  );
};

interface InfoItemProps {
  label: string;
  value: string;
  icon: string;
}

const InfoItem: React.FC<InfoItemProps> = ({ label, value, icon }) => {
  return (
    <div className="flex items-center space-x-3 p-3 bg-gray-50 rounded-lg">
      <span className="text-2xl">{icon}</span>
      <div>
        <p className="text-xs text-gray-500">{label}</p>
        <p className="text-sm font-semibold text-gray-900">{value}</p>
      </div>
    </div>
  );
};
