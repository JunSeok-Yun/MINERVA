"use client";

import { use, useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { useTestById } from "@/features/evaluate/hooks/useTests";
import { Question } from "@/features/evaluate/types/evaluateTypes";
import { Candidate, GradingStatus } from "@/features/evaluate/types/gradingTypes";
import { getCandidatesList } from "@/features/evaluate/api/gradingApi";
import PassFailChart from "@/features/evaluate/components/PassFailChart";
import ScoreDistributionChart from "@/features/evaluate/components/ScoreDistributionChart";

export default function TestDetailPage({ params }: { params: Promise<{ testId: string }> }) {
  const router = useRouter();
  const resolvedParams = use(params);
  const { test, isPending } = useTestById(resolvedParams.testId);
  const [selectedQuestion, setSelectedQuestion] = useState<Question | null>(null);
  const [candidates, setCandidates] = useState<Candidate[]>([]);
  const [candidatesLoading, setCandidatesLoading] = useState(true);

  // 첫 번째 문제를 기본 선택
  useEffect(() => {
    if (test && test.questions.length > 0 && test.questions[0].statistics) {
      setSelectedQuestion(test.questions[0]);
    }
  }, [test]);

  // 응시자 목록 조회
  useEffect(() => {
    const fetchCandidates = async () => {
      try {
        setCandidatesLoading(true);
        const examId = resolvedParams.testId.replace('test-', '');
        const data = await getCandidatesList(examId);
        setCandidates(data.candidates);
      } catch (error) {
        console.error('Failed to fetch candidates:', error);
      } finally {
        setCandidatesLoading(false);
      }
    };

    if (resolvedParams.testId) {
      fetchCandidates();
    }
  }, [resolvedParams.testId]);

  if (isPending) {
    return (
      <div className="min-h-screen bg-gray-50">
        <main className="container mx-auto px-6 py-10">
          <p className="text-gray-500">로딩 중...</p>
        </main>
      </div>
    );
  }

  if (!test) {
    return (
      <div className="min-h-screen bg-gray-50">
        <main className="container mx-auto px-6 py-10">
          <p className="text-red-500">시험을 찾을 수 없습니다.</p>
        </main>
      </div>
    );
  }

  const handleQuestionClick = (question: Question) => {
    setSelectedQuestion(question);
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-10 max-w-6xl">
        {/* 상단 카드 */}
        <div className="bg-white rounded-xl shadow-md p-6 mb-6">
          <h1 className="text-2xl font-bold text-gray-900 mb-4">{test.name}</h1>
          <div className="space-y-2 text-sm text-gray-600">
            <p>
              <span className="font-medium">시험 시간:</span> {test.startTime} ~ {test.endTime}
            </p>
            <p>
              <span className="font-medium">응시자:</span> {test.candidates}명
            </p>
            <p>
              <span className="font-medium">채점 완료율:</span>{" "}
              <span
                className={`font-bold ${
                  test.completionRate === 100 ? "text-green-600" : "text-blue-600"
                }`}
              >
                {test.completionRate}%
              </span>
            </p>
          </div>
        </div>

        {/* 문제 통계 섹션 */}
        <div className="bg-white rounded-xl shadow-md p-6 mb-6">
          <h2 className="text-xl font-bold text-gray-900 mb-6">문제별 통계</h2>
          {test.questions.some((q) => q.statistics) ? (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
              <div>
                <h3 className="text-lg font-semibold text-gray-800 mb-4">문제 목록</h3>
                <ul className="space-y-3 text-sm">
                  {test.questions.map((question) => (
                    <li
                      key={question.id}
                      onClick={() => question.statistics && handleQuestionClick(question)}
                      className={`flex justify-between items-center p-3 rounded-md transition-all ${
                        question.statistics
                          ? selectedQuestion?.id === question.id
                            ? "bg-blue-100 outline outline-2 outline-blue-500 cursor-pointer"
                            : "bg-gray-50 hover:bg-gray-100 cursor-pointer"
                          : "bg-gray-100 cursor-not-allowed opacity-50"
                      }`}
                    >
                      <span
                        className={`${
                          selectedQuestion?.id === question.id
                            ? "text-blue-900 font-medium"
                            : "text-gray-700"
                        }`}
                      >
                        {question.title}
                      </span>
                      <span className="text-xs font-semibold text-gray-500 bg-gray-200 px-2 py-1 rounded-full">
                        {question.type}
                      </span>
                    </li>
                  ))}
                </ul>
              </div>

              <div>
                <h3 className="text-lg font-semibold text-gray-800 mb-4">
                  응시자 통계
                  {selectedQuestion && (
                    <span className="text-sm font-normal text-gray-500 ml-2">
                      (문제 {selectedQuestion.id})
                    </span>
                  )}
                </h3>
                {selectedQuestion && selectedQuestion.statistics ? (
                  <div className="space-y-6">
                    <div>
                      <p className="text-sm text-gray-600">
                        평균 정답 개수:{" "}
                        <span className="font-bold text-lg text-blue-600">
                          {selectedQuestion.statistics.averageScore}
                        </span>{" "}
                        / {selectedQuestion.solutionReviews?.length || 0}
                      </p>
                    </div>

                    <div>
                      <h4 className="text-md font-medium text-gray-700 mb-2">
                        정답/오답 현황
                      </h4>
                      <div className="h-48 w-full flex justify-center items-center">
                        <PassFailChart
                          passCount={selectedQuestion.statistics.correctCount}
                          failCount={selectedQuestion.statistics.incorrectCount}
                        />
                      </div>
                    </div>

                    <div>
                      <h4 className="text-md font-medium text-gray-700 mb-2">점수 분포</h4>
                      <div className="h-48 w-full flex justify-center items-center">
                        <ScoreDistributionChart
                          scoreDistribution={selectedQuestion.statistics.scoreDistribution}
                        />
                      </div>
                    </div>
                  </div>
                ) : (
                  <div className="flex flex-col items-center justify-center h-64 text-gray-400">
                    <p className="text-sm">문제를 선택해주세요</p>
                  </div>
                )}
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
                  아직 채점이 완료되지 않았습니다
                </h4>
                <p className="text-sm text-gray-500">
                  아래 응시자 목록에서 채점을 진행해주세요.
                </p>
              </div>
            </div>
          )}
        </div>

        {/* 응시자 목록 */}
        <div className="bg-white rounded-xl shadow-md overflow-hidden">
          <div className="p-6 border-b border-gray-200">
            <h2 className="text-xl font-bold text-gray-900">응시자 목록</h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    이름
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    이메일
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    제출 시간
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    정답 개수
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    상태
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    작업
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {candidatesLoading ? (
                  <tr>
                    <td colSpan={6} className="px-6 py-4 text-center text-sm text-gray-500">
                      로딩 중...
                    </td>
                  </tr>
                ) : candidates.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="px-6 py-4 text-center text-sm text-gray-500">
                      응시자가 없습니다.
                    </td>
                  </tr>
                ) : (
                  candidates.map((candidate) => (
                    <tr key={candidate.candidateId} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                        {candidate.candidateName}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {candidate.candidateEmail}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {candidate.submittedAt}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                        <span className="font-semibold">
                          {candidate.correctProblemCount}/{candidate.totalProblemCount}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="flex items-center gap-2">
                          {candidate.gradingStatus === GradingStatus.GRADED ? (
                            <>
                              <span className="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-green-100 text-green-800">
                                채점 완료
                              </span>
                              {candidate.passed !== null && (
                                <span
                                  className={`inline-flex px-2 py-1 text-xs font-semibold rounded-full ${
                                    candidate.passed
                                      ? "bg-blue-100 text-blue-800"
                                      : "bg-red-100 text-red-800"
                                  }`}
                                >
                                  {candidate.passed ? "PASS" : "FAIL"}
                                </span>
                              )}
                            </>
                          ) : candidate.gradingStatus === GradingStatus.GRADING ? (
                            <span className="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-orange-100 text-orange-800">
                              채점 중
                            </span>
                          ) : (
                            <span className="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-yellow-100 text-yellow-800">
                              채점 대기
                            </span>
                          )}
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm">
                        <button
                          onClick={() =>
                            router.push(
                              `/company/dashboard/${resolvedParams.testId}/grade/c${candidate.candidateId}`
                            )
                          }
                          className={`font-medium py-1.5 px-4 rounded-md transition-colors duration-200 ${
                            candidate.gradingStatus === GradingStatus.PENDING
                              ? "bg-blue-600 hover:bg-blue-700 text-white"
                              : candidate.gradingStatus === GradingStatus.GRADING
                                ? "bg-orange-600 hover:bg-orange-700 text-white"
                                : "bg-gray-600 hover:bg-gray-700 text-white"
                          }`}
                        >
                          {candidate.gradingStatus === GradingStatus.PENDING
                            ? "채점 하기"
                            : candidate.gradingStatus === GradingStatus.GRADING
                              ? "채점 계속하기"
                              : "채점 완료"}
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </main>
    </div>
  );
}
