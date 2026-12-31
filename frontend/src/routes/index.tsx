import { Navigate, Route, Routes } from 'react-router-dom';
import { ProtectedRoute } from '../components/ProtectedRoute';
import { getHomePathForRole, useAuth } from '../context/AuthContext';
import { AdminAcademicsPage } from '../pages/admin/AdminAcademicsPage';
import { AdminModelsPage } from '../pages/admin/AdminModelsPage';
import { AdminUsersPage } from '../pages/admin/AdminUsersPage';
import { AdminDashboard } from '../pages/admin/Dashboard';
import { AdvisorStudentDetailPage } from '../pages/advisor/AdvisorStudentDetailPage';
import { AdvisorStudentsPage } from '../pages/advisor/AdvisorStudentsPage';
import { AdvisorDashboard } from '../pages/advisor/Dashboard';
import { LoginPage } from '../pages/auth/LoginPage';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { NotFoundPage } from '../pages/NotFoundPage';
import { StudentDashboard } from '../pages/student/Dashboard';
import { StudentLearningPathsPage } from '../pages/student/StudentLearningPathsPage';
import { StudentPerformancePage } from '../pages/student/StudentPerformancePage';
import { StudentProfilePage } from '../pages/student/StudentProfilePage';
import { HealthCheckPage } from '../pages/system/HealthCheckPage';
import { LoadingState } from '../ui/Primitives';

function HomeRedirect() {
  const { user, loading } = useAuth();
  if (loading) {
    return (
      <div className="min-h-screen bg-slate-50 p-8">
        <LoadingState label="Đang tải..." />
      </div>
    );
  }
  return <Navigate to={user ? getHomePathForRole(user.role) : '/login'} replace />;
}

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomeRedirect />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/health" element={<HealthCheckPage />} />

      {/* Student Portal */}
      <Route
        path="/student"
        element={
          <ProtectedRoute allowedRoles={['STUDENT']}>
            <StudentDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/performance"
        element={
          <ProtectedRoute allowedRoles={['STUDENT']}>
            <StudentPerformancePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/learning-paths"
        element={
          <ProtectedRoute allowedRoles={['STUDENT']}>
            <StudentLearningPathsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/profile"
        element={
          <ProtectedRoute allowedRoles={['STUDENT']}>
            <StudentProfilePage />
          </ProtectedRoute>
        }
      />

      {/* Advisor Portal */}
      <Route
        path="/advisor"
        element={
          <ProtectedRoute allowedRoles={['ADVISOR']}>
            <AdvisorDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/advisor/students"
        element={
          <ProtectedRoute allowedRoles={['ADVISOR']}>
            <AdvisorStudentsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/advisor/students/:studentId"
        element={
          <ProtectedRoute allowedRoles={['ADVISOR']}>
            <AdvisorStudentDetailPage />
          </ProtectedRoute>
        }
      />

      {/* Admin Portal */}
      <Route
        path="/admin"
        element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <AdminDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/users"
        element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <AdminUsersPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/academics"
        element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <AdminAcademicsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/models"
        element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <AdminModelsPage />
          </ProtectedRoute>
        }
      />

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
