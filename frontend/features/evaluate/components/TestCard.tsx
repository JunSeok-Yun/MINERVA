"use client";

import { useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";
import { Users, CheckCircle2, CalendarClock, UserPlus, ClipboardCheck, Eye } from "lucide-react";
import { Test, ExamStatus } from "../types/evaluateTypes";
import { confirmExam, sendExamEmails } from "../api/examApi";

interface TestCardProps {
  test: Test;
  onClick: (testId: string) => void;
}

export default function TestCard({ test, onClick }: TestCardProps) {
  const router = useRouter();
  const queryClient = useQueryClient();
  const completionColor = test.completionRate === 100 ? "bg-green-500" : "bg-blue-600";

  const handleRegisterCandidates = (e: React.MouseEvent) => {
    e.stopPropagation();
    router.push(`/company/dashboard/${test.id}/candidates`);
  };

  const handleConfirmExam = async (e: React.MouseEvent) => {
    e.stopPropagation();

    const confirmed = confirm("시험을 확정하시겠습니까? 확정 시 응시자들에게 이메일이 발송됩니다.");

    if (confirmed) {
      try {
        // 1. 시험 확정 API 호출
        await confirmExam(test.id);

        // 2. 이메일 발송 API 호출
        await sendExamEmails(test.id);

        // 3. 데이터 갱신
        queryClient.invalidateQueries({ queryKey: ["exams"] });

        alert("시험이 확정되었으며, 응시자들에게 이메일이 발송되었습니다.");
      } catch (error) {
        console.error("시험 확정 또는 이메일 발송 실패:", error);
        alert("시험 확정 중 오류가 발생했습니다. 다시 시도해주세요.");
      }
    }
  };

  const handleGrading = (e: React.MouseEvent) => {
    e.stopPropagation();
    router.push(`/company/dashboard/${test.id}`);
  };

  const handleViewResults = (e: React.MouseEvent) => {
    e.stopPropagation();
    router.push(`/company/dashboard/${test.id}`);
  };

  return (
    <div
      className="bg-white rounded-xl shadow-md overflow-hidden transition-all duration-300 cursor-pointer hover:shadow-lg hover:-translate-y-1.5 hover:scale-[1.02]"
      onClick={() => onClick(test.id)}
    >
      <div className="p-6 flex flex-col h-full">
        <div className="flex-grow">
          <div className="mb-4">
            <div className="flex items-start justify-between mb-3">
              <h2 className="text-lg font-bold text-gray-800 leading-tight flex-1">
                {test.name}
              </h2>
              {test.examStatus === ExamStatus.CREATED && (
                <span className="text-xs bg-orange-100 text-orange-700 px-2 py-1 rounded-full ml-2 whitespace-nowrap">
                  응시자 등록 필요
                </span>
              )}
            </div>
            <div className="flex items-center text-xs text-gray-500">
              <CalendarClock className="w-3.5 h-3.5 mr-1.5 text-gray-400" />
              <span>{test.startTime} ~ {test.endTime}</span>
            </div>
          </div>

          <div className="mt-4 space-y-5">
            <div className="flex justify-between items-center text-sm">
              <span className="text-gray-600 flex items-center">
                <Users className="w-4 h-4 mr-2 text-gray-400" />
                등록 응시자
              </span>
              <span className={`font-bold ${test.examStatus === ExamStatus.CREATED ? "text-orange-600" : "text-gray-800"}`}>
                {test.candidates}명
              </span>
            </div>

            {(test.examStatus === ExamStatus.GRADING || test.examStatus === ExamStatus.COMPLETED) && (
              <div>
                <div className="flex justify-between items-center mb-1.5 text-sm">
                  <span className="text-gray-600 flex items-center">
                    <CheckCircle2 className="w-4 h-4 mr-2 text-gray-400" />
                    채점 완료율
                  </span>
                  <span className="font-bold text-gray-800">{test.completionRate}%</span>
                </div>
                <div className="w-full bg-gray-200 rounded-full h-2">
                  <div
                    className={`${completionColor} h-2 rounded-full`}
                    style={{ width: `${test.completionRate}%` }}
                  />
                </div>
              </div>
            )}
          </div>
        </div>

        {/* 상태별 액션 버튼 */}
        {test.examStatus === ExamStatus.CREATED && (
          <div className="mt-4 pt-4 border-t border-gray-200">
            <button
              onClick={handleRegisterCandidates}
              className="w-full px-4 py-2.5 bg-orange-600 hover:bg-orange-700 text-white text-sm font-medium rounded-lg transition-colors flex items-center justify-center gap-2"
            >
              <UserPlus className="w-4 h-4" />
              응시자 등록하기
            </button>
          </div>
        )}

        {test.examStatus === ExamStatus.PREPARING && (
          <div className="mt-4 pt-4 border-t border-gray-200">
            <button
              onClick={handleConfirmExam}
              className="w-full px-4 py-2.5 bg-orange-600 hover:bg-orange-700 text-white text-sm font-medium rounded-lg transition-colors flex items-center justify-center gap-2"
            >
              <ClipboardCheck className="w-4 h-4" />
              시험 확정하기
            </button>
          </div>
        )}

        {test.examStatus === ExamStatus.SCHEDULED && (
          <div className="mt-4 pt-4 border-t border-gray-200">
            <div className="w-full px-4 py-2.5 bg-gray-100 text-gray-500 text-sm font-medium rounded-lg flex items-center justify-center gap-2 cursor-not-allowed">
              <ClipboardCheck className="w-4 h-4" />
              시험 대기 중...
            </div>
          </div>
        )}

        {test.examStatus === ExamStatus.IN_PROGRESS && (
          <div className="mt-4 pt-4 border-t border-gray-200">
            <div className="w-full px-4 py-2.5 bg-blue-100 text-blue-600 text-sm font-medium rounded-lg flex items-center justify-center gap-2 cursor-not-allowed">
              <ClipboardCheck className="w-4 h-4" />
              시험 진행 중...
            </div>
          </div>
        )}

        {test.examStatus === ExamStatus.GRADING && (
          <div className="mt-4 pt-4 border-t border-gray-200">
            <button
              onClick={handleGrading}
              className="w-full px-4 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-lg transition-colors flex items-center justify-center gap-2"
            >
              <ClipboardCheck className="w-4 h-4" />
              채점 계속하기
            </button>
          </div>
        )}

        {test.examStatus === ExamStatus.COMPLETED && (
          <div className="mt-4 pt-4 border-t border-gray-200">
            <button
              onClick={handleViewResults}
              className="w-full px-4 py-2.5 bg-green-600 hover:bg-green-700 text-white text-sm font-medium rounded-lg transition-colors flex items-center justify-center gap-2"
            >
              <Eye className="w-4 h-4" />
              결과 보기
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
