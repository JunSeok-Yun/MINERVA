/**
 * Markdown 렌더링 컴포넌트
 *
 * react-markdown을 사용하여 문제 설명 등을 렌더링합니다.
 * globals.css의 .markdown-content 스타일을 적용합니다.
 */

import ReactMarkdown from "react-markdown";
import { cn } from "@/lib/utils";

interface MarkdownRendererProps {
  /** 렌더링할 Markdown 콘텐츠 */
  content: string;
  /** 추가 CSS 클래스 */
  className?: string;
}

export function MarkdownRenderer({ content, className }: MarkdownRendererProps) {
  return (
    <div className={cn("markdown-content", className)}>
      <ReactMarkdown>
        {content}
      </ReactMarkdown>
    </div>
  );
}
