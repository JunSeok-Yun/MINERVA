"use client";

import { usePathname } from "next/navigation";
import { useEffect } from "react";

/**
 * pathname 기반으로 body에 배경 클래스를 동적으로 적용
 * 헤더를 포함한 전체 페이지에 배경이 적용됨
 */
export function BackgroundManager() {
  const pathname = usePathname();

  useEffect(() => {
    // 모든 배경 클래스 제거
    document.body.classList.remove(
      "problem-bg-debugging",
      "problem-bg-assignment",
      "problem-bg-review-weakness",
      "problem-bg-review-intent"
    );

    // pathname 기반으로 배경 클래스 추가
    if (pathname?.includes("/problems/debugging")) {
      document.body.classList.add("problem-bg-debugging");
    } else if (pathname?.includes("/problems/assignment")) {
      document.body.classList.add("problem-bg-assignment");
    } else if (pathname?.includes("/problems/review-weakness")) {
      document.body.classList.add("problem-bg-review-weakness");
    } else if (pathname?.includes("/problems/review-intent")) {
      document.body.classList.add("problem-bg-review-intent");
    }

    // cleanup 함수
    return () => {
      document.body.classList.remove(
        "problem-bg-debugging",
        "problem-bg-assignment",
        "problem-bg-review-weakness",
        "problem-bg-review-intent"
      );
    };
  }, [pathname]);

  return null; // 이 컴포넌트는 렌더링하지 않음
}
