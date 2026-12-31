import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { AdminDashboardResponse } from '../../types/api';
import { Button } from '../../ui/Button';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatDateTime,
  LoadingState,
  StatCard,
  StatusBadge,
} from '../../ui/Primitives';

export const AdminDashboard = () => {
  const [data, setData] = useState<AdminDashboardResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    alpsApi
      .getAdminDashboard()
      .then(setData)
      .catch((err) => setError(err instanceof Error ? err.message : 'Không thể tải tổng quan quản trị'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <DashboardLayout
      title="Tổng quan Quản trị Hệ thống"
      subtitle="Thống kê người dùng, dữ liệu học vụ và trạng thái AI Service"
      actions={
        <>
          <Link to="/admin/users">
            <Button variant="secondary">Quản lý người dùng</Button>
          </Link>
          <Link to="/admin/academics">
            <Button>Quản lý học vụ</Button>
          </Link>
        </>
      }
    >
      <div className="space-y-6">
        {error && <ErrorAlert message={error} />}
        {loading ? (
          <LoadingState />
        ) : !data ? (
          <EmptyState title="Không có dữ liệu tổng quan" />
        ) : (
          <>
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
              <StatCard label="Tổng người dùng" value={data.totalUsers} accent="indigo" />
              <StatCard
                label="Sinh viên / Cố vấn"
                value={`${data.totalStudents} / ${data.totalAdvisors}`}
                accent="emerald"
              />
              <StatCard
                label="Môn học / Bản ghi điểm"
                value={`${data.totalCourses} / ${data.totalAcademicRecords}`}
                accent="orange"
              />
              <StatCard label="Lượt dự đoán AI" value={data.totalPredictions} accent="indigo" />
            </div>

            <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
              <Card title="Tình trạng dịch vụ">
                <div className="space-y-3">
                  <div className="flex items-center justify-between rounded-xl border border-slate-200 p-3.5">
                    <div>
                      <p className="text-sm font-semibold text-slate-900">ALPS Backend API</p>
                      <p className="text-xs text-slate-500">Spring Boot Core Service</p>
                    </div>
                    <StatusBadge status={data.backendStatus} />
                  </div>
                  <div className="flex items-center justify-between rounded-xl border border-slate-200 p-3.5">
                    <div>
                      <p className="text-sm font-semibold text-slate-900">AI Prediction Service</p>
                      <p className="text-xs text-slate-500">{data.aiServiceHealth?.detail || data.aiServiceHealth?.service}</p>
                    </div>
                    <StatusBadge status={data.aiServiceHealth?.status ?? 'DOWN'} />
                  </div>
                </div>
              </Card>

              <Card title="Phân bố tài khoản">
                <div className="grid grid-cols-2 gap-3">
                  {Object.entries(data.usersByRole).map(([role, count]) => (
                    <div key={role} className="rounded-xl bg-slate-50 p-3.5">
                      <p className="text-xs font-medium text-slate-500">Vai trò {role}</p>
                      <p className="mt-1 text-xl font-bold tabular-nums text-slate-900">{count}</p>
                    </div>
                  ))}
                  {Object.entries(data.usersByStatus).map(([st, count]) => (
                    <div key={st} className="rounded-xl border border-slate-200 p-3.5">
                      <p className="text-xs font-medium text-slate-500">Trạng thái {st}</p>
                      <p className="mt-1 text-xl font-bold tabular-nums text-slate-900">{count}</p>
                    </div>
                  ))}
                </div>
              </Card>
            </div>

            <Card
              title="Mô hình AI đang hoạt động"
              action={
                <Link to="/admin/models" className="text-xs font-semibold text-indigo-600 hover:text-indigo-700">
                  Quản lý mô hình →
                </Link>
              }
            >
              {data.activeModels.length === 0 ? (
                <EmptyState title="Chưa có mô hình AI nào được kích hoạt" />
              ) : (
                <div className="overflow-x-auto">
                  <table className="min-w-full divide-y divide-slate-200 text-sm">
                    <thead>
                      <tr className="text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
                        <th className="py-2.5 pr-4">Tên mô hình</th>
                        <th className="py-2.5 pr-4">Thuật toán</th>
                        <th className="py-2.5 pr-4">Phiên bản</th>
                        <th className="py-2.5 pr-4">Giai đoạn</th>
                        <th className="py-2.5">Đăng ký lúc</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {data.activeModels.map((m) => (
                        <tr key={m.id}>
                          <td className="py-2.5 pr-4 font-medium text-slate-900">{m.modelName}</td>
                          <td className="py-2.5 pr-4 text-slate-600">{m.algorithm}</td>
                          <td className="py-2.5 pr-4">
                            <Badge tone="indigo">{m.version}</Badge>
                          </td>
                          <td className="py-2.5 pr-4">
                            <Badge tone="emerald">{m.stage}</Badge>
                          </td>
                          <td className="py-2.5 text-xs text-slate-500">{formatDateTime(m.registeredAt)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </Card>
          </>
        )}
      </div>
    </DashboardLayout>
  );
};
