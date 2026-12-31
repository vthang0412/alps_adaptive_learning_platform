import axios from 'axios';
import type { HealthStatus, ServiceHealth } from '../types/health';
import { getEnv } from '../utils/env';
import { apiClient, getApiErrorMessage } from './apiClient';

export type { HealthStatus, ServiceHealth };

export async function checkBackendHealth(): Promise<ServiceHealth> {
  try {
    const { data } = await apiClient.get<{ status: string; service?: string }>('/health');
    const status: HealthStatus = data.status === 'UP' ? 'UP' : 'DOWN';
    return {
      name: 'Backend (Spring Boot)',
      status,
      detail: `${data.service ?? 'alps-backend'} – ${data.status}`,
    };
  } catch (error) {
    return {
      name: 'Backend (Spring Boot)',
      status: 'DOWN',
      detail: error instanceof Error ? error.message : getApiErrorMessage(error),
    };
  }
}

export async function checkAiHealth(): Promise<ServiceHealth> {
  try {
    const baseURL = getEnv('VITE_AI_SERVICE_URL', '/ai');
    const { data } = await axios.get<{ status: string }>(`${baseURL.replace(/\/$/, '')}/health`, {
      timeout: 5000,
    });
    const status: HealthStatus = data.status === 'UP' ? 'UP' : 'DOWN';
    return {
      name: 'AI Service (FastAPI)',
      status,
      detail: data.status,
    };
  } catch (error) {
    return {
      name: 'AI Service (FastAPI)',
      status: 'DOWN',
      detail: getApiErrorMessage(error),
    };
  }
}
