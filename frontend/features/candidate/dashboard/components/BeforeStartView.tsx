"use client";

import { useMemo } from "react";
import { useRouter } from "next/navigation";
import { useCountdown } from "@/features/candidate/hooks";
import { parseUTCtoDate } from "@/lib/utils";
import type { GetExamResponse } from "@/features/candidate/exam/api/examProblemApiTypes";
import { Megaphone } from "lucide-react";

interface BeforeStartViewProps {
  examData: GetExamResponse;
}

export function BeforeStartView({ examData }: BeforeStartViewProps) {
  const router = useRouter();
  const startTime = useMemo(() => parseUTCtoDate(examData.startTime), [examData.startTime]);
  const endTime = useMemo(() => parseUTCtoDate(examData.endTime), [examData.endTime]);

  const { timeRemaining } = useCountdown({
    targetTime: startTime,
  });

  const formatTime = (date: Date) => {
    return date.toLocaleTimeString("ko-KR", {
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const formatDate = (date: Date) => {
    return date.toLocaleDateString("ko-KR", {
      year: "numeric",
      month: "long",
      day: "numeric",
      weekday: "long",
    });
  };

  const formatTimeRemaining = () => {
    const { hours, minutes, seconds } = timeRemaining;
    return {
      hours: String(hours).padStart(2, "0"),
      minutes: String(minutes).padStart(2, "0"),
      seconds: String(seconds).padStart(2, "0"),
    };
  };

  const { hours, minutes, seconds } = formatTimeRemaining();
  const examDuration = Math.round(
    (endTime.getTime() - startTime.getTime()) / (1000 * 60)
  );

  return (
    <div className="min-h-screen bg-gradient-to-b from-blue-50 to-gray-50 py-12 px-4">
      <div className="max-w-4xl mx-auto space-y-8">
        {/* 헤더 */}
        <div className="text-center space-y-2">
          <h1 className="text-4xl font-bold text-gray-800">
            {examData.examTitle}
          </h1>
          <p className="text-gray-600">시험 대기</p>
        </div>

        {/* 시험 시작 시간 */}
        <div className="bg-white rounded-xl shadow-lg p-8 text-center">
          <div className="mb-2 text-gray-600">시험 시작 시간</div>
          <div className="text-2xl font-bold text-blue-600 mb-1">
            {formatDate(startTime)}
          </div>
          <div className="text-3xl font-bold text-blue-600">
            {formatTime(startTime)}
          </div>
        </div>

        {/* 카운트다운 */}
        <div className="bg-gradient-to-r from-blue-600 to-blue-700 rounded-xl shadow-lg p-8">
          <div className="text-center mb-6">
            <h2 className="text-2xl font-bold text-white mb-2">
              시험 시작까지
            </h2>
          </div>

          {/* 카운트다운 디스플레이 */}
          <div className="flex justify-center items-center gap-4 mb-4">
            <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 min-w-[80px]">
              <div className="text-4xl font-bold text-white text-center">
                {hours}
              </div>
              <div className="text-sm text-blue-100 text-center mt-1">시간</div>
            </div>
            <div className="text-3xl font-bold text-white">:</div>
            <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 min-w-[80px]">
              <div className="text-4xl font-bold text-white text-center">
                {minutes}
              </div>
              <div className="text-sm text-blue-100 text-center mt-1">분</div>
            </div>
            <div className="text-3xl font-bold text-white">:</div>
            <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 min-w-[80px]">
              <div className="text-4xl font-bold text-white text-center">
                {seconds}
              </div>
              <div className="text-sm text-blue-100 text-center mt-1">초</div>
            </div>
          </div>
        </div>

        {/* 시험 정보 */}
        <div className="bg-white rounded-xl shadow-lg p-8">
          <h3 className="text-xl font-bold mb-6 text-gray-800">시험 정보</h3>
          <div className="grid grid-cols-2 gap-6">
            <div className="text-center p-4 bg-gray-50 rounded-lg">
              <p className="text-sm text-gray-600 mb-2">총 문제 수</p>
              <p className="text-3xl font-bold text-gray-800">
                {examData.problems.length}
              </p>
              <p className="text-sm text-gray-600">문제</p>
            </div>
            <div className="text-center p-4 bg-gray-50 rounded-lg">
              <p className="text-sm text-gray-600 mb-2">시험 시간</p>
              <p className="text-3xl font-bold text-gray-800">{examDuration}</p>
              <p className="text-sm text-gray-600">분</p>
            </div>
          </div>
        </div>

        {/* 안내사항 */}
        <div className="bg-white rounded-xl shadow-lg p-8">
          <h3 className="text-xl font-bold mb-4 text-gray-800 flex items-center gap-2">
            <Megaphone className="w-5 h-5" />
            안내사항
          </h3>
          <ul className="space-y-3 text-gray-700">
            <li className="flex items-start">
              <span className="mr-2">•</span>
              <span>시험 입장 후 서약서에 동의하시면 대기실로 입장됩니다</span>
            </li>
            <li className="flex items-start">
              <span className="mr-2">•</span>
              <span>인터넷 연결 상태를 확인해주세요</span>
            </li>
            <li className="flex items-start">
              <span className="mr-2">•</span>
              <span>시험 중에는 페이지를 새로고침하지 마세요</span>
            </li>
            <li className="flex items-start">
              <span className="mr-2">•</span>
              <span>부정행위 적발 시 즉시 퇴실 처리됩니다</span>
            </li>
          </ul>
        </div>

        {/* 시험 입장 버튼 */}
        <button
          onClick={() => router.push("/auth/candidate/pledge")}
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
          시험 입장하기
        </button>

        {/* 하단 안내 */}
        <p className="text-center text-sm text-gray-500">
          시험 입장 후 서약서에 동의하시면 대기실로 이동합니다
        </p>
      </div>
    </div>
  );
}
