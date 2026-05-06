import { MarkdownRenderer } from "@/components/ui/markdown-renderer";

interface ProblemSolvingDescriptionProps {
  description?: string;
}

export function ProblemSolvingDescription({ description }: ProblemSolvingDescriptionProps) {
  return (
    <div>
      {/* 제목 */}

      {/* 내용 - Markdown 렌더링 */}
      <MarkdownRenderer
        content={description || "문제 설명이 없습니다."}
        className="text-muted-foreground"
      />
    </div>
  );
}