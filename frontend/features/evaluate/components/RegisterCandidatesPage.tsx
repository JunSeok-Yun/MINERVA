"use client";

import { useState, useEffect } from "react";
import { useRouter, useParams } from "next/navigation";
import { ArrowLeft } from "lucide-react";
import CandidateSection from "@/features/evaluate/components/create/CandidateSection";
import { Candidate } from "@/features/evaluate/components/create/types";
import { ExamStatus, Test } from "@/features/evaluate/types/evaluateTypes";
import { registerCandidates } from "@/features/auth/api/authApi";
import { getCandidates, getExamById } from "@/features/evaluate/api/examApi";
import { useQueryClient } from "@tanstack/react-query";

export default function RegisterCandidatesPage() {
  const router = useRouter();
  const params = useParams();
  const testId = params.testId as string;
  const queryClient = useQueryClient();
  const [candidates, setCandidates] = useState<Candidate[]>([]);
  const [testName, setTestName] = useState("");
  const [isReadOnly, setIsReadOnly] = useState(false);

  useEffect(() => {
    const loadData = async () => {
      // React Query 캐시에서 시험 정보 찾기
      const activeExams = queryClient.getQueryData<Test[]>(["exams", "active"]);
      const preparedExams = queryClient.getQueryData<Test[]>(["exams", "prepared"]);
      const completedExams = queryClient.getQueryData<Test[]>(["exams", "completed"]);

      let cachedTest = activeExams?.find((t) => t.id === testId) ||
                       preparedExams?.find((t) => t.id === testId) ||
                       completedExams?.find((t) => t.id === testId);

      if (cachedTest) {
        // 캐시에서 찾은 경우
        setTestName(cachedTest.name);

        const examStatus = cachedTest.examStatus;
        const readOnly = examStatus === ExamStatus.SCHEDULED ||
                        examStatus === ExamStatus.IN_PROGRESS ||
                        examStatus === ExamStatus.GRADING ||
                        examStatus === ExamStatus.COMPLETED;
        setIsReadOnly(readOnly);
      } else {
        // 캐시에 없으면 API 호출 (fallback)
        try {
          const examResponse = await getExamById(testId);

          if (examResponse?.data) {
            setTestName(examResponse.data.examTitle);

            // getExamById는 examStatus를 반환하지 않을 수 있으므로
            // 안전하게 처리
            const examStatus = examResponse.data.examStatus;
            if (examStatus) {
              const readOnly = examStatus === ExamStatus.SCHEDULED ||
                              examStatus === ExamStatus.IN_PROGRESS ||
                              examStatus === ExamStatus.GRADING ||
                              examStatus === ExamStatus.COMPLETED;
              setIsReadOnly(readOnly);
            }
          }
        } catch (error) {
          console.error("시험 정보 조회 실패:", error);
        }
      }

      // API로 등록된 응시자 목록 가져오기
      try {
        const response = await getCandidates(testId);
        const candidateList = response.data.candidates || [];

        const convertedCandidates: Candidate[] = candidateList.map((c, index) => ({
          id: `${c.email}-${index}`, // id는 이메일과 인덱스로 생성
          name: c.name,
          email: c.email,
          error: ""
        }));
        setCandidates(convertedCandidates);
      } catch (error) {
        console.error("응시자 목록 조회 실패:", error);
        // 에러 시 빈 배열로 유지
      }
    };

    if (testId) {
      loadData();
    }
  }, [testId]);

  const handleSubmit = async () => {
  if (candidates.length === 0) {
    alert("최소 1명 이상의 응시자를 등록해주세요.");
    return;
  }

  const request = {
    examId: testId,
    candidates: candidates.map(c => ({
      name: c.name,
      email: c.email
    })),
  };

  try {
    const result = await registerCandidates(request);

    if(result.failCount > 0){
      const failureMap = new Map(result.failures.map(f => [f.index - 1, f.reason]));
      const failedCandidates = candidates
        .map((candidate, idx) =>{
          const reason = failureMap.get(idx);
          return reason ? {...candidate, error: reason}: null;
        })
        .filter((candidate): candidate is Candidate => candidate !== null);

        setCandidates(failedCandidates); // 성공한 지원자는 목록에서 제거
        alert(`${result.successCount}명 등록 완료, 실패한 항목은 사유를 표시해 두었습니다.`);
        return;
    }

    alert(`${result.successCount}명의 응시자가 성공적으로 등록되었습니다!`);

    // prepared 탭 데이터 다시 가져오기
    queryClient.invalidateQueries({ queryKey: ["exams", "prepared"] });

    router.push('/company/dashboard');

  } catch (err) {
    console.error(err);
    alert("응시자 등록 중 오류가 발생했습니다.");
  }
};


  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white shadow-sm sticky top-0 z-10">
        <nav className="container mx-auto px-6 py-4 flex items-center">
          <button
            onClick={() => router.back()}
            className="mr-4 p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <ArrowLeft className="w-5 h-5 text-gray-600" />
          </button>
          <div>
            <div className="text-xl font-bold text-gray-800">
              {isReadOnly ? "응시자 보기" : "응시자 등록"}
            </div>
            <div className="text-sm text-gray-500">{testName}</div>
          </div>
        </nav>
      </header>

      <main className="container mx-auto px-6 py-10 max-w-4xl">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900 mb-2">
            {isReadOnly ? "등록된 응시자 목록" : "시험 응시자 등록"}
          </h1>
          <p className="text-sm text-gray-600">
            {isReadOnly
              ? ""
              : "CSV 파일을 업로드하여 응시자를 일괄 등록할 수 있습니다."}
          </p>
        </div>

        <CandidateSection
          candidates={candidates}
          onCandidatesChange={setCandidates}
          readOnly={isReadOnly}
        />

        {/* 하단 액션 버튼 */}
        <div className="mt-6 flex justify-end">
          {isReadOnly ? (
            <button
              onClick={() => router.back()}
              className="px-6 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg transition-colors"
            >
              확인
            </button>
          ) : (
            <>
              <button
                onClick={() => router.back()}
                className="px-6 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors mr-3"
              >
                취소
              </button>
              <button
                onClick={handleSubmit}
                disabled={candidates.length === 0}
                className={`px-6 py-2 rounded-lg transition-colors ${
                  candidates.length > 0
                    ? "bg-blue-600 hover:bg-blue-700 text-white"
                    : "bg-gray-300 text-gray-500 cursor-not-allowed"
                }`}
              >
                등록 완료 ({candidates.length}명)
              </button>
            </>
          )}
        </div>
      </main>
    </div>
  );
}
