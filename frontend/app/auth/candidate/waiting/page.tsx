"use client";

import React from "react";
import { WaitingRoom } from "@/features/candidate/waiting";
import { useExam } from "@/features/candidate/exam/hooks/useExam";
import { useAuthStore } from "@/features/auth/stores/useAuthStore";
import { parseUTCtoDate } from "@/lib/utils";

export default function WaitingPage() {
    const { examId: storeExamId } = useAuthStore();  // Store에서 examId 가져오기

    // examId가 없으면 빈 문자열 사용 (useExam 훅은 항상 호출되어야 함)
    const examId = storeExamId || "";

    // GetExam API로 시험 정보 조회
    const { data: examData, isPending, error } = useExam(examId);

    // examId가 없는 경우
    if (!storeExamId) {
        return (
            <div className="flex h-screen items-center justify-center">
                <div className="text-center">
                    <p className="text-red-600 text-lg mb-4">시험 정보를 찾을 수 없습니다.</p>
                    <p className="text-gray-600 mb-4">다시 로그인해주세요.</p>
                    <button
                        onClick={() => window.location.href = '/login/candidate'}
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
                    <div className="text-8xl mb-4 animate-bounce">🦉</div>
                    <p className="text-2xl font-bold text-gray-900">시험 정보를 불러오는 중...</p>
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
                    <p className="text-red-600 text-lg mb-4">시험 정보를 불러오는 데 실패했습니다.</p>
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

    // UTC 시간을 Date 객체로 변환
    const examStartTime = parseUTCtoDate(examData.startTime);
    const examTitle = examData.examTitle;

    return <WaitingRoom examStartTime={examStartTime} examTitle={examTitle} />;
}
