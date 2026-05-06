"use client";

import { Calendar, BookOpen, Tag } from "lucide-react";
import type { MyProblem } from "../../types/myProblem.types";

interface ProblemCardProps {
  problem: MyProblem;
  onClick?: () => void;
}

// 문제 타입별 파스텔 색상 (연한 톤)
const PROBLEM_TYPE_COLORS: Record<string, string> = {
  DEBUGGING: "#FFB8B8",
  ASSIGNMENT: "#B4D4FF",
  CODE_REVIEW: "#FFD8A8",
  INTENT: "#E5B8F4",
};

// 문제 타입 라벨
const PROBLEM_TYPE_LABELS: Record<string, string> = {
  DEBUGGING: "디버깅",
  ASSIGNMENT: "과제",
  INTENT: "의도파악",
  CODE_REVIEW: "코드리뷰",
};

// 문제 모드 라벨
const PROBLEM_MODE_LABELS: Record<string, string> = {
  PRACTICE: "연습",
  EXAM: "시험",
};

// 상태 라벨
const STATUS_LABELS: Record<string, string> = {
  PENDING: "대기중",
  APPROVED: "승인",
  REJECTED: "거부",
};

// 상태별 색상
const STATUS_COLORS: Record<string, string> = {
  PENDING: "bg-yellow-100 text-yellow-800 border-yellow-800",
  APPROVED: "bg-green-100 text-green-800 border-green-800",
  REJECTED: "bg-red-100 text-red-800 border-red-800",
};

export default function ProblemCard({ problem, onClick }: ProblemCardProps) {
  const backgroundColor = PROBLEM_TYPE_COLORS[problem.problemType] || "#E5E7EB";
  const typeLabel = PROBLEM_TYPE_LABELS[problem.problemType] || problem.problemType;
  const modeLabel = PROBLEM_MODE_LABELS[problem.problemMode] || problem.problemMode;
  const statusLabel = STATUS_LABELS[problem.status] || problem.status;
  const statusColor = STATUS_COLORS[problem.status] || "bg-gray-100 text-gray-800 border-gray-800";

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString("ko-KR", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
    });
  };

  return (
    <div
      onClick={onClick}
      className="
        group
        relative
        rounded-3xl lg:rounded-[2.5rem]
        border-[3px] border-black
        p-6 lg:p-8
        cursor-pointer
        transition-all duration-300
        hover:-translate-y-2 hover:scale-[1.02]
        shadow-sm hover:shadow-md
      "
      style={{ backgroundColor }}
    >
      {/* 헤더: 타입 뱃지 + 상태 뱃지 */}
      <div className="flex items-start justify-between mb-4">
        <span className="px-3 py-1 text-xs font-bold rounded-full bg-black/10 border border-black/20">
          {typeLabel}
        </span>
        <span className={`px-3 py-1 text-xs font-bold rounded-full border-2 ${statusColor}`}>
          {statusLabel}
        </span>
      </div>

      {/* 문제 번호 */}
      <div className="text-sm font-medium text-black/60 mb-2">
        #{problem.problemNo}
      </div>

      {/* 문제 제목 */}
      <h3 className="text-2xl lg:text-3xl font-bold text-black mb-4 line-clamp-2 min-h-[4rem]">
        {problem.title}
      </h3>

      {/* 구분선 */}
      <div className="border-t-2 border-black/20 my-4"></div>

      {/* 메타 정보 */}
      <div className="space-y-2">
        <div className="flex items-center gap-2 text-sm text-black/70">
          <Calendar className="w-4 h-4" />
          <span>{formatDate(problem.createdAt)}</span>
        </div>
        <div className="flex items-center gap-2 text-sm text-black/70">
          <BookOpen className="w-4 h-4" />
          <span>{modeLabel} 모드</span>
        </div>
        {problem.tags.length > 0 && (
          <div className="flex items-center gap-2 text-sm text-black/70">
            <Tag className="w-4 h-4" />
            <span className="line-clamp-1">{problem.tags.join(", ")}</span>
          </div>
        )}
      </div>
    </div>
  );
}
