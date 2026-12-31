import { useState, type FormEvent } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { getHomePathForRole, useAuth } from '../../context/AuthContext';
import { Button } from '../../ui/Button';
import { Input } from '../../ui/Input';
import { ErrorAlert } from '../../ui/Primitives';

export const LoginPage = () => {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  if (user) {
    return <Navigate to={getHomePathForRole(user.role)} replace />;
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const profile = await login(identifier.trim(), password);
      navigate(getHomePathForRole(profile.role), { replace: true });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đăng nhập không thành công');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-indigo-50 via-slate-50 to-orange-50/40 p-4">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-lg">
        <div className="mb-6 text-center">
          <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-2xl bg-indigo-600 text-lg font-extrabold text-white shadow-sm">
            A
          </div>
          <h1 className="text-2xl font-bold text-slate-900">Đăng nhập ALPS</h1>
          <p className="mt-1 text-sm text-slate-500">Nền tảng Học tập Thích ứng & Dự đoán Kết quả</p>
        </div>

        {error && (
          <div className="mb-4">
            <ErrorAlert message={error} onDismiss={() => setError(null)} />
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <Input
            id="identifier"
            label="Email hoặc tên đăng nhập"
            type="text"
            autoComplete="username"
            placeholder="sv001 hoặc sv001@alps.edu.vn"
            value={identifier}
            onChange={(e) => setIdentifier(e.target.value)}
            required
          />
          <Input
            id="password"
            label="Mật khẩu"
            type="password"
            autoComplete="current-password"
            placeholder="••••••••"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <Button type="submit" disabled={submitting} className="w-full">
            {submitting ? 'Đang đăng nhập...' : 'Đăng nhập'}
          </Button>
        </form>

        <div className="mt-6 flex items-center justify-between border-t border-slate-100 pt-4 text-xs text-slate-500">
          <Link to="/register" className="font-medium text-indigo-600 hover:text-indigo-700">
            Chưa có tài khoản?
          </Link>
          <Link to="/health" className="hover:text-slate-700">
            Kiểm tra hệ thống
          </Link>
        </div>
      </div>
    </div>
  );
};
