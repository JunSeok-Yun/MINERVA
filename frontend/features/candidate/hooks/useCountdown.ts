import { useState, useEffect, useRef } from 'react';

interface UseCountdownProps {
  targetTime: Date;
  onComplete?: () => void;
}

export interface TimeRemaining {
  days: number;
  hours: number;
  minutes: number;
  seconds: number;
  total: number;
}

export interface UseCountdownReturn {
  timeRemaining: TimeRemaining;
  isComplete: boolean;
  isExpired: boolean;
}

export function useCountdown({ targetTime, onComplete }: UseCountdownProps): UseCountdownReturn {
  const [timeRemaining, setTimeRemaining] = useState<TimeRemaining>(() => {
    // 초기값 즉시 계산
    const now = new Date().getTime();
    const target = new Date(targetTime).getTime();
    const difference = target - now;

    if (difference <= 0) {
      return { days: 0, hours: 0, minutes: 0, seconds: 0, total: 0 };
    }

    const days = Math.floor(difference / (1000 * 60 * 60 * 24));
    const hours = Math.floor((difference % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
    const minutes = Math.floor((difference % (1000 * 60 * 60)) / (1000 * 60));
    const seconds = Math.floor((difference % (1000 * 60)) / 1000);

    return { days, hours, minutes, seconds, total: difference };
  });

  const [isComplete, setIsComplete] = useState(false);
  const onCompleteRef = useRef(onComplete);
  const isCompleteRef = useRef(false);

  // onComplete 참조 업데이트
  useEffect(() => {
    onCompleteRef.current = onComplete;
  }, [onComplete]);

  useEffect(() => {
    const calculateTimeRemaining = (): TimeRemaining => {
      const now = new Date().getTime();
      const target = new Date(targetTime).getTime();
      const difference = target - now;

      if (difference <= 0) {
        return { days: 0, hours: 0, minutes: 0, seconds: 0, total: 0 };
      }

      const days = Math.floor(difference / (1000 * 60 * 60 * 24));
      const hours = Math.floor((difference % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
      const minutes = Math.floor((difference % (1000 * 60 * 60)) / (1000 * 60));
      const seconds = Math.floor((difference % (1000 * 60)) / 1000);

      return { days, hours, minutes, seconds, total: difference };
    };

    // 정확한 1초 간격을 위한 로직
    const updateTimer = () => {
      const remaining = calculateTimeRemaining();
      setTimeRemaining(remaining);

      if (remaining.total <= 0 && !isCompleteRef.current) {
        isCompleteRef.current = true;
        setIsComplete(true);
        onCompleteRef.current?.();
      }
    };

    // 즉시 한 번 실행
    updateTimer();

    // 1초마다 업데이트
    const intervalId = setInterval(updateTimer, 1000);

    return () => {
      clearInterval(intervalId);
    };
  }, [targetTime]);

  return { 
    timeRemaining, 
    isComplete,
    isExpired: isComplete, // isExpired는 isComplete의 별칭
  };
}
