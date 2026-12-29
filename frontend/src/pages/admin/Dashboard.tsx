import { DashboardLayout } from '../layouts/DashboardLayout';

export const AdminDashboard = () => {
  return (
    <DashboardLayout>
      <div className="flex flex-col items-start gap-4">
        <h1 className="text-2xl font-bold text-slate-900">
          <span className="text-rose-600">Quản trị</span> Dashboard
        </h1>
        <p className="text-slate-600">Trang quản trị hệ thống ALPS.</p>
        <div className="mt-6 grid grid-cols-3 gap-4">
          <div className="rounded-lg border border-slate-200 p-4">
            <h3 className="text-xs font-medium text-slate-600">Sinh viên</h3>
            <p className="text-slate-500">Xem tất cả</p>
          </div>
          <div className="rounded-lg border border-slate-200 p-4">
            <h3 className="text-xs font-medium text-slate-600">Cố vấn</h3>
            <p className="text-slate-500">Xem tất cả</p>
          </div>
          <div className="rounded-lg border border-slate-200 p-4">
            <h3 className="text-xs font-medium text-slate-600">Hệ thống</h3>
            <p className="text-slate-500">Xem tất cả</p>
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
};