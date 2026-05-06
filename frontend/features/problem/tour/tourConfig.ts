import { Config } from "driver.js";

/**
 * driver.js 기본 설정
 * 자연스러운 애니메이션과 함께 온보딩 투어를 제공
 */
export const driverConfig: Config = {
  // 애니메이션 설정
  animate: true,
  // 부드러운 스크롤
  smoothScroll: true,
  // 팝오버 위치 자동 조정
  allowClose: true,
  // 단계 진행 시 포커스 해제
  stagePadding: 10,
  // 팝오버와 하이라이트 요소 간 거리
  stageRadius: 8,

  // 팝오버 설정
  popoverClass: "tour-popover",
  popoverOffset: 10,

  // 진행 버튼 텍스트
  nextBtnText: "다음",
  prevBtnText: "이전",
  doneBtnText: "완료",

  // 진행 단계 표시
  showProgress: true,
  progressText: "{{current}}/{{total}}",

  // 키보드 내비게이션
  allowKeyboardControl: true,
  disableActiveInteraction: false,
};

/**
 * 문제 유형별 localStorage 키
 */
export const getTourStorageKey = (problemType: string): string => {
  return `tour_completed_${problemType}`;
};

/**
 * 투어 완료 여부 확인
 */
export const isTourCompleted = (problemType: string): boolean => {
  if (typeof window === "undefined") return false;
  return localStorage.getItem(getTourStorageKey(problemType)) === "true";
};

/**
 * 투어 완료 상태 저장
 */
export const setTourCompleted = (problemType: string): void => {
  if (typeof window === "undefined") return;
  localStorage.setItem(getTourStorageKey(problemType), "true");
};

/**
 * 투어 완료 상태 초기화
 */
export const resetTourCompleted = (problemType: string): void => {
  if (typeof window === "undefined") return;
  localStorage.removeItem(getTourStorageKey(problemType));
};

/**
 * "다시 보지 않기" localStorage 키
 */
export const getDontShowAgainKey = (problemType: string): string => {
  return `tour_dont_show_${problemType}`;
};

/**
 * "다시 보지 않기" 여부 확인
 */
export const isDontShowAgain = (problemType: string): boolean => {
  if (typeof window === "undefined") return false;
  return localStorage.getItem(getDontShowAgainKey(problemType)) === "true";
};

/**
 * "다시 보지 않기" 상태 저장
 */
export const setDontShowAgain = (problemType: string, value: boolean): void => {
  if (typeof window === "undefined") return;
  if (value) {
    localStorage.setItem(getDontShowAgainKey(problemType), "true");
  } else {
    localStorage.removeItem(getDontShowAgainKey(problemType));
  }
};
