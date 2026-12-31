import axios, { AxiosError } from 'axios';
import { getEnv } from '../utils/env';

export const AUTH_TOKEN_KEY = 'alps_access_token';

export function getStoredToken(): string | null {
  try {
    return window.localStorage.getItem(AUTH_TOKEN_KEY);
  } catch {
    return null;
  }
}

export function setStoredToken(token: string | null): void {
  try {
    if (token) {
      window.localStorage.setItem(AUTH_TOKEN_KEY, token);
    } else {
      window.localStorage.removeItem(AUTH_TOKEN_KEY);
    }
  } catch {
    // Ignore storage errors in restricted environments
  }
}

export const apiClient = axios.create({
  baseURL: getEnv('VITE_API_BASE_URL', '/api/v1'),
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

apiClient.interceptors.request.use((config) => {
  const token = getStoredToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

interface ErrorPayload {
  detail?: string;
  message?: string;
}

export function getApiErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error) || (typeof error === 'object' && error !== null && 'response' in error)) {
    const axiosError = error as AxiosError<ErrorPayload> | { response?: { status: number; data?: ErrorPayload } };
    if (!axiosError.response) {
      return 'Không thể kết nối tới dịch vụ';
    }
    const payload = axiosError.response.data;
    const message =
      (typeof payload?.detail === 'string' && payload.detail) ||
      (typeof payload?.message === 'string' && payload.message) ||
      'Yêu cầu không thành công';
    return `${message} (${axiosError.response.status})`;
  }
  if (error instanceof Error && error.message === 'Network Error') {
    return 'Không thể kết nối tới dịch vụ';
  }
  return 'Lỗi không xác định';
}

apiClient.interceptors.response.use(
  (response) => response,
  (error: unknown) => {
    if (axios.isAxiosError(error) && error.response?.status === 401) {
      setStoredToken(null);
    }
    return Promise.reject(new Error(getApiErrorMessage(error)));
  },
);
