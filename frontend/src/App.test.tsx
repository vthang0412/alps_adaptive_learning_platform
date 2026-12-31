import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { App } from './App';
import { alpsApi } from './services/alpsApi';
import { setStoredToken } from './services/apiClient';

vi.mock('./services/alpsApi', () => ({
  alpsApi: {
    getMe: vi.fn(),
    login: vi.fn(),
    logout: vi.fn(),
    getStudentDashboard: vi.fn(),
  },
}));

describe('App routing & auth guards', () => {
  beforeEach(() => {
    setStoredToken(null);
    vi.clearAllMocks();
  });

  it('chuyển hướng người dùng chưa đăng nhập về trang /login', async () => {
    render(
      <MemoryRouter initialEntries={['/student']}>
        <App />
      </MemoryRouter>,
    );

    expect(await screen.findByText('Đăng nhập ALPS')).toBeInTheDocument();
  });

  it('chuyển hướng đúng vai trò khi truy cập trái quyền', async () => {
    setStoredToken('valid-token');
    vi.mocked(alpsApi.getMe).mockResolvedValue({
      id: 1,
      username: 'sv01',
      email: 'sv01@alps.edu.vn',
      role: 'STUDENT',
      status: 'ACTIVE',
      studentId: 10,
      advisorId: null,
      lastLoginAt: null,
    });
    vi.mocked(alpsApi.getStudentDashboard).mockResolvedValue({
      profile: {
        id: 10,
        userId: 1,
        username: 'sv01',
        email: 'sv01@alps.edu.vn',
        status: 'ACTIVE',
        studentCode: 'SV001',
        fullName: 'Nguyễn Văn A',
        major: 'CNTT',
        enrollmentYear: 2024,
        phone: null,
        advisorId: null,
        advisorName: null,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      },
      currentGpa: 3.4,
      averageAttendanceRate: 92,
      averageStudyHours: 14,
      averageAssignmentCompletion: 88,
      semesterTrends: [],
      latestPrediction: null,
      latestClassification: null,
      latestClustering: null,
      weakCourses: [],
      activeLearningPaths: [],
      overallGoalProgressPercent: 50,
      recentActivities: [],
      predictionHistory: [],
    });

    render(
      <MemoryRouter initialEntries={['/admin']}>
        <App />
      </MemoryRouter>,
    );

    await waitFor(() => {
      expect(screen.getByText('Xin chào, Nguyễn Văn A')).toBeInTheDocument();
    });
  });
});
