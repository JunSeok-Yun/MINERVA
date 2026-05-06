import { useState, useEffect, useCallback, useRef } from 'react';
import type { AutoSaveStatus } from '../types/candidate.types';

interface UseAutoSaveProps<T> {
  data: T;
  saveFunction: (data: T) => Promise<void>;
  interval?: number; // 밀리초 단위, 기본 30초
  enabled?: boolean;
}

export function useAutoSave<T>({
  data,
  saveFunction,
  interval = 30000,
  enabled = true,
}: UseAutoSaveProps<T>) {
  const [autoSaveStatus, setAutoSaveStatus] = useState<AutoSaveStatus>({
    lastSavedAt: null,
    isSaving: false,
    error: null,
  });

  const lastDataRef = useRef<T>(data);
  const isMountedRef = useRef(true);

  const save = useCallback(async () => {
    if (!enabled || autoSaveStatus.isSaving) return;

    try {
      setAutoSaveStatus(prev => ({ ...prev, isSaving: true, error: null }));
      
      await saveFunction(data);
      
      if (isMountedRef.current) {
        setAutoSaveStatus({
          lastSavedAt: new Date(),
          isSaving: false,
          error: null,
        });
        lastDataRef.current = data;
      }
    } catch (error) {
      if (isMountedRef.current) {
        setAutoSaveStatus(prev => ({
          ...prev,
          isSaving: false,
          error: error instanceof Error ? error.message : '저장 중 오류가 발생했습니다.',
        }));
      }
    }
  }, [data, saveFunction, enabled, autoSaveStatus.isSaving]);

  // 자동 저장 interval
  useEffect(() => {
    if (!enabled) return;

    const timer = setInterval(() => {
      // 데이터가 변경되었을 때만 저장
      if (JSON.stringify(lastDataRef.current) !== JSON.stringify(data)) {
        save();
      }
    }, interval);

    return () => clearInterval(timer);
  }, [data, interval, enabled, save]);

  // 컴포넌트 언마운트 시 정리
  useEffect(() => {
    isMountedRef.current = true;
    return () => {
      isMountedRef.current = false;
    };
  }, []);

  const manualSave = useCallback(async () => {
    await save();
  }, [save]);

  return {
    autoSaveStatus,
    manualSave,
  };
}
