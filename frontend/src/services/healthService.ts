import axios, { AxiosError } from 'axios';
import { getEnv } from '../utils/env';

export interface HealthStatus {
  status: 'UP' | 'DOWN' | 'CHECKING';
  detail?: string;
}

export interface ServiceHealth {
  name: string;
  status: HealthStatus;
}

export const apiClient = axios.create({
  baseURL: getEnv('VITE_API_BASE_URL', '/api/v1'),
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json',
  },
});

export async function checkBackendHealth(): Promise<ServiceHealth> {
  try {
    const { data } = await apiClient.get<{ status: string; service?: string }>('/health');
    const status: HealthStatus['status'] = data.status === 'UP' ? 'UP' : 'DOWN';
    return {
      name: 'Backend (Spring Boot)',
      status,
      detail: `${data.service ?? 'alps-backend'} – ${data.status}`,
    };
  } catch (error) {
    return {
      name: 'Backend (Spring Boot)',
      status: 'DOWN',
      detail: (error as AxiosError)?.response
        ? (error as AxiosError).response.data
        : 'Không thể kết nối tới dịch vụ',
    };
  }
}

export async function checkAiHealth(): Promise<ServiceHealth> {
  try {
    const baseURL = getEnv('VITE_AI_SERVICE_URL', '/ai');
    const { data } = await axios.get<{ status: string }>(`${baseURL.replace(/\/$/, '')}/health`, {
      timeout: 5000,
    });
    const status: HealthStatus['status'] = data.status === 'UP' ? 'UP' : 'DOWN';
    return {
      name: 'AI Service (FastAPI)',
      status,
      detail: data.status,
    };
  } catch (error) {
    return {
      name: 'AI Service (FastAPI)',
      status: 'DOWN',
      detail: (error as AxiosError)?.response
        ? (error as AxiosError).response.data
        : 'Không thể kết nối tới dịch vụ',
    };
  }
}