"use client";

import React, { useState } from 'react';
import { useRouter } from 'next/navigation';
import { PledgeContent } from '@/features/candidate/pledge/PledgeContent';
import { PledgeAgreementForm } from '@/features/candidate/pledge/PledgeAgreementForm';
import type { PledgeAgreement } from '@/features/candidate/types/candidate.types';

export default function PledgePage() {
  const router = useRouter();
  const [agreement, setAgreement] = useState<PledgeAgreement>({
    noLeakage: false,
    noCheating: false,
  });
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async () => {
    setIsLoading(true);
    
    // TODO: 서약 동의 API 호출
    // await submitPledgeAgreement(agreement);
    
    // 임시로 약간의 지연 후 이동
    setTimeout(() => {
      router.push('/auth/candidate/waiting');
    }, 500);
  };

  return (
    <div className="min-h-screen bg-gradient-to-b from-gray-50 to-gray-100 py-12 px-4">
      <div className="max-w-3xl mx-auto">
        <div className="bg-white rounded-xl shadow-lg overflow-hidden">
          {/* 헤더 */}
          <div className="bg-gradient-to-r from-blue-600 to-blue-700 px-8 py-6 text-white">
            <h1 className="text-2xl font-bold">시험 응시 서약서</h1>
            <p className="text-blue-100 mt-1">
              시험 응시 전 아래 내용을 확인하고 동의해주세요
            </p>
          </div>

          {/* 서약 내용 */}
          <div className="px-8 py-6 border-b">
            <PledgeContent />
          </div>

          {/* 동의 폼 */}
          <div className="px-8 py-6 bg-gray-50">
            <PledgeAgreementForm
              agreement={agreement}
              onChange={setAgreement}
              onSubmit={handleSubmit}
              isLoading={isLoading}
            />
          </div>
        </div>

        {/* 안내 메시지 */}
        <p className="text-center text-sm text-gray-500 mt-6">
          모든 항목에 동의해야 시험 대기실로 입장할 수 있습니다
        </p>
      </div>
    </div>
  );
}
