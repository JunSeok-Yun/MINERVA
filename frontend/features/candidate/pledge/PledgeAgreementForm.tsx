"use client"

import React from 'react';
import type { PledgeAgreement } from '@/features/candidate/types/candidate.types';

interface PledgeAgreementFormProps {
  agreement: PledgeAgreement;
  onChange: (agreement: PledgeAgreement) => void;
  onSubmit: () => void;
  isLoading?: boolean;
}

/**
 * 서약서 동의 폼 컴포넌트
 */
export const PledgeAgreementForm: React.FC<PledgeAgreementFormProps> = ({
  agreement,
  onChange,
  onSubmit,
  isLoading = false,
}) => {
  const isAllAgreed = agreement.noLeakage && agreement.noCheating;

  const handleCheckboxChange = (field: keyof PledgeAgreement) => {
    onChange({
      ...agreement,
      [field]: !agreement[field],
    });
  };

  return (
    <div className="space-y-6">
      <div className="space-y-4">
        <label className="flex items-start space-x-3 cursor-pointer group">
          <input
            type="checkbox"
            checked={agreement.noLeakage}
            onChange={() => handleCheckboxChange('noLeakage')}
            className="mt-1 w-5 h-5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
          />
          <span className="text-sm text-gray-700 group-hover:text-gray-900">
            <strong className="font-semibold">외부 유출 방지</strong>에 동의합니다.
            <br />
            <span className="text-xs text-gray-500">
              시험 문제 및 자료를 외부에 유출하지 않겠습니다.
            </span>
          </span>
        </label>

        <label className="flex items-start space-x-3 cursor-pointer group">
          <input
            type="checkbox"
            checked={agreement.noCheating}
            onChange={() => handleCheckboxChange('noCheating')}
            className="mt-1 w-5 h-5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
          />
          <span className="text-sm text-gray-700 group-hover:text-gray-900">
            <strong className="font-semibold">부정행위 금지</strong>에 동의합니다.
            <br />
            <span className="text-xs text-gray-500">
              허용되지 않은 외부 도움이나 자료를 사용하지 않겠습니다.
            </span>
          </span>
        </label>
      </div>

      <button
        onClick={onSubmit}
        disabled={!isAllAgreed || isLoading}
        className={`w-full py-3 px-4 rounded-lg font-medium transition-colors ${
          isAllAgreed && !isLoading
            ? 'bg-blue-600 text-white hover:bg-blue-700'
            : 'bg-gray-200 text-gray-400 cursor-not-allowed'
        }`}
      >
        {isLoading ? '처리 중...' : '동의하고 다음으로'}
      </button>

      {!isAllAgreed && (
        <p className="text-xs text-center text-gray-500">
          모든 항목에 동의해야 시험에 응시할 수 있습니다.
        </p>
      )}
    </div>
  );
};
