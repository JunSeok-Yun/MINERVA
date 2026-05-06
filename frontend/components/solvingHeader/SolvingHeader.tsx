"use client";

import { Moon, Sun, HelpCircle, ChevronRight } from "lucide-react";
import { Button } from "@/components/ui/button";
import { useProblemDetail } from "@/features/problem/problemDetail/hooks/useDetailDescription";
// import { useDarkMode } from "@/lib/hooks/useDarkMode"; // 다크모드 훅
import { ProblemType } from "@/features/problem/types/problemTypes";
import { PROBLEM_TYPE_INFO } from "@/features/problem/constants/problemTypeInfo";
import { useRouter } from "next/navigation";
import Link from "next/link";
import Image from "next/image";

interface SolvingHeaderProps {
  problemType: ProblemType; // "debugging | assignment | review-weakness | review-intent"
  problemId: string;
}

export default function SolvingHeader({
  problemType,
  problemId,
}: SolvingHeaderProps) {
  const router = useRouter();
  // const { isDark, toggleDarkMode } = useDarkMode();

  // 캐싱해놓은 문제 정보 불러오기
  const { data, isPending, error } = useProblemDetail(problemType, problemId);

  // 로딩, 에러 처리
  // 나중에 실제 로딩, 에러 컴포넌트로 교체
  if (isPending) return <div></div>;
  if (error || !data) return <div></div>;

  // 라우터 처리
  const handleRouting = (param: string) => {
    switch (param) {
      case "Main":
        router.push(`/`);
        break;

      case "problemList":
        router.push(`/practice/problems/${problemType}`);
        break;
      case "problemDetail":
        router.push(`/practice/problems/${problemType}/${problemId}`);
        break;
    }
  };

  return (
    <header className="bg-white/60 backdrop-blur-md border-b border-border/30">
      <div className="flex items-center justify-between h-14 px-4">
        {/* 왼쪽: Logo + Breadcrumb */}
        <div className="flex items-center gap-4">
          <Link href="/" className="flex items-center">
            <Image
              src="/LOGO.png"
              alt="Minerva Logo"
              width={120}
              height={40}
              priority
              className="object-contain"
              unoptimized={true} // 투명 배경 제거 막기위해
            />
          </Link>

          <div className="flex items-center gap-2 text-sm">
            {/* 문제 목록 */}
            <button
              onClick={() => handleRouting("problemList")}
              className="cursor-pointer text-foreground/70 hover:text-foreground transition-all duration-200 link-underline px-2 py-1 rounded hover:bg-accent/50"
            >
              {PROBLEM_TYPE_INFO[problemType]?.name || "문제"}
            </button>

            <ChevronRight className="w-3.5 h-3.5 text-foreground/40" />

            {/* 문제 상세 */}
            <button
              onClick={() => handleRouting("problemDetail")}
              className="cursor-pointer text-foreground/70 hover:text-foreground transition-all duration-200 link-underline px-2 py-1 rounded hover:bg-accent/50 max-w-[250px] truncate"
              title={`${data.problemNo}. ${data.title}`}
            >
              {data.problemNo}. {data.title}
            </button>

            <ChevronRight className="w-3.5 h-3.5 text-foreground/40" />

            {/* 문제 풀이 (현재 페이지) */}
            <span className="text-foreground font-semibold px-2 py-1 bg-accent/30 rounded">
              문제 풀이
            </span>
          </div>
        </div>

        {/* 오른쪽: 다크모드 토글 + 도움말 */}
        {/* <div className="flex items-center gap-2"> */}
          {/* <Button
            variant="ghost"
            size="icon"
            // 다크모드는 나중에 구현
            // onClick={toggleDarkMode}
            aria-label="다크모드 토글"
          >
            <Moon className="h-5 w-5" />
            {isDark ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
          </Button> */}
          {/* <Button variant="ghost" size="sm">
            도움말
          </Button> */}
        {/* </div> */}
      </div>
    </header>
  );
}
