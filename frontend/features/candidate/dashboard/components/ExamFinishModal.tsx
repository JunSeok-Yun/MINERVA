"use client";

import { useRouter } from "next/navigation";
import { AlertTriangle, AlertCircle } from "lucide-react";

interface ExamFinishModalProps {
  isOpen: boolean;
  onClose: () => void;
  onFinish: () => void;
  totalProblems: number;
  submittedProblems?: number; // 선택사항
}

export function ExamFinishModal({
  isOpen,
  onClose,
  onFinish,
  totalProblems,
  submittedProblems,
}: ExamFinishModalProps) {

  if (!isOpen) return null;

  const unsubmittedCount = submittedProblems
    ? totalProblems - submittedProblems
    : 0;

  return (
    <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-xl shadow-2xl p-8 max-w-md w-full">
        {/* 경고 헤더 */}
        <div className="flex items-center justify-center gap-3 mb-6">
          <div className="bg-red-100 p-3 rounded-lg">
            <AlertTriangle className="w-8 h-8 text-red-600" />
          </div>
        </div>

        {/* 제목 */}
        <h3 className="text-2xl font-bold mb-2 text-center text-gray-800">
          시험을 종료하시겠습니까?
        </h3>
        <p className="text-center text-gray-600 mb-6">
          종료 시간 전까지 재제출이 가능합니다.
        </p>

        {/* 경고 메시지 */}
        <div className="bg-red-50 rounded-lg p-4 mb-6 border border-red-200">
          <ul className="space-y-2 text-sm text-gray-700">
            <li className="flex items-start gap-2">
              <span className="text-red-600 mt-0.5">•</span>
              <span>현재까지 제출한 답안만 채점됩니다</span>
            </li>
            {/* <li className="flex items-start gap-2">
              <span className="text-red-600 mt-0.5">•</span>
              <span>종료 후 다시 입장할 수 없습니다</span>
            </li> */}
            {submittedProblems !== undefined && unsubmittedCount > 0 && (
              <li className="flex items-start gap-2 text-red-600 font-medium">
                <AlertCircle className="w-5 h-5 flex-shrink-0 mt-0.5" />
                <span>제출하지 않은 문제: {unsubmittedCount}개</span>
              </li>
            )}
          </ul>
        </div>

        {/* 버튼 그룹 */}
        <div className="flex gap-3">
          <button
            onClick={onClose}
            className="
              flex-1 px-6 py-3
              bg-gray-100 text-gray-700
              rounded-lg
              text-base font-medium
              hover:bg-gray-200
              transition-colors
            "
          >
            취소
          </button>

          <button
            onClick={onFinish}
            className="
              flex-1 px-6 py-3
              bg-red-600 text-white
              rounded-lg
              text-base font-medium
              hover:bg-red-700
              transition-colors
            "
          >
            종료하기
          </button>
        </div>

        {/* 안내 텍스트 */}
        <p className="text-xs text-center text-gray-500 mt-4">
          시험을 계속 진행하시려면 &quot취소&quot를 눌러주세요
        </p>
      </div>
    </div>
  );
}
