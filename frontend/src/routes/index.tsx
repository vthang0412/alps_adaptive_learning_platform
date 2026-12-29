import { Route, Routes } from 'react-router-dom';
import { HealthCheckPage } from '../pages/system/HealthCheckPage';
import { LoginPage } from '../pages/auth/LoginPage';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { StudentDashboard } from '../pages/student/Dashboard';
import { AdvisorDashboard } from '../pages/advisor/Dashboard';
import { AdminDashboard } from '../pages/admin/Dashboard';
import { NotFoundPage } from '../pages/NotFoundPage';

export const routes = [
  { path: '/login', element: <LoginPage /> },
  { path: '/register', element: <RegisterPage /> },
  { path: '/health', element: <HealthCheckPage /> },
  { path: '/student', element: <StudentDashboard /> },
  { path: '/advisor', element: <AdvisorDashboard /> },
  { path: '/admin', element: <AdminDashboard /> },
  { path: '/', element: <NotFoundPage /> },
  { path: '*', element: <NotFoundPage /> },
];
