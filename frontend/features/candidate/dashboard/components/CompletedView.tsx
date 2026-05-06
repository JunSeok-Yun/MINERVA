"use client";

import { useMemo } from "react";
import { useRouter } from "next/navigation";
import { useAuthStore } from "@/features/auth/stores/useAuthStore";
import type { GetExamResponse } from "@/features/candidate/exam/api/examProblemApiTypes";
import { parseUTCtoDate } from "@/lib/utils";
import { Calendar, Clock, CheckCircle, Mail, CircleCheck, Megaphone, CalendarDays, Send, PartyPopper } from "lucide-react";

interface CompletedViewProps {
  examData: GetExamResponse;
}

export function CompletedView({ examData }: CompletedViewProps) {
  const router = useRouter();
  const { logout } = useAuthStore();
  const startTime = useMemo(() => parseUTCtoDate(examData.startTime), [examData.startTime]);
  const endTime = useMemo(() => parseUTCtoDate(examData.endTime), [examData.endTime]);

  const formatDateTime = (date: Date) => {
    return date.toLocaleString("ko-KR", {
      year: "numeric",
      month: "long",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const handleLogout = () => {
    // 시험 완료 플래그 제거
    logout();
    router.push("/");
  };

  const examDuration = Math.round(
    (endTime.getTime() - startTime.getTime()) / (1000 * 60)
  );

  return (
    <div className="min-h-screen bg-gradient-to-b from-green-50 to-gray-50 py-12 px-4">
      <div className="max-w-4xl mx-auto space-y-8">
        {/* 헤더 */}
        <div className="text-center space-y-2">
          <h1 className="text-4xl font-bold text-gray-800">
            {examData.examTitle}
          </h1>
          <p className="text-gray-600">시험 완료</p>
        </div>

        {/* 완료 메시지 카드 */}
        <div className="bg-gradient-to-r from-green-600 to-green-700 rounded-xl shadow-lg p-12 text-center text-white">
          <div className="flex justify-center mb-6">
            <CircleCheck className="w-20 h-20" />
          </div>
          <h2 className="text-3xl font-bold mb-3">시험 제출 완료!</h2>
          <p className="text-xl text-green-100">수고하셨습니다</p>
        </div>

        {/* 제출 정보 카드 */}
        <div className="bg-white rounded-xl shadow-lg p-8">
          <h3 className="text-xl font-bold mb-6 text-gray-800">제출 정보</h3>
          <div className="space-y-4">
            <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
              <CheckCircle className="w-5 h-5 text-green-600" />
              <div>
                <p className="text-sm text-gray-600">시험 제목</p>
                <p className="text-lg font-medium text-gray-800">
                  {examData.examTitle}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
              <Calendar className="w-5 h-5 text-blue-600" />
              <div>
                <p className="text-sm text-gray-600">시험 일시</p>
                <p className="text-lg font-medium text-gray-800">
                  {formatDateTime(startTime)}
                </p>
              </div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                <Clock className="w-5 h-5 text-orange-600" />
                <div>
                  <p className="text-sm text-gray-600">시험 시간</p>
                  <p className="text-lg font-medium text-gray-800">
                    {examDuration}분
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                <CheckCircle className="w-5 h-5 text-green-600" />
                <div>
                  <p className="text-sm text-gray-600">총 문제 수</p>
                  <p className="text-lg font-medium text-gray-800">
                    {examData.problems.length}문제
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* 다음 단계 */}
        <div className="bg-white rounded-xl shadow-lg p-8">
          <h3 className="text-xl font-bold mb-6 text-gray-800 flex items-center gap-2">
            💡 다음 단계
          </h3>
          <ol className="space-y-4">
            <li className="flex gap-3 items-start">
              <span className="flex-shrink-0 w-7 h-7 bg-blue-600 text-white rounded-full flex items-center justify-center font-bold text-sm">
                1
              </span>
              <div>
                <p className="font-medium text-gray-800">결과 발표 대기</p>
                <p className="text-sm text-gray-600">
                  시험 결과는 추후 이메일로 안내됩니다
                </p>
              </div>
            </li>
            <li className="flex gap-3 items-start">
              <span className="flex-shrink-0 w-7 h-7 bg-blue-600 text-white rounded-full flex items-center justify-center font-bold text-sm">
                2
              </span>
              <div>
                <p className="font-medium text-gray-800">합격자 개별 연락</p>
                <p className="text-sm text-gray-600">
                  합격하신 분들께 개별적으로 연락드립니다
                </p>
              </div>
            </li>
            <li className="flex gap-3 items-start">
              <span className="flex-shrink-0 w-7 h-7 bg-blue-600 text-white rounded-full flex items-center justify-center font-bold text-sm">
                3
              </span>
              <div>
                <p className="font-medium text-gray-800">최종 면접 (예정)</p>
                <p className="text-sm text-gray-600">
                  합격자 대상으로 최종 면접이 진행됩니다
                </p>
              </div>
            </li>
          </ol>
        </div>

        {/* 문의사항 */}
        <div className="bg-blue-50 rounded-xl p-6 border border-blue-200">
          <div className="flex items-center gap-3 mb-2">
            <Mail className="w-5 h-5 text-blue-600" />
            <h4 className="font-bold text-gray-800">문의사항</h4>
          </div>
          <p className="text-gray-700">
            추가 문의사항이 있으시면 아래 이메일로 연락주세요
          </p>
          <p className="text-lg font-medium text-blue-600 mt-2">
            {examData.authorUserEmail}
          </p>
        </div>

        {/* 안내사항 */}
        <div className="bg-white rounded-xl shadow-lg p-8">
          <h3 className="text-xl font-bold mb-4 text-gray-800 flex items-center gap-2">
            <Megaphone className="w-5 h-5" />
            안내사항
          </h3>
          <ul className="space-y-3 text-gray-700">
            <li className="flex items-start gap-2">
              <CheckCircle className="w-5 h-5 text-green-600 flex-shrink-0 mt-0.5" />
              <span>시험이 정상적으로 제출되었습니다</span>
            </li>
            <li className="flex items-start gap-2">
              <CalendarDays className="w-5 h-5 text-blue-600 flex-shrink-0 mt-0.5" />
              <span>결과는 추후 이메일로 개별 안내 예정입니다</span>
            </li>
            <li className="flex items-start gap-2">
              <Send className="w-5 h-5 text-purple-600 flex-shrink-0 mt-0.5" />
              <span>추가 문의사항은 위 이메일로 연락주세요</span>
            </li>
            <li className="flex items-start gap-2">
              <PartyPopper className="w-5 h-5 text-pink-600 flex-shrink-0 mt-0.5" />
              <span>시험 응시해주셔서 감사합니다</span>
            </li>
          </ul>
        </div>

        {/* 로그아웃 버튼 */}
        <button
          onClick={handleLogout}
          className="
            w-full py-4 px-6
            bg-gray-600 text-white
            rounded-lg
            text-lg font-medium
            hover:bg-gray-700
            transition-colors
            shadow-lg hover:shadow-xl
          "
        >
          로그아웃
        </button>
      </div>
    </div>
  );
}
