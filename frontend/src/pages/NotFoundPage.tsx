import { Link } from 'react-router-dom';
import { MainLayout } from '../layouts/MainLayout';

export function NotFoundPage() {
  return (
    <MainLayout>
      <h1 className="text-2xl font-bold text-slate-900">Không tìm thấy trang</h1>
      <p className="mt-3 text-sm text-slate-600">Đường dẫn bạn truy cập chưa được triển khai.</p>
      <Link to="/" className="mt-6 inline-block text-sm font-medium text-indigo-700 underline">
        Về trang kiểm tra kết nối
      </Link>
    </MainLayout>
  );
}
