"use client";

import { useEffect, useCallback, useRef } from "react";
import { driver, DriveStep, Driver } from "driver.js";
import "driver.js/dist/driver.css";
import "./tour.css";
import type { ProblemType } from "@/features/problem/types/problemTypes";
import { getTourSteps } from "./tourSteps";
import {
  driverConfig,
  isTourCompleted,
  setTourCompleted,
  isDontShowAgain,
  getTourStorageKey,
} from "./tourConfig";

interface UseTourProps {
  problemType: ProblemType;
  autoStart?: boolean;
}

interface UseTourReturn {
  startTour: () => void;
}

/**
 * 투어 기능을 제공하는 커스텀 훅
 */
export const useTour = ({
  problemType,
  autoStart = true,
}: UseTourProps): UseTourReturn => {
  const driverRef = useRef<Driver | null>(null);
  const isActiveRef = useRef(false);
  const hasAutoStartedRef = useRef(false);
  const checkIntervalRef = useRef<NodeJS.Timeout | null>(null);

  /**
   * 투어 시작
   */
  const startTour = useCallback(() => {
    // 기존 interval 정리
    if (checkIntervalRef.current) {
      clearInterval(checkIntervalRef.current);
      checkIntervalRef.current = null;
    }

    // 기존 인스턴스가 있으면 먼저 정리
    if (driverRef.current) {
      try {
        driverRef.current.destroy();
      } catch (e) {
        console.warn("기존 인스턴스 정리 중 오류 (무시):", e);
      }
      driverRef.current = null;
    }

    // 상태 강제 초기화
    isActiveRef.current = false;

    const steps = getTourSteps(problemType);
    if (steps.length === 0) return;

    // driver.js 인스턴스 생성
    const driverObj = driver({
      ...driverConfig,
      steps,
      // onDestroyStarted와 onDestroyed는 무한 루프를 일으킬 수 있으므로 제거
      // 대신 완료 감지는 다른 방법으로 처리
    });

    driverRef.current = driverObj;
    isActiveRef.current = true;

    // 투어 시작
    driverObj.drive();

    // 투어가 완전히 끝났는지 감지하는 안전한 방법
    // driver.js의 destroy는 사용자가 X를 누르거나 마지막 단계를 완료할 때 자동 호출됨
    // 우리는 일정 시간 후 상태를 확인
    checkIntervalRef.current = setInterval(() => {
      // driver 인스턴스가 파괴되었는지 확인
      if (driverRef.current && !document.querySelector(".driver-popover")) {
        // localStorage 저장
        setTourCompleted(problemType);

        // 상태 정리
        isActiveRef.current = false;
        driverRef.current = null;

        // interval 정리
        if (checkIntervalRef.current) {
          clearInterval(checkIntervalRef.current);
          checkIntervalRef.current = null;
        }
      }
    }, 500); // 0.5초마다 확인

    // 10초 후 강제 정리 (안전장치)
    setTimeout(() => {
      if (checkIntervalRef.current) {
        clearInterval(checkIntervalRef.current);
        checkIntervalRef.current = null;
      }
      // 상태도 정리
      isActiveRef.current = false;
    }, 10000);
  }, [problemType]);

  /**
   * 자동 시작 로직
   */
  useEffect(() => {
    // 자동 시작 비활성화 또는 이미 시도했으면 무시
    if (!autoStart || hasAutoStartedRef.current) {
      return;
    }

    // "다시 보지 않기" 또는 이미 완료한 경우 자동 시작 안 함
    if (isDontShowAgain(problemType) || isTourCompleted(problemType)) {
      hasAutoStartedRef.current = true; // 중복 체크 방지
      return;
    }

    // 컴포넌트가 마운트되고 DOM이 준비될 때까지 대기
    const timer = setTimeout(() => {
      hasAutoStartedRef.current = true;
      startTour();
    }, 1000); // 1초 후 자동 시작

    return () => {
      clearTimeout(timer);
    };
  }, [problemType, autoStart, startTour]);

  /**
   * 컴포넌트 언마운트 시 투어 정리
   */
  useEffect(() => {
    return () => {
      // interval 정리
      if (checkIntervalRef.current) {
        clearInterval(checkIntervalRef.current);
        checkIntervalRef.current = null;
      }

      // driver 인스턴스 정리
      if (driverRef.current) {
        try {
          driverRef.current.destroy();
        } catch (error) {
          console.error("투어 정리 중 오류:", error);
        }
        driverRef.current = null;
        isActiveRef.current = false;
      }
    };
  }, []);

  return {
    startTour,
  };
};
