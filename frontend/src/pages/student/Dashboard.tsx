import { DashboardLayout } from '../layouts/DashboardLayout';

export const StudentDashboard = () => {
  return (
    <DashboardLayout>
      <div className="flex flex-col items-start gap-4">
        <h1 className="text-2xl font-bold text-slate-900">
          <span className="text-indigo-600">Sinh viên</span> Dashboard
        </h1>
        <p className="text-slate-600">
          Chào mừng bạn đến với trang quản lý học tập của sinh viên.
        </p>
      </div>
    </DashboardLayout>
  );
};
