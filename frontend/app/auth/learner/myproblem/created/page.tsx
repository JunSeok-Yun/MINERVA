"use client";

import { useRouter } from "next/navigation";
import { Plus } from "lucide-react";
import { useMyProblems } from "@/features/problem/hooks/useMyProblems";
import Pagination from "@/features/problem/components/myProblems/Pagination";
import ProblemCard from "@/features/problem/components/myProblems/ProblemCard";
import Image from "next/image";

export default function CreatedProblemsPage() {
  const router = useRouter();
  const {
    problems,
    pagination,
    isLoading,
    error,
    goToPage,
    nextPage,
    prevPage,
  } = useMyProblems();

  const handleProblemClick = (problemId: string) => {
    // TODO: 상세 페이지 또는 수정 페이지로 이동
    console.log("문제 클릭:", problemId);
    // router.push(`/auth/learner/mypage/problems/${problemId}`);
  };

  if (error) {
    return (
      <div className="flex items-center justify-center min-h-[400px]">
        <div className="text-center">
          <p className="text-red-600 text-lg mb-4">
            문제를 불러오는 중 오류가 발생했습니다.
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

  return (
    <div className="max-w-7xl mx-auto py-8 px-4 sm:px-6 lg:px-8">
      {/* 헤더 - 랜딩 페이지 스타일 */}
      <div className="grid grid-cols-1 lg:grid-cols-[3fr_1fr] gap-6 lg:gap-10 mb-12">
        {/* 좌측: 타이포그래피 */}
        <div className="flex flex-col justify-center font-pretendard">
          <h1 className="text-6xl sm:text-5xl md:text-6xl lg:text-7xl font-extralight leading-[0.85] tracking-tight mb-6">
            내가 만든 문제
          </h1>
          <p className="text-muted-foreground text-lg">
            총 {pagination.totalElements}개의 문제를 만들었습니다
          </p>
        </div>

        {/* 우측: 통계 카드 + 문제 만들기 버튼 */}
        <div className="flex flex-col gap-4">
          {/* 통계 카드 (검정색) */}
          <div className="bg-black rounded-3xl lg:rounded-[2.5rem] p-5 lg:p-7 text-white flex flex-col justify-between">
            <div className="flex items-start justify-between">
              <h2 className="text-3xl font-bold font-inter">Problems</h2>
            </div>
            <div className="mt-auto">
              <div className="text-5xl lg:text-6xl font-bold mb-2">
                {pagination.totalElements}
              </div>
              <p className="text-white/70 text-sm lg:text-base">문제</p>
            </div>
          </div>

          {/* 문제 만들기 버튼 */}
          <button
            onClick={() => router.push("/auth/learner/myproblem/create")}
            className="
              w-full
              px-6 py-4
              bg-white border-[3px] border-black
              rounded-3xl lg:rounded-[2.5rem]
              text-lg font-bold
              hover:-translate-y-2 hover:scale-105
              transition-all duration-300
              shadow-sm hover:shadow-md
              flex items-center justify-center gap-2
            "
          >
            <Plus className="w-5 h-5" />
            문제 만들기
          </button>
        </div>
      </div>

      {/* 로딩 상태 */}
      {isLoading ? (
        <div className="flex flex-col items-center justify-center min-h-[400px]">
          <div className="text-8xl mb-4 animate-bounce">🦉</div>
          <p className="text-2xl font-bold text-gray-900">
            문제를 불러오는 중...
          </p>
          <p className="text-gray-600 mt-2">잠시만 기다려주세요</p>
        </div>
      ) : problems.length === 0 ? (
        // 빈 상태 - 랜딩 페이지 스타일
        <div className="bg-white border-[3px] border-black rounded-3xl lg:rounded-[2.5rem] p-12 lg:p-16 text-center">
          
            <Image
              src="/owl.png"
              alt="Minerva Logo"
              width={200}
              height={120}
              priority
              className="object-contain mx-auto mb-8"
              unoptimized={true} // 투명 배경 제거 막기위해
            />
          <h2 className="text-4xl lg:text-5xl font-bold mb-4 text-gray-900">
            첫 번째 문제를 만들어보세요
          </h2>
          <p className="text-muted-foreground text-lg mb-8 max-w-md mx-auto">
            당신의 지식을 문제로 만들어 다른 사람들과 공유하세요
          </p>

          <button
            onClick={() => router.push("/auth/learner/myproblem/create")}
            className="
              px-8 py-4
              bg-black text-white
              rounded-full
              text-lg font-medium
              hover:-translate-y-2 hover:scale-105
              transition-all duration-300
              shadow-sm hover:shadow-md
            "
          >
            문제 만들기
          </button>
        </div>
      ) : (
        // 문제 목록 - 카드 그리드
        <>
          {/* 카드 그리드 */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
            {problems.map((problem) => (
              <ProblemCard
                key={problem.problemId}
                problem={problem}
                onClick={() => handleProblemClick(problem.problemId)}
              />
            ))}
          </div>

          {/* 페이지네이션 */}
          {pagination.totalPages > 1 && (
            <Pagination
              currentPage={pagination.currentPage}
              totalPages={pagination.totalPages}
              hasNext={pagination.hasNext}
              hasPrevious={pagination.hasPrevious}
              onPageChange={goToPage}
              onNext={nextPage}
              onPrev={prevPage}
            />
          )}
        </>
      )}
    </div>
  );
}
