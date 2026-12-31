import { useState, type ReactNode } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import type { RoleName } from '../types/api';
import { Button } from '../ui/Button';

interface NavItem {
  to: string;
  label: string;
  end?: boolean;
}

const NAV_BY_ROLE: Record<RoleName, NavItem[]> = {
  STUDENT: [
    { to: '/student', label: 'Tổng quan', end: true },
    { to: '/student/performance', label: 'Kết quả học tập' },
    { to: '/student/learning-paths', label: 'Lộ trình học tập' },
    { to: '/student/profile', label: 'Hồ sơ & Lịch sử AI' },
  ],
  ADVISOR: [
    { to: '/advisor', label: 'Tổng quan cố vấn', end: true },
    { to: '/advisor/students', label: 'Sinh viên phụ trách' },
  ],
  ADMIN: [
    { to: '/admin', label: 'Tổng quan hệ thống', end: true },
    { to: '/admin/users', label: 'Người dùng' },
    { to: '/admin/academics', label: 'Học vụ & Điểm số' },
    { to: '/admin/models', label: 'Mô hình AI & Nhật ký' },
  ],
};

const ROLE_LABELS: Record<RoleName, string> = {
  STUDENT: 'Sinh viên',
  ADVISOR: 'Cố vấn học tập',
  ADMIN: 'Quản trị viên',
};

export interface DashboardLayoutProps {
  title?: string;
  subtitle?: string;
  actions?: ReactNode;
  children: ReactNode;
}

export const DashboardLayout = ({ title, subtitle, actions, children }: DashboardLayoutProps) => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [mobileOpen, setMobileOpen] = useState(false);

  const navItems = user ? NAV_BY_ROLE[user.role] : [];

  const handleLogout = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <div className="min-h-screen bg-slate-50 lg:flex">
      {/* Desktop Sidebar */}
      <aside className="hidden w-64 shrink-0 flex-col border-r border-slate-200 bg-white lg:flex">
        <div className="flex h-16 items-center gap-2.5 border-b border-slate-200 px-6">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-indigo-600 text-sm font-extrabold text-white shadow-sm">
            A
          </div>
          <div>
            <p className="text-base font-extrabold leading-none text-slate-900">ALPS</p>
            <p className="mt-0.5 text-[11px] font-medium text-slate-500">Adaptive Learning</p>
          </div>
        </div>

        <nav className="flex-1 space-y-1 p-4" aria-label="Điều hướng chính">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) =>
                `block rounded-lg px-3.5 py-2.5 text-sm font-medium transition-colors ${
                  isActive
                    ? 'bg-indigo-50 text-indigo-700'
                    : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                }`
              }
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="border-t border-slate-200 p-4">
          <Link
            to="/health"
            className="mb-3 block rounded-lg px-3 py-1.5 text-xs font-medium text-slate-500 hover:bg-slate-100 hover:text-slate-800"
          >
            Trạng thái hệ thống
          </Link>
          {user && (
            <div className="rounded-xl bg-slate-50 p-3">
              <p className="truncate text-sm font-semibold text-slate-900">{user.username}</p>
              <p className="truncate text-xs text-slate-500">{ROLE_LABELS[user.role]}</p>
              <Button variant="secondary" size="sm" className="mt-3 w-full" onClick={handleLogout}>
                Đăng xuất
              </Button>
            </div>
          )}
        </div>
      </aside>

      {/* Mobile Header + Drawer */}
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white/95 px-4 backdrop-blur-xs lg:hidden">
          <div className="flex items-center gap-2.5">
            <button
              type="button"
              onClick={() => setMobileOpen((v) => !v)}
              aria-label="Mở menu"
              className="cursor-pointer rounded-lg p-2 text-slate-600 hover:bg-slate-100"
            >
              <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                <path strokeLinecap="round" strokeLinejoin="round" d="M4 6h16M4 12h16M4 18h16" />
              </svg>
            </button>
            <span className="text-base font-extrabold text-indigo-700">ALPS</span>
          </div>
          {user && (
            <Button variant="secondary" size="sm" onClick={handleLogout}>
              Đăng xuất
            </Button>
          )}
        </header>

        {mobileOpen && (
          <div className="border-b border-slate-200 bg-white px-4 py-3 lg:hidden">
            <nav className="space-y-1">
              {navItems.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.end}
                  onClick={() => setMobileOpen(false)}
                  className={({ isActive }) =>
                    `block rounded-lg px-3 py-2 text-sm font-medium ${
                      isActive ? 'bg-indigo-50 text-indigo-700' : 'text-slate-700 hover:bg-slate-100'
                    }`
                  }
                >
                  {item.label}
                </NavLink>
              ))}
              <Link
                to="/health"
                onClick={() => setMobileOpen(false)}
                className="block rounded-lg px-3 py-2 text-sm font-medium text-slate-500 hover:bg-slate-100"
              >
                Trạng thái hệ thống
              </Link>
            </nav>
          </div>
        )}

        <main className="mx-auto w-full max-w-7xl flex-1 px-4 py-6 sm:px-6 lg:px-8">
          {(title || actions) && (
            <div className="mb-6 flex flex-wrap items-start justify-between gap-4">
              <div>
                {title && <h1 className="text-2xl font-bold tracking-tight text-slate-900">{title}</h1>}
                {subtitle && <p className="mt-1 text-sm text-slate-500">{subtitle}</p>}
              </div>
              {actions && <div className="flex flex-wrap items-center gap-2">{actions}</div>}
            </div>
          )}
          {children}
        </main>
      </div>
    </div>
  );
};
