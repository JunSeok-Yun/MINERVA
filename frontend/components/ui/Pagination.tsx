"use client";

import { ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "./button";

// Props 타입 정의 (Discriminated Union)
interface OffsetPaginationProps {
  mode: "offset";
  currentPage: number; // 0부터 시작
  totalPages: number;
  onPageChange: (page: number) => void;
}

interface CursorPaginationProps {
  mode: "cursor";
  hasNext: boolean;
  hasPrevious: boolean;
  onPrevious: () => void;
  onNext: () => void;
}

export type PaginationProps = OffsetPaginationProps | CursorPaginationProps;

/**
 * 페이지 번호 배열 계산 (Offset 모드)
 * 현재 페이지 중심 ±3, 최대 7개 표시, 중간 생략 없음
 */
function getPageNumbers(current: number, total: number): number[] {
  const maxButtons = 7;
  const halfWindow = 3; // (7-1)/2

  let start = Math.max(0, current - halfWindow);
  let end = Math.min(total - 1, current + halfWindow);

  // 양 끝 조정 (7개 미만일 때 채우기)
  const displayCount = end - start + 1;
  if (displayCount < maxButtons) {
    if (start === 0) {
      end = Math.min(total - 1, maxButtons - 1);
    } else {
      start = Math.max(0, end - maxButtons + 1);
    }
  }

  return Array.from({ length: end - start + 1 }, (_, i) => start + i);
}

/**
 * 통합 페이지네이션 컴포넌트
 * - Offset 모드: < 1 2 3 4 5 6 7 > (페이지 번호 표시)
 * - Cursor 모드: < > (이전/다음 버튼만)
 */
export function Pagination(props: PaginationProps) {
  if (props.mode === "offset") {
    const { currentPage, totalPages, onPageChange } = props;
    const pageNumbers = getPageNumbers(currentPage, totalPages);

    return (
      <div className="flex items-center justify-center gap-1 mt-6">
        {/* 이전 버튼 */}
        <Button
          variant="outline"
          size="icon-sm"
          onClick={() => onPageChange(currentPage - 1)}
          disabled={currentPage === 0}
          aria-label="이전 페이지"
        >
          <ChevronLeft className="w-4 h-4" />
        </Button>

        {/* 페이지 번호 버튼들 */}
        {pageNumbers.map((pageNum) => (
          <Button
            key={pageNum}
            variant={pageNum === currentPage ? "default" : "outline"}
            size="sm"
            onClick={() => onPageChange(pageNum)}
            className="min-w-[2.5rem]"
            aria-label={`페이지 ${pageNum + 1}로 이동`}
            aria-current={pageNum === currentPage ? "page" : undefined}
          >
            {pageNum + 1}
          </Button>
        ))}

        {/* 다음 버튼 */}
        <Button
          variant="outline"
          size="icon-sm"
          onClick={() => onPageChange(currentPage + 1)}
          disabled={currentPage >= totalPages - 1}
          aria-label="다음 페이지"
        >
          <ChevronRight className="w-4 h-4" />
        </Button>
      </div>
    );
  }

  // Cursor 모드
  const { hasNext, hasPrevious, onPrevious, onNext } = props;

  return (
    <div className="flex items-center justify-center gap-2 mt-6">
      {/* 이전 버튼 */}
      <Button
        variant="outline"
        size="sm"
        onClick={onPrevious}
        disabled={!hasPrevious}
        aria-label="이전 페이지"
        className="gap-1"
      >
        <ChevronLeft className="w-4 h-4" />
        이전
      </Button>

      {/* 다음 버튼 */}
      <Button
        variant="outline"
        size="sm"
        onClick={onNext}
        disabled={!hasNext}
        aria-label="다음 페이지"
        className="gap-1"
      >
        다음
        <ChevronRight className="w-4 h-4" />
      </Button>
    </div>
  );
}
