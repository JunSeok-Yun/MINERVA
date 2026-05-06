import SolvingHeader from "@/components/solvingHeader/SolvingHeader";
import { ProblemType } from "@/features/problem/types/problemTypes";

interface SolvingLayoutProps {
  children: React.ReactNode;
    params: Promise<{                   // 동적 세그먼트가 있으면 자동으로 받음
        problemType: string;            // Next.js는 항상 string으로 전달
        problemId: string;              // Next.js는 항상 string으로 전달
    }>;
}

export default async function SolvingLayout({
  children,
  params
}: SolvingLayoutProps) {
   const { problemType, problemId } = await params;

  return (
    <div className="flex flex-col h-full overflow-hidden">
      <SolvingHeader
        problemType={problemType as ProblemType}
        problemId={problemId}
      />
      <div className="flex-1 min-h-0">
        {children}
      </div>
    </div>
  );
}
