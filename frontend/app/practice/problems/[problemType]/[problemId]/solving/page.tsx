// 문제 풀이 페이지
import { ProblemSolving } from "@/features/problem/problemSolving/components/ProblemSolving";
import type { ProblemType } from "@/features/problem/types/problemTypes";

interface ProblemSolvingPageProps {
  params: Promise<{
    problemType: ProblemType;
    problemId: string;
  }>;
}

export default async function ProblemSolvingPage({
  params,
}: ProblemSolvingPageProps) {
  const { problemType, problemId } = await params;

  return (
    <ProblemSolving
      problemType={problemType}
      problemId={problemId}
    />
  );
}
