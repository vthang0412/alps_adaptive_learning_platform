import { Link } from 'react-router-dom';
import { Button } from '../../ui/Button';

export const RegisterPage = () => {
  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-indigo-50 via-slate-50 to-orange-50/40 p-4">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 text-center shadow-lg">
        <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-2xl bg-indigo-50 text-lg font-extrabold text-indigo-600">
          ALPS
        </div>
        <h1 className="text-xl font-bold text-slate-900">Cấp phát tài khoản nội bộ</h1>
        <p className="mt-2 text-sm leading-relaxed text-slate-600">
          Theo chính sách bảo mật của hệ thống ALPS, tài khoản Sinh viên và Cố vấn học tập được Quản trị viên cấp phát
          và gắn trực tiếp với hồ sơ học vụ. Vui lòng liên hệ phòng đào tạo hoặc quản trị viên để nhận thông tin đăng
          nhập.
        </p>
        <div className="mt-6">
          <Link to="/login">
            <Button className="w-full">Quay lại trang đăng nhập</Button>
          </Link>
        </div>
      </div>
    </div>
  );
};
