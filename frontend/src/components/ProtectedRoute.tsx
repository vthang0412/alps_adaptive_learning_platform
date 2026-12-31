import type { ReactNode } from 'react';
import { Navigate } from 'react-router-dom';
import { getHomePathForRole, useAuth } from '../context/AuthContext';
import type { RoleName } from '../types/api';
import { LoadingState } from '../ui/Primitives';

export function ProtectedRoute({
  allowedRoles,
  children,
}: {
  allowedRoles?: RoleName[];
  children: ReactNode;
}) {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-50 p-8">
        <LoadingState label="Đang xác thực phiên đăng nhập..." />
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to={getHomePathForRole(user.role)} replace />;
  }

  return <>{children}</>;
}
