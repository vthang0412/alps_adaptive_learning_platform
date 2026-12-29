import { DashboardLayout } from '../layouts/DashboardLayout';

export const AdvisorDashboard = () => {
  return (
    <DashboardLayout>
      <div className="flex flex-col items-start gap-4">
        <h1 className="text-2xl font-bold text-slate-900">
          <span className="text-emerald-600">Cố vấn</span> Dashboard
        </h1>
        <p className="text-slate-600">
          Chào mừng bạn đến với trang quản lý học tập của cố vấn.
        </p>
        <div className="mt-6 grid grid-cols-2 gap-4">
          <div className="rounded-lg border border-slate-200 p-4">
            <h3 className="text-sm font-medium text-slate-600">Sinh viên gắn phép</h3>
            <p className="text-slate-500">Chưa có dữ liệu</p>
          </div>
          <div className="rounded-lg border border-slate-200 p-4">
            <h3 className="text-sm font-medium text-slate-600">Lộ trình gợi ý</h3>
            <p className="text-slate-500">Chưa có dữ liệu</p>
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
};
