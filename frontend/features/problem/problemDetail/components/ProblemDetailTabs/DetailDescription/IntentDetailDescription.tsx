import type { IntentQuestion } from "../../../api/DetailDescription/DetailDescriptionApiTypes";
import { CodeEditor } from "@/features/problem/components/codeEditor";
import { MarkdownRenderer } from "@/components/ui/markdown-renderer";

interface IntentDetailDescriptionProps {
  description: string;
  content: string;
  highlights: IntentQuestion[];
  language?: string;
}

export function IntentDetailDescription({
  description,
  content,
  language = "java",
}: IntentDetailDescriptionProps) {

  return (
    <div className="space-y-8">
      {/* 문제 설명 제목 */}
      <h2 className="text-2xl font-bold text-foreground">문제</h2>

      {/* 설명 텍스트 - Markdown 렌더링 */}
      <MarkdownRenderer content={description} />

      {/* 코드 */}
      <div>
        <h2 className="text-2xl font-bold text-foreground">코드</h2>
        {/* 코드 에디터 */}
        <div className="mt-4">
          <CodeEditor 
            variant="problem-description"
            code={content}
            language={language}
            height="500px"
          />
        </div>
      </div>

      {/* 질문 목록 표시? */}
    </div>
  );
}
