"use client";

import { usePathname } from "next/navigation";
import { useAuthStore } from "@/features/auth/stores/useAuthStore";

/**
 * 현재 페이지가 시험 모드인지 판별
 * @returns true if URL contains '/exam'
 */
export function useIsExamMode(): boolean {
  const pathname = usePathname();
  return pathname.includes('/exam');
}

/**
 * AuthStore에서 examId 가져오기
 * @returns examId or null
 */
export function useExamId(): string | null {
  // const examId  = "778876770687831559"
  const { examId } = useAuthStore();
  return examId;
}
