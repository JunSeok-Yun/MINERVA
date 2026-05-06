import { useEffect, useState } from "react";

/**
 * 입력값을 debounce 처리하는 훅
 *
 * @param value - debounce할 값
 * @param delay - 지연 시간 (ms), 기본값 300ms
 * @returns debounced 값
 *
 * @example
 * const [searchQuery, setSearchQuery] = useState("");
 * const debouncedQuery = useDebounce(searchQuery, 300);
 *
 * // searchQuery가 변경되어도 300ms 동안 입력이 없을 때만 debouncedQuery가 업데이트됨
 */
export function useDebounce<T>(value: T, delay: number = 300): T {
  const [debouncedValue, setDebouncedValue] = useState<T>(value);

  useEffect(() => {
    // delay 후에 값 업데이트
    const handler = setTimeout(() => {
      setDebouncedValue(value);
    }, delay);

    // 클린업: 컴포넌트 언마운트 또는 value/delay 변경 시 이전 타이머 제거
    return () => {
      clearTimeout(handler);
    };
  }, [value, delay]);

  return debouncedValue;
}
