import { describe, expect, it, vi } from 'vitest';
import { apiClient } from './apiClient';

describe('apiClient', () => {
  it('sử dụng VITE_API_BASE_URL làm baseURL', () => {
    expect(apiClient.defaults.baseURL).toBe('/api/v1');
  });

  it('chuẩn hóa lỗi HTTP thành thông báo có thể hiển thị', async () => {
    const { getApiErrorMessage } = await import('./apiClient');
    const error = {
      response: { status: 503, data: { detail: 'Dịch vụ tạm thời không khả dụng' } },
    };
    expect(getApiErrorMessage(error)).toBe('Dịch vụ tạm thời không khả dụng (503)');
  });

  it('trả thông báo mặc định khi không có response', async () => {
    const { getApiErrorMessage } = await import('./apiClient');
    expect(getApiErrorMessage(new Error('Network Error'))).toBe(
      'Không thể kết nối tới dịch vụ',
    );
  });

  it('có interceptor xử lý phản hồi lỗi', () => {
    const handlers = apiClient.interceptors.response.handlers ?? [];
    expect(handlers.length).toBeGreaterThan(0);
    expect(vi.isMockFunction(handlers[0]?.fulfilled)).toBe(false);
  });
});
