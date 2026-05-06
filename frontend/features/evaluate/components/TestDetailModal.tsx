"use client";

import { useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { X } from "lucide-react";
import { Test, ExamStatus, ExamStatistics, ProblemStatistics } from "../types/evaluateTypes";
import { evaluateApi } from "../api/evaluateApi";
import { getExamById, confirmExam, sendExamEmails } from "../api/examApi";
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, PieChart, Pie, Cell } from "recharts";
import { useQueryClient } from "@tanstack/react-query";

interface TestDetailModalProps {
  test: Test | null;
  isOpen: boolean;
  onClose: () => void;
}

export default function TestDetailModal({ test, isOpen, onClose }: TestDetailModalProps) {
  const router = useRouter();
  const queryClient = useQueryClient();
  const [examStatistics, setExamStatistics] = useState<ExamStatistics | null>(null);
  const [statisticsLoading, setStatisticsLoading] = useState(false);
  const [problems, setProblems] = useState<any[]>([]);
  const [isConfirming, setIsConfirming] = useState(false);

  // 통계 데이터 및 문제 목록 조회
  useEffect(() => {
    const fetchData = async () => {
      if (!test || !isOpen) return;

      // 완료된 시험이거나 채점 중인 시험만 통계 조회
      if (test.examStatus === ExamStatus.COMPLETED || test.examStatus === ExamStatus.GRADING) {
        try {
          setStatisticsLoading(true);
          const examId = test.id.replace('test-', '');
          const statistics = await evaluateApi.getExamStatistics(examId);

          if (statistics) {
            setExamStatistics(statistics);
          }
        } catch (error) {
          console.error('Failed to fetch statistics:', error);
        } finally {
          setStatisticsLoading(false);
        }
      } else {
        // 시험 시작 전/진행 중: 문제 목록 조회
        try {
          const response = await getExamById(test.id);
          setProblems(response.data.problems || []);
        } catch (error) {
          console.error('Failed to fetch problems:', error);
          setProblems([]);
        }
      }
    };

    fetchData();
  }, [test, isOpen]);

  // 모달이 닫힐 때 상태 초기화
  useEffect(() => {
    if (!isOpen) {
      setExamStatistics(null);
      setProblems([]);
    }
  }, [isOpen]);

  const handleViewDetail = () => {
    if (!test) return;
    router.push(`/company/dashboard/${test.id}`);
    onClose();
  };

  const handleConfirmExam = async () => {
    if (!test) return;

    const confirmed = confirm("시험을 확정하시겠습니까? 확정 시 응시자들에게 이메일이 발송됩니다.");
    if (!confirmed) return;

    setIsConfirming(true);
    try {
      // 1. 시험 확정 API 호출
      await confirmExam(test.id);

      // 2. 이메일 발송 API 호출
      await sendExamEmails(test.id);

      // 3. React Query 캐시 무효화하여 데이터 새로고침
      queryClient.invalidateQueries({ queryKey: ["exams"] });

      alert("시험이 확정되었으며, 응시자들에게 이메일이 발송되었습니다.");
      onClose();
    } catch (error) {
      console.error("시험 확정 또는 이메일 발송 실패:", error);
      alert("시험 확정 중 오류가 발생했습니다. 다시 시도해주세요.");
    } finally {
      setIsConfirming(false);
    }
  };

  if (!isOpen || !test) return null;

  // 완료된 시험 또는 채점 중인 시험인지 확인
  const showStatistics = test.examStatus === ExamStatus.COMPLETED || test.examStatus === ExamStatus.GRADING;

  return (
    <div
      className="fixed top-0 left-0 right-0 bottom-0 bg-black/50 flex items-center justify-center z-50 p-4 transition-opacity duration-300"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-xl p-8 shadow-2xl w-full max-w-4xl max-h-[90vh] overflow-y-auto relative animate-in fade-in zoom-in-95 duration-300"
        onClick={(e) => e.stopPropagation()}
      >
        <button
          onClick={onClose}
          className="absolute top-4 right-4 text-gray-500 hover:bg-gray-100 hover:text-gray-900 p-1 rounded-full transition-colors"
        >
          <X className="w-6 h-6" />
        </button>

        <div className="mb-6">
          <h2 className="text-2xl font-bold text-gray-900">{test.name}</h2>
          <p className="text-sm text-gray-500 mt-2">
            시험 시간: {test.startTime} ~ {test.endTime}
          </p>
          <p className="text-sm text-gray-500 mt-1">
            응시자: <span className="font-medium">{test.candidates}</span>명
          </p>
        </div>

        {showStatistics && examStatistics ? (
          // 완료된 시험 / 채점 중: 통계 표시
          <>
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
              {/* 왼쪽: 합격/불합격 파이 차트 */}
              <div className="bg-white border border-gray-200 rounded-lg p-6">
                <h3 className="text-lg font-semibold text-gray-800 mb-4">합격 현황</h3>
                <div className="h-64">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={[
                          { name: "합격", value: examStatistics.passedCount, color: "#8b5cf6" },
                          { name: "불합격", value: examStatistics.failedCount, color: "#f97316" }
                        ]}
                        cx="50%"
                        cy="50%"
                        labelLine={false}
                        label={({ percent }) => `${((percent ?? 0) * 100).toFixed(0)}%`}
                        outerRadius={80}
                        fill="#8884d8"
                        dataKey="value"
                      >
                        <Cell fill="#8b5cf6" />
                        <Cell fill="#f97316" />
                      </Pie>
                      <Tooltip />
                    </PieChart>
                  </ResponsiveContainer>
                </div>
                <div className="grid grid-cols-2 gap-4 mt-4">
                  <div className="text-center">
                    <p className="text-sm text-gray-600">합격</p>
                    <p className="text-2xl font-bold text-purple-600">{examStatistics.passedCount}명</p>
                  </div>
                  <div className="text-center">
                    <p className="text-sm text-gray-600">불합격</p>
                    <p className="text-2xl font-bold text-orange-600">{examStatistics.failedCount}명</p>
                  </div>
                </div>
              </div>

              {/* 오른쪽: 전체 통계 요약 */}
              <div className="bg-white border border-gray-200 rounded-lg p-6">
                <h3 className="text-lg font-semibold text-gray-800 mb-4">전체 통계</h3>
                <div className="space-y-4">
                  <div className="flex items-center justify-between p-4 bg-blue-50 rounded-lg">
                    <div>
                      <p className="text-sm text-blue-600 mb-1">총 응시자</p>
                      <p className="text-3xl font-bold text-blue-900">{examStatistics.totalCandidateCount}명</p>
                    </div>
                    <div className="w-16 h-16 bg-blue-200 rounded-full flex items-center justify-center">
                      <svg className="w-8 h-8 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                      </svg>
                    </div>
                  </div>

                  <div className="flex items-center justify-between p-4 bg-green-50 rounded-lg">
                    <div>
                      <p className="text-sm text-green-600 mb-1">제출 완료</p>
                      <p className="text-3xl font-bold text-green-900">{examStatistics.submittedCount}명</p>
                    </div>
                    <div className="w-16 h-16 bg-green-200 rounded-full flex items-center justify-center">
                      <svg className="w-8 h-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                      </svg>
                    </div>
                  </div>

                  <div className="flex items-center justify-between p-4 bg-indigo-50 rounded-lg">
                    <div>
                      <p className="text-sm text-indigo-600 mb-1">평균 정답 문제 수</p>
                      <p className="text-3xl font-bold text-indigo-900">{examStatistics.averageCorrectProblemCount.toFixed(1)}</p>
                    </div>
                    <div className="w-16 h-16 bg-indigo-200 rounded-full flex items-center justify-center">
                      <svg className="w-8 h-8 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
                      </svg>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* 문제별 통계 차트 */}
            <div className="bg-white border border-gray-200 rounded-lg p-6">
              <h3 className="text-lg font-semibold text-gray-800 mb-4">문제별 평균 정답 현황</h3>
              {statisticsLoading ? (
                <div className="flex justify-center items-center h-48">
                  <p className="text-gray-500">로딩 중...</p>
                </div>
              ) : examStatistics.problemStatistics.length > 0 ? (
                <>
                  <div className="h-80">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart
                        data={examStatistics.problemStatistics.map((problem) => ({
                          name: problem.problemTitle,
                          평균정답: parseFloat(problem.averageCorrectQuestionCount.toFixed(1)),
                          총문제수: problem.totalQuestionCount,
                          정답률: parseFloat(((problem.averageCorrectQuestionCount / problem.totalQuestionCount) * 100).toFixed(1))
                        }))}
                        margin={{ top: 20, right: 30, left: 20, bottom: 60 }}
                      >
                        <CartesianGrid strokeDasharray="3 3" />
                        <XAxis
                          dataKey="name"
                          angle={-45}
                          textAnchor="end"
                          height={100}
                          style={{ fontSize: '12px' }}
                        />
                        <YAxis />
                        <Tooltip
                          content={({ active, payload }) => {
                            if (active && payload && payload.length) {
                              return (
                                <div className="bg-white p-3 border border-gray-200 rounded-lg shadow-lg">
                                  <p className="font-semibold text-gray-800">{payload[0].payload.name}</p>
                                  <p className="text-sm text-blue-600">평균 정답: {payload[0].value}개</p>
                                  <p className="text-sm text-gray-600">총 문제: {payload[0].payload.총문제수}개</p>
                                  <p className="text-sm text-green-600">정답률: {payload[0].payload.정답률}%</p>
                                </div>
                              );
                            }
                            return null;
                          }}
                        />
                        <Legend />
                        <Bar dataKey="평균정답" fill="#3b82f6" radius={[8, 8, 0, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>

                  {/* 문제 타입별 상세 정보 */}
                  <div className="mt-6 grid grid-cols-1 md:grid-cols-2 gap-4">
                    {examStatistics.problemStatistics.map((problem) => {
                      const correctRate = (problem.averageCorrectQuestionCount / problem.totalQuestionCount) * 100;
                      const problemTypeLabel = {
                        CODE_REVIEW: "코드 리뷰",
                        INTENT: "의도 파악",
                        ASSIGNMENT: "과제",
                        DEBUG: "디버깅"
                      }[problem.problemType];

                      const typeColors = {
                        CODE_REVIEW: "bg-blue-100 text-blue-700",
                        INTENT: "bg-purple-100 text-purple-700",
                        ASSIGNMENT: "bg-green-100 text-green-700",
                        DEBUG: "bg-orange-100 text-orange-700"
                      };

                      return (
                        <div
                          key={problem.problemId}
                          className="bg-gradient-to-br from-gray-50 to-white border border-gray-200 rounded-lg p-4"
                        >
                          <div className="flex items-center gap-2 mb-2">
                            <span className={`px-2 py-1 text-xs font-semibold rounded-full ${typeColors[problem.problemType]}`}>
                              {problemTypeLabel}
                            </span>
                            <h4 className="text-sm font-semibold text-gray-800 flex-1">{problem.problemTitle}</h4>
                          </div>
                          <div className="flex items-center justify-between">
                            <div>
                              <p className="text-xs text-gray-500">
                                {problem.problemType === 'CODE_REVIEW' || problem.problemType === 'INTENT'
                                  ? `${problem.totalQuestionCount}개 질문`
                                  : `${problem.totalQuestionCount}개 테스트케이스`}
                              </p>
                            </div>
                            <div className="text-right">
                              <p className="text-lg font-bold text-blue-600">{problem.averageCorrectQuestionCount.toFixed(1)}</p>
                              <p className="text-xs text-gray-500">평균 정답</p>
                            </div>
                          </div>
                          <div className="mt-2">
                            <div className="w-full bg-gray-200 rounded-full h-2">
                              <div
                                className="bg-gradient-to-r from-blue-500 to-indigo-500 h-2 rounded-full transition-all"
                                style={{ width: `${correctRate}%` }}
                              ></div>
                            </div>
                            <p className="text-xs text-right text-gray-600 mt-1">{correctRate.toFixed(1)}%</p>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </>
              ) : (
                <div className="text-center text-gray-500 py-8">
                  문제가 없습니다.
                </div>
              )}
            </div>
          </>
        ) : (
          // 시험 시작 전 / 진행 중: 문제 목록 표시
          <div>
            {problems && problems.length > 0 ? (
              <div className="bg-white border border-gray-200 rounded-lg p-6">
                <h3 className="text-lg font-semibold text-gray-800 mb-4">등록된 문제 ({problems.length}개)</h3>
                <div className="space-y-3">
                  {problems.map((problem) => {
                    const problemTypeLabels: Record<string, string> = {
                      CODE_REVIEW: "코드 리뷰",
                      INTENT: "의도 파악",
                      ASSIGNMENT: "과제",
                      DEBUGGING: "디버깅"
                    };
                    const problemTypeLabel = problemTypeLabels[problem.problemType] || "알 수 없음";

                    const typeColorsMap: Record<string, string> = {
                      CODE_REVIEW: "bg-blue-100 text-blue-700 border-blue-200",
                      INTENT: "bg-purple-100 text-purple-700 border-purple-200",
                      ASSIGNMENT: "bg-green-100 text-green-700 border-green-200",
                      DEBUGGING: "bg-orange-100 text-orange-700 border-orange-200"
                    };
                    const typeColors = typeColorsMap[problem.problemType] || "bg-gray-100 text-gray-700 border-gray-200";

                    // 문제 타입별 세부 정보
                    let detailInfo = "";
                    if (problem.problemType === 'CODE_REVIEW' || problem.problemType === 'INTENT') {
                      detailInfo = `${problem.answers?.length || 0}개 질문`;
                    } else if (problem.problemType === 'DEBUGGING') {
                      detailInfo = `${problem.testCases?.length || 0}개 테스트케이스`;
                    } else if (problem.problemType === 'ASSIGNMENT') {
                      detailInfo = `${problem.fileStructures?.length || 0}개 파일`;
                    }

                    return (
                      <div
                        key={problem.problemId}
                        className="bg-gradient-to-br from-gray-50 to-white border border-gray-200 rounded-lg p-4 hover:shadow-md transition-shadow"
                      >
                        <div className="flex items-start gap-3">
                          <div className="flex-1">
                            <div className="flex items-center gap-2 mb-2">
                              <span className={`px-3 py-1 text-xs font-semibold rounded-full border ${typeColors}`}>
                                {problemTypeLabel}
                              </span>
                              <span className="text-xs text-gray-500">
                                {detailInfo}
                              </span>
                              <span className="text-xs text-gray-400">
                                {problem.language && `• ${problem.language}`}
                              </span>
                            </div>
                            <h4 className="text-sm font-medium text-gray-800">{problem.title}</h4>
                            {problem.description && (
                              <p className="text-xs text-gray-500 mt-1 line-clamp-2">{problem.description}</p>
                            )}
                          </div>
                        </div>
                      </div>
                    );
                  })}
                </div>
              </div>
            ) : (
              <div className="flex flex-col items-center justify-center py-16 space-y-4">
                <div className="w-24 h-24 bg-gray-100 rounded-full flex items-center justify-center">
                  <svg
                    className="w-12 h-12 text-gray-400"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      strokeLinecap="round"
                      strokeLinejoin="round"
                      strokeWidth={2}
                      d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
                    />
                  </svg>
                </div>
                <div className="text-center">
                  <h4 className="text-lg font-semibold text-gray-700 mb-2">
                    {test.examStatus === ExamStatus.IN_PROGRESS
                      ? "시험 진행 중"
                      : "등록된 문제가 없습니다"}
                  </h4>
                  <p className="text-sm text-gray-500">
                    {test.examStatus === ExamStatus.IN_PROGRESS
                      ? "시험이 종료되면 통계를 확인할 수 있습니다."
                      : "문제를 먼저 등록해주세요."}
                  </p>
                </div>
              </div>
            )}
          </div>
        )}

        <div className="mt-8 pt-6 border-t border-gray-200 text-right flex gap-3 justify-end">
          {test.examStatus === ExamStatus.CREATED && (
            <button
              onClick={() => {
                router.push(`/company/dashboard/create?examId=${test.id}`);
                onClose();
              }}
              className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-6 rounded-lg transition-colors duration-300"
            >
              문제 수정하기
            </button>
          )}
          {test.examStatus === ExamStatus.SCHEDULED && (
            <button
              onClick={() => {
                router.push(`/company/dashboard/${test.id}/candidates`);
                onClose();
              }}
              className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-6 rounded-lg transition-colors duration-300"
            >
              응시자 보기
            </button>
          )}
          {test.examStatus === ExamStatus.PREPARING && (
            <>
              <button
                onClick={() => {
                  router.push(`/company/dashboard/${test.id}/candidates`);
                  onClose();
                }}
                className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-6 rounded-lg transition-colors duration-300"
              >
                응시자 관리
              </button>
              <button
                onClick={() => {
                  router.push(`/company/dashboard/create?examId=${test.id}`);
                  onClose();
                }}
                className="bg-gray-600 hover:bg-gray-700 text-white font-bold py-2 px-6 rounded-lg transition-colors duration-300"
              >
                문제 수정하기
              </button>
              <button
                onClick={handleConfirmExam}
                disabled={isConfirming}
                className={`font-bold py-2 px-6 rounded-lg transition-colors duration-300 ${
                  isConfirming
                    ? "bg-gray-400 cursor-not-allowed text-white"
                    : "bg-orange-600 hover:bg-orange-700 text-white"
                }`}
              >
                {isConfirming ? "처리 중..." : "시험 확정하기"}
              </button>
            </>
          )}
          {test.examStatus === ExamStatus.IN_PROGRESS && (
            <button
              onClick={() => {
                router.push(`/company/dashboard/${test.id}/candidates`);
                onClose();
              }}
              className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-6 rounded-lg transition-colors duration-300"
            >
              응시자 보기
            </button>
          )}
          {test.examStatus === ExamStatus.GRADING && (
            <button
              onClick={handleViewDetail}
              className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-6 rounded-lg transition-colors duration-300"
            >
              채점 계속하기
            </button>
          )}
          {test.examStatus === ExamStatus.COMPLETED && (
            <button
              onClick={handleViewDetail}
              className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-6 rounded-lg transition-colors duration-300"
            >
              시험 상세 보러가기
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
