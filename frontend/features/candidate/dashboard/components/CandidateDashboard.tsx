"use client";

import { useState, useEffect, useMemo } from "react";
import { useAuthStore } from "@/features/auth/stores/useAuthStore";
import { useExam } from "@/features/candidate/exam/hooks/useExam";
import { parseUTCtoDate } from "@/lib/utils";
import { BeforeStartView } from "./BeforeStartView";
import { InProgressView } from "./InProgressView";
import { CompletedView } from "./CompletedView";
import { Loader2 } from "lucide-react";

export function CandidateDashboard() {
  const { examId: storeExamId } = useAuthStore();
  const examId = storeExamId || "";

  // GetExam API로 시험 정보 조회
  const { data: examData, isPending, error } = useExam(examId);

  // localStorage에서 수동 종료 여부 확인
  const [manuallyFinished, setManuallyFinished] = useState(false);

  // examId가 없는 경우
  if (!storeExamId) {
    return (
      <div className="flex h-screen items-center justify-center">
        <div className="text-center">
          <p className="text-red-600 text-lg mb-4">
            시험 정보를 찾을 수 없습니다.
          </p>
          <p className="text-gray-600 mb-4">다시 로그인해주세요.</p>
          <button
            onClick={() => (window.location.href = "/login/candidate")}
            className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
          >
            로그인 페이지로 이동
          </button>
        </div>
      </div>
    );
  }

  // 로딩 중
  if (isPending) {
    return (
      <div className="flex h-screen items-center justify-center">
        <div className="text-center">
          <div className="flex justify-center mb-4">
            <Loader2 className="w-16 h-16 text-blue-600 animate-spin" />
          </div>
          <p className="text-2xl font-bold text-gray-900">
            시험 정보를 불러오는 중...
          </p>
          <p className="text-gray-600 mt-2">잠시만 기다려주세요</p>
        </div>
      </div>
    );
  }

  // 에러 발생
  if (error || !examData) {
    return (
      <div className="flex h-screen items-center justify-center">
        <div className="text-center">
          <p className="text-red-600 text-lg mb-4">
            시험 정보를 불러오는 데 실패했습니다.
          </p>
          <button
            onClick={() => window.location.reload()}
            className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
          >
            다시 시도
          </button>
        </div>
      </div>
    );
  }

  // 시간 계산 (early return 후에 있으므로 useMemo 제거)
  const now = new Date();
  const start = parseUTCtoDate(examData.startTime);
  const end = parseUTCtoDate(examData.endTime);

  // 시간 종료 또는 수동 종료
  const isCompleted = now > end || manuallyFinished;

  if (isCompleted) {
    return <CompletedView examData={examData} />;
  }

  if (now < start) {
    return <BeforeStartView examData={examData} />;
  }

  return <InProgressView examData={examData} />;
}
