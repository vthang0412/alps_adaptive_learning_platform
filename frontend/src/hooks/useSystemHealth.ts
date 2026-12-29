import { useCallback, useEffect, useState } from 'react';
import { checkAiHealth, checkBackendHealth } from '../services/healthService';
import type { ServiceHealth } from '../services/healthService';

interface UseSystemHealthResult {
  services: ServiceHealth[];
  loading: boolean;
  refresh: () => Promise<void>;
}

export function useSystemHealth(): UseSystemHealthResult {
  const [services, setServices] = useState<ServiceHealth[]>(() => [
    { name: 'Backend (Spring Boot)', status: 'CHECKING', detail: 'Đang kiểm tra...' },
    { name: 'AI Service (FastAPI)', status: 'CHECKING', detail: 'Đang kiểm tra...' },
  ]);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    setLoading(true);
    const results = await Promise.all([checkBackendHealth(), checkAiHealth()]);
    setServices(results);
    setLoading(false);
  }, []);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  return { services, loading, refresh };
}