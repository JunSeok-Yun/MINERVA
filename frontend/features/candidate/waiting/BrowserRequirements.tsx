"use client"

import React from 'react';

/**
 * 브라우저 요구사항 및 시험 규정 컴포넌트
 */
export const BrowserRequirements: React.FC = () => {
  return (
    <div className="space-y-6">
      {/* 지원 브라우저 */}
      <section className="bg-white rounded-lg shadow-md p-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
          <span className="mr-2">🌐</span>
          지원 브라우저
        </h3>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <BrowserCard name="Chrome" version="최신 버전" recommended />
          <BrowserCard name="Edge" version="최신 버전" />
          <BrowserCard name="Firefox" version="최신 버전" />
          <BrowserCard name="Safari" version="최신 버전" />
        </div>
        <p className="mt-4 text-sm text-gray-600">
          * 최적의 시험 환경을 위해 <strong className="text-blue-600">Chrome</strong> 브라우저를 권장합니다.
        </p>
      </section>

      {/* 시험 규정 */}
      <section className="bg-white rounded-lg shadow-md p-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
          <span className="mr-2">📋</span>
          시험 규정
        </h3>
        <ul className="space-y-3 text-sm text-gray-700">
          <RuleItem
            icon="⏰"
            text="시험 시작 시간이 되면 자동으로 시험 화면으로 이동합니다."
          />
          <RuleItem
            icon="💾"
            text="답안은 30초마다 자동 저장되지만, 주기적으로 임시 저장 버튼을 클릭해주세요."
          />
          <RuleItem
            icon="⚠️"
            text="시험 시간이 종료되면 자동으로 제출됩니다."
          />
          <RuleItem
            icon="🚫"
            text="시험 중 브라우저를 새로고침하거나 닫지 마세요."
          />
          <RuleItem
            icon="📵"
            text="시험 중 다른 탭이나 프로그램으로 이동하지 마세요."
          />
        </ul>
      </section>

      {/* 안내사항 */}
      <section className="bg-white rounded-lg shadow-md p-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center">
          <span className="mr-2">ℹ️</span>
          안내사항
        </h3>
        <ul className="space-y-3 text-sm text-gray-700">
          <RuleItem
            icon="🔌"
            text="안정적인 인터넷 연결을 확인해주세요."
          />
          <RuleItem
            icon="🔋"
            text="노트북 사용 시 충전기를 연결해주세요."
          />
          <RuleItem
            icon="🔕"
            text="방해받지 않는 조용한 환경에서 응시해주세요."
          />
          <RuleItem
            icon="📱"
            text="문의사항은 감독관에게 연락해주세요."
          />
        </ul>
      </section>
    </div>
  );
};

interface BrowserCardProps {
  name: string;
  version: string;
  recommended?: boolean;
}

const BrowserCard: React.FC<BrowserCardProps> = ({
  name,
  version,
  recommended,
}) => {
  return (
    <div
      className={`p-3 rounded-lg border-2 text-center ${
        recommended
          ? 'border-blue-500 bg-blue-50'
          : 'border-gray-200 bg-gray-50'
      }`}
    >
      <p className="font-semibold text-gray-900">{name}</p>
      <p className="text-xs text-gray-600 mt-1">{version}</p>
      {recommended && (
        <span className="inline-block mt-2 px-2 py-1 bg-blue-500 text-white text-xs rounded">
          권장
        </span>
      )}
    </div>
  );
};

interface RuleItemProps {
  icon: string;
  text: string;
}

const RuleItem: React.FC<RuleItemProps> = ({ icon, text }) => {
  return (
    <li className="flex items-start space-x-2">
      <span className="text-lg flex-shrink-0">{icon}</span>
      <span>{text}</span>
    </li>
  );
};
