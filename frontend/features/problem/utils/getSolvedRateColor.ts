/**
 * 정답률에 따라 색상 클래스를 반환
 * @param rate - 정답률 (0-100)
 * @returns Tailwind 색상 클래스
 */
export function getSolvedRateColor(rate: number): string {
  if (rate >= 70) return 'text-green-500';  // 쉬움
  if (rate >= 30) return 'text-yellow-500'; // 보통
  return 'text-red-500';                     // 어려움
}
