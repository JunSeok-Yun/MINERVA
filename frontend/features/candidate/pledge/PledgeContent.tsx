"use client"

import React from 'react';

interface PledgeContentProps {
  className?: string;
}

/**
 * 서약서 내용 컴포넌트
 */
export const PledgeContent: React.FC<PledgeContentProps> = ({ className }) => {
  return (
    <div className={className}>
      <div className="space-y-6 text-sm leading-relaxed">
        <section>
          <h3 className="text-lg font-semibold mb-3 text-gray-900">
            시험 응시 서약서
          </h3>
          <p className="text-gray-600">
            본 시험에 응시하기 전에 아래 내용을 반드시 확인하고 동의해 주시기 바랍니다.
          </p>
        </section>

        <section className="border-l-4 border-blue-500 pl-4">
          <h4 className="font-semibold text-gray-900 mb-2">
            1. 외부 유출 방지
          </h4>
          <ul className="list-disc list-inside space-y-1 text-gray-700">
            <li>시험 문제 및 관련 자료를 외부에 유출하지 않겠습니다.</li>
            <li>시험 중 문제를 촬영, 녹화, 캡처하지 않겠습니다.</li>
            <li>시험 종료 후에도 문제 내용을 공유하거나 배포하지 않겠습니다.</li>
            <li>시험과 관련된 모든 자료의 저작권은 출제 기관에 있음을 인지합니다.</li>
          </ul>
        </section>

        <section className="border-l-4 border-red-500 pl-4">
          <h4 className="font-semibold text-gray-900 mb-2">
            2. 부정행위 금지
          </h4>
          <ul className="list-disc list-inside space-y-1 text-gray-700">
            <li>시험 중 다른 사람의 도움을 받지 않겠습니다.</li>
            <li>허용되지 않은 외부 자료나 프로그램을 사용하지 않겠습니다.</li>
            <li>다른 응시자와 답안을 공유하거나 협력하지 않겠습니다.</li>
            <li>AI 도구나 자동화 프로그램을 사용하지 않겠습니다.</li>
            <li>시험 중 부정행위가 적발될 경우 즉시 퇴실 및 시험 무효 처리됨을 인지합니다.</li>
          </ul>
        </section>

        <section className="bg-gray-50 p-4 rounded-lg">
          <h4 className="font-semibold text-gray-900 mb-2">
            3. 시험 진행 관련 유의사항
          </h4>
          <ul className="list-disc list-inside space-y-1 text-gray-700">
            <li>시험 시간을 엄수하며, 시간 초과 시 자동으로 제출됩니다.</li>
            <li>안정적인 인터넷 연결 환경에서 응시해야 합니다.</li>
            <li>시험 중 브라우저를 새로고침하거나 닫지 않도록 주의합니다.</li>
            <li>답안은 자동으로 저장되지만, 주기적으로 임시 저장을 권장합니다.</li>
          </ul>
        </section>

        <section className="bg-yellow-50 border border-yellow-200 p-4 rounded-lg">
          <p className="text-sm text-yellow-800">
            <strong>⚠️ 중요:</strong> 위 사항을 위반할 경우 시험 자격 박탈 및 법적 책임이 발생할 수 있습니다.
          </p>
        </section>
      </div>
    </div>
  );
};
