import { Link } from 'react-router-dom';
import { getHomePathForRole, useAuth } from '../context/AuthContext';
import { Button } from '../ui/Button';

export const NotFoundPage = () => {
  const { user } = useAuth();
  const target = user ? getHomePathForRole(user.role) : '/login';

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-50 p-4">
      <div className="max-w-md text-center">
        <p className="text-sm font-semibold uppercase tracking-wider text-indigo-600">404</p>
        <h1 className="mt-2 text-2xl font-bold text-slate-900">Không tìm thấy trang</h1>
        <p className="mt-2 text-sm text-slate-600">Đường dẫn bạn truy cập không tồn tại hoặc đã được di chuyển.</p>
        <div className="mt-6">
          <Link to={target}>
            <Button>Về trang chính</Button>
          </Link>
        </div>
      </div>
    </div>
  );
};
