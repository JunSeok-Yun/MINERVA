"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Sparkles, ArrowUpRight } from "lucide-react";
import { PROBLEM_TYPE_INFO } from "@/features/problem/constants/problemTypeInfo";
import { CountUp } from "@/features/landing/components/CountUp";
import type { ProblemTypeKey } from "@/features/problem/constants/problemTypeInfo";
import Image from "next/image";
import { useAuthStore } from "@/features/auth/stores/useAuthStore";
import { useToast } from "@/hooks/use-toast";


export function Page1() {
  const router = useRouter();
  const { isLoggedIn } = useAuthStore();
  const { toast } = useToast();
  // 하드코딩된 통계
  const stats = {
    problemCount: 50,
    submissionCount: 100,
  };

  // 선택된 문제 타입 상태
  const [selectedType, setSelectedType] = useState<ProblemTypeKey>("debugging");

  // 문제 타입별 배경색 (형광색, 지금 라임색과 같은 밝기/진하기)
  const problemColors: Record<ProblemTypeKey, string> = {
    debugging: "#FF8787", // 빨간색 형광
    assignment: "#74C0FC", // 파란색 형광
    "review-weakness": "#FFA94D", // 오렌지색 형광
    "review-intent": "#DA77F2", // 보라색 형광
  };

  // 버튼 레이블
  const buttonLabels: Record<ProblemTypeKey, string> = {
    debugging: "디버깅 테스트",
    assignment: "과제 테스트",
    "review-weakness": "코드 리뷰 테스트",
    "review-intent": "의도 서술 테스트",
  };

  // 문제 출제하기 버튼 클릭 핸들러
  const handleCreateProblem = () => {
    if (!isLoggedIn) {
      toast({
        title: "로그인이 필요합니다",
        description: "문제를 출제하기 위해서는 로그인이 필요합니다.",
      });
      return;
    }
    router.push("/auth/learner/myproblem/created");
  };

  return (
    <div className="min-h-screen bg-white p-6 sm:p-8 md:p-12 lg:p-16 xl:p-20">
      <div className="max-w-7xl mx-auto">
        {/* 2x2 Grid 레이아웃 */}
        <div className="space-y-8 lg:space-y-12">
          {/* Row 1: 타이포그래피 (80%) + Welcome 카드 (20%) */}
          <div className="grid grid-cols-1 lg:grid-cols-[3fr_1fr] gap-6 lg:gap-10">
            {/* 메인 타이포그래피 - 정확히 2줄 */}
            <div className="flex flex-col justify-center font-pretendard">
              <h1 className="text-6xl sm:text-5xl md:text-6xl lg:text-7xl font-extralight leading-[0.85] tracking-tight mb-6 whitespace-nowrap">
                코드 너머의 역량을 검증하다.
              </h1>
              <h1 className="text-6xl sm:text-5xl md:text-6xl lg:text-7xl font-extralight leading-[0.85] tracking-tight mb-6 whitespace-nowrap">
                Minerva
              </h1>
            </div>

            {/* Welcome 카드 (고정 높이) */}
            <div className="bg-black rounded-3xl lg:rounded-[2.5rem] p-5 lg:p-7 text-white flex flex-col justify-between ">
              <div className="flex items-start justify-between">
                <h1 className="text-3xl font-bold font-inter">Minerva</h1>
              </div>
              <p className="text-xs lg:text-sm leading-relaxed">
                코드 너머의 실력을 검증하고 향상시키는 개발자 역량 평가
                플랫폼입니다.
              </p>
            </div>
          </div>

          {/* Row 2: 이미지+통계 (30%) + Flexible 카드 (70%) */}
          <div className="grid grid-cols-1 lg:grid-cols-[3fr_7fr] gap-6 lg:gap-10">
            {/* 좌측: 이미지 + 통계 */}
            <div className="flex flex-col h-full gap-6 lg:gap-0">
              {/* 이미지 카드 (올빼미) */}
              <div className=" rounded-3xl lg:rounded-[2.5rem]  flex items-center justify-center max-w-md flex-1">
                <video
                  className="text-[80px] lg:text-[100px] xl:text-[120px] leading-none select-none"
                  src="/owl.mp4"
                  width={240}
                  height={240}
                  autoPlay
                  loop
                  muted
                  playsInline
                />
              </div>

              {/* 통계 카드 */}
              <div className="grid grid-cols-2 gap-5 lg:gap-6 max-w-md">
                {/* 문제 개수 */}
                <div className="bg-white border-[3px] border-black rounded-3xl lg:rounded-[2.5rem] p-6 lg:p-8 flex flex-col items-center justify-center">
                  <div className="text-4xl lg:text-5xl font-bold mb-2">
                    <CountUp end={stats.problemCount} duration={2000} />
                  </div>
                  <div className="text-sm lg:text-base text-gray-600">문제</div>
                </div>

                {/* 제출 개수 */}
                <div className="bg-black rounded-3xl lg:rounded-[2.5rem] p-6 lg:p-8 flex flex-col items-center justify-center">
                  <div className="text-4xl lg:text-5xl font-bold text-white mb-2">
                    <CountUp end={stats.submissionCount} duration={3000} />
                  </div>
                  <div className="text-sm lg:text-base text-white/70">제출</div>
                </div>
              </div>
            </div>

            {/* 우측: Flexible 카드 (인터랙티브) */}
            <div
              className="rounded-3xl lg:rounded-[2.5rem] p-8 lg:p-10 xl:p-12 flex flex-col min-h-[100px] transition-colors duration-300"
              style={{ backgroundColor: problemColors[selectedType] }}
            >
              {/* 문제 타입 버튼들 */}
              <div className="flex justify-between items-start mb-8">
                <div className="flex flex-wrap gap-2.5">
                  {(Object.keys(PROBLEM_TYPE_INFO) as ProblemTypeKey[]).map(
                    (type) => (
                      <button
                        key={type}
                        onClick={() => setSelectedType(type)}
                        className={`px-5 py-2.5 rounded-full text-sm font-medium transition-all duration-200 cursor-pointer ${
                          selectedType === type
                            ? "bg-black text-white scale-105"
                            : "bg-white/50 text-black hover:bg-white/70"
                        }`}
                      >
                        {buttonLabels[type]}
                      </button>
                    )
                  )}
                </div>

                {/* 문제 출제하기 버튼 (오른쪽 끝) */}
                <button
                  onClick={handleCreateProblem}
                  className="px-5 py-2.5 rounded-full text-sm font-medium transition-all duration-200 bg-white/50 text-black hover:bg-white/70 cursor-pointer"
                >
                  문제 출제하기
                </button>
              </div>

              {/* 2열 레이아웃: 제목+구분선+설명(1열) + 화살표(2열) */}
              <div className="grid grid-cols-[1fr_auto] gap-8 lg:gap-12 flex-1">
                {/* 1열: 제목 + 구분선 + 설명 */}
                <div className="flex flex-col">
                  {/* 선택된 문제 종류 제목 */}
                  <h2 className="text-5xl lg:text-6xl xl:text-6xl font-medium mb-8 leading-tight font-pretendard">
                    {buttonLabels[selectedType]}
                  </h2>

                  {/* 구분선 (1열에만) */}
                  <div className="border-t-2 border-black/20 mb-8"></div>

                  {/* 선택된 문제 종류 설명 */}
                  <div className="space-y-6">
                    <div>
                      <h3 className="font-bold text-lg lg:text-xl mb-1.5">
                        {PROBLEM_TYPE_INFO[selectedType].description}
                      </h3>
                      <p className="text-sm lg:text-base text-gray-800 leading-relaxed">
                        {PROBLEM_TYPE_INFO[selectedType].subDescription}
                      </p>
                    </div>
                  </div>
                </div>

                {/* 2열: 화살표 버튼 (크게) */}
                <div className="flex items-center justify-center">
                  <Link
                    href={`/practice/problems/${selectedType}`}
                    className="transition-all duration-300 ease-out
                               hover:-translate-y-3 hover:scale-110
                               cursor-pointer group"
                  >
                    <div className="p-3 lg:p-4 rounded-full bg-black/5 group-hover:bg-black/15 transition-colors duration-300">
                      <ArrowUpRight className="w-16 lg:w-20 xl:w-24 h-16 lg:h-20 xl:h-24 stroke-[2] transition-transform duration-300 group-hover:rotate-12" />
                    </div>
                  </Link>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
