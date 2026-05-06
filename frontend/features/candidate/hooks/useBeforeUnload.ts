import { useEffect } from 'react';

interface UseBeforeUnloadProps {
  enabled: boolean;
  message?: string;
}

export function useBeforeUnload({ enabled, message = '시험이 진행 중입니다. 페이지를 나가시겠습니까?' }: UseBeforeUnloadProps) {
  useEffect(() => {
    if (!enabled) return;

    const handleBeforeUnload = (e: BeforeUnloadEvent) => {
      e.preventDefault();
      e.returnValue = message;
      return message;
    };

    window.addEventListener('beforeunload', handleBeforeUnload);

    return () => {
      window.removeEventListener('beforeunload', handleBeforeUnload);
    };
  }, [enabled, message]);
}
