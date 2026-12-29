import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import { App } from './App';

vi.mock('./services/healthService', () => ({
  checkBackendHealth: vi.fn().mockResolvedValue({
    name: 'Backend (Spring Boot)',
    status: 'UP',
    detail: 'alps-backend – UP',
  }),
  checkAiHealth: vi.fn().mockResolvedValue({
    name: 'AI Service (FastAPI)',
    status: 'UP',
    detail: 'alps-ai-service',
  }),
}));

describe('App Router', () => {
  it('hiển thị trang kiểm tra kết nối hệ thống tại "/"', async () => {
    render(
      <MemoryRouter
        initialEntries={['/']}
        future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
      >
        <App />
      </MemoryRouter>,
    );
    expect(await screen.findByText(/Kiểm tra kết nối hệ thống/i)).toBeInTheDocument();
  });

  it('hiển thị trang 404 cho đường dẫn không tồn tại', () => {
    render(
      <MemoryRouter
        initialEntries={['/khong-ton-tai']}
        future={{ v7_startTransition: true, v7_relativeSplatPath: true }}
      >
        <App />
      </MemoryRouter>,
    );
    expect(screen.getByText(/Không tìm thấy trang/i)).toBeInTheDocument();
  });
});
