"use client";

import { useMemo } from "react";
import { useRouter } from "next/navigation";
import { useCountdown } from "@/features/candidate/hooks";
import { parseUTCtoDate } from "@/lib/utils";
import type { GetExamResponse } from "@/features/candidate/exam/api/examProblemApiTypes";
import { AlertTriangle } from "lucide-react";

interface InProgressViewProps {
  examData: GetExamResponse;
}

export function InProgressView({ examData }: InProgressViewProps) {
  const router = useRouter();
  const endTime = useMemo(() => parseUTCtoDate(examData.endTime), [examData.endTime]);

  const { timeRemaining } = useCountdown({
    targetTime: endTime,
  });

  const formatTimeRemaining = () => {
    const { hours, minutes, seconds } = timeRemaining;
    return {
      hours: String(hours).padStart(2, "0"),
      minutes: String(minutes).padStart(2, "0"),
      seconds: String(seconds).padStart(2, "0"),
    };
  };

  const { hours, minutes, seconds } = formatTimeRemaining();

  const isTimeWarning =
    timeRemaining.total > 0 && timeRemaining.total < 10 * 60 * 1000; // 10분 미만
  const isTimeCritical =
    timeRemaining.total > 0 && timeRemaining.total < 5 * 60 * 1000; // 5분 미만

  return (
    <div className="min-h-screen bg-gradient-to-b from-gray-50 to-gray-100 py-12 px-4">
      <div className="max-w-4xl mx-auto space-y-8">
        {/* 헤더 */}
        <div className="text-center space-y-2">
          <h1 className="text-4xl font-bold text-gray-800">
            {examData.examTitle}
          </h1>
          <p className="text-gray-600">시험 진행 중</p>
        </div>

        {/* 남은 시간 카드 */}
        <div
          className={`rounded-xl shadow-lg p-8 text-white ${
            isTimeCritical
              ? "bg-gradient-to-r from-red-600 to-red-700"
              : isTimeWarning
              ? "bg-gradient-to-r from-orange-600 to-orange-700"
              : "bg-gradient-to-r from-blue-600 to-blue-700"
          }`}
        >
          <div className="text-center mb-6">
            <h2 className="text-2xl font-bold text-white mb-2">남은 시간</h2>
          </div>

          {/* 카운트다운 디스플레이 */}
          <div className="flex justify-center items-center gap-4">
            <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 min-w-[80px]">
              <div className="text-4xl font-bold text-white text-center">
                {hours}
              </div>
              <div className="text-sm text-white/70 text-center mt-1">시간</div>
            </div>
            <div className="text-3xl font-bold text-white">:</div>
            <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 min-w-[80px]">
              <div className="text-4xl font-bold text-white text-center">
                {minutes}
              </div>
              <div className="text-sm text-white/70 text-center mt-1">분</div>
            </div>
            <div className="text-3xl font-bold text-white">:</div>
            <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 min-w-[80px]">
              <div className="text-4xl font-bold text-white text-center">
                {seconds}
              </div>
              <div className="text-sm text-white/70 text-center mt-1">초</div>
            </div>
          </div>

          {/* 경고 메시지 */}
          {isTimeCritical && (
            <div className="mt-6 text-center">
              <p className="text-white font-semibold animate-pulse">
                🚨 5분 미만 남았습니다! 답안을 확인하고 저장해주세요.
              </p>
            </div>
          )}
          {isTimeWarning && !isTimeCritical && (
            <div className="mt-6 text-center">
              <p className="text-white font-medium">
                ⏰ 10분 미만 남았습니다.
              </p>
            </div>
          )}
        </div>

        {/* 경고 카드 */}
        <div className="bg-white rounded-xl shadow-lg p-8">
          <div className="flex items-center gap-4 mb-6">
            <AlertTriangle className="w-10 h-10 text-orange-600" />
            <h2 className="text-2xl font-bold text-gray-800">
              시험이 진행 중입니다
            </h2>
          </div>
          <p className="text-lg text-gray-700 mb-4">
            현재 시험을 응시하고 계십니다
          </p>
          <p className="text-gray-600">
            아래 버튼을 클릭하여 시험을 계속 진행하세요
          </p>
        </div>

        {/* 주의사항 */}
        <div className="bg-white rounded-xl shadow-lg p-8">
          <h3 className="text-xl font-bold mb-4 text-gray-800 flex items-center gap-2">
            <AlertTriangle className="w-6 h-6 text-orange-600" />
            주의사항
          </h3>
          <ul className="space-y-3 text-gray-700">
            <li className="flex items-start">
              <span className="mr-2">•</span>
              <span>이 페이지를 나가면 답안이 자동 저장되지 않을 수 있습니다</span>
            </li>
            <li className="flex items-start">
              <span className="mr-2">•</span>
              <span>시험 시간 내에 모든 문제를 풀어주세요</span>
            </li>
            <li className="flex items-start">
              <span className="mr-2">•</span>
              <span>시험 중 페이지를 새로고침하지 마세요</span>
            </li>
            <li className="flex items-start">
              <span className="mr-2">•</span>
              <span>시험 종료 시간이 지나면 자동으로 제출됩니다</span>
            </li>
          </ul>
        </div>

        {/* 시험 계속하기 버튼 */}
        <button
          onClick={() => router.push("/auth/candidate/exam")}
          className="
            w-full py-4 px-6
            bg-blue-600 text-white
            rounded-lg
            text-lg font-medium
            hover:bg-blue-700
            transition-colors
            shadow-lg hover:shadow-xl
          "
        >
          시험 계속하기
        </button>
      </div>
    </div>
  );
}
