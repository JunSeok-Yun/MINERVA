import { useState, useEffect } from 'react';
import type { NetworkStatus } from '../types/candidate.types';

export function useNetworkStatus() {
  const [networkStatus, setNetworkStatus] = useState<NetworkStatus>({
    isOnline: typeof navigator !== 'undefined' ? navigator.onLine : true,
    lastCheckedAt: new Date(),
  });

  useEffect(() => {
    const handleOnline = () => {
      setNetworkStatus({
        isOnline: true,
        lastCheckedAt: new Date(),
      });
    };

    const handleOffline = () => {
      setNetworkStatus({
        isOnline: false,
        lastCheckedAt: new Date(),
      });
    };

    window.addEventListener('online', handleOnline);
    window.addEventListener('offline', handleOffline);

    // 주기적으로 네트워크 상태 체크 (30초마다)
    const intervalId = setInterval(() => {
      setNetworkStatus(prev => ({
        ...prev,
        isOnline: navigator.onLine,
        lastCheckedAt: new Date(),
      }));
    }, 30000);

    return () => {
      window.removeEventListener('online', handleOnline);
      window.removeEventListener('offline', handleOffline);
      clearInterval(intervalId);
    };
  }, []);

  return networkStatus;
}
