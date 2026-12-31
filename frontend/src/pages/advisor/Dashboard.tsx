import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { AdvisorDashboardResponse } from '../../types/api';
import { Button } from '../../ui/Button';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatDateTime,
  formatNumber,
  LoadingState,
  RiskBadge,
  SimpleBarChart,
  StatCard,
} from '../../ui/Primitives';

export const AdvisorDashboard = () => {
  const [data, setData] = useState<AdvisorDashboardResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    alpsApi
      .getAdvisorDashboard()
      .then(setData)
      .catch((err) => setError(err instanceof Error ? err.message : 'Không thể tải dữ liệu cố vấn'))
      .finally(() => setLoading(false));
  }, []);

  const highRiskCount = data?.riskDistribution?.HIGH ?? 0;
  const mediumRiskCount = data?.riskDistribution?.MEDIUM ?? 0;
  const lowRiskCount = data?.riskDistribution?.LOW ?? 0;

  return (
    <DashboardLayout
      title={data ? `Cố vấn: ${data.advisorName}` : 'Bảng điều khiển Cố vấn học tập'}
      subtitle={data ? `Mã cố vấn ${data.advisorCode} • Giám sát sinh viên và cảnh báo rủi ro sớm` : undefined}
      actions={
        <Link to="/advisor/students">
          <Button>Danh sách sinh viên</Button>
        </Link>
      }
    >
      <div className="space-y-6">
        {error && <ErrorAlert message={error} />}
        {loading ? (
          <LoadingState />
        ) : !data ? (
          <EmptyState title="Chưa có dữ liệu cố vấn" />
        ) : (
          <>
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
              <StatCard label="Tổng sinh viên phụ trách" value={data.totalAssignedStudents} accent="indigo" />
              <StatCard label="Rủi ro cao (HIGH)" value={highRiskCount} hint="Cần can thiệp ưu tiên" accent="rose" />
              <StatCard label="Rủi ro trung bình" value={mediumRiskCount} accent="orange" />
              <StatCard label="Rủi ro thấp" value={lowRiskCount} accent="emerald" />
            </div>

            <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
              <Card title="Xu hướng GPA trung bình nhóm sinh viên">
                <SimpleBarChart
                  maxValue={4}
                  items={data.semesterTrends.map((t) => ({
                    label: t.semesterName,
                    sublabel: `${t.studentCount} SV`,
                    value: Number(t.averageGpa),
                  }))}
                />
              </Card>

              <Card title="Phân bố xếp loại dự đoán AI">
                {Object.keys(data.classificationDistribution).length === 0 ? (
                  <EmptyState title="Chưa có dữ liệu phân loại" />
                ) : (
                  <div className="flex flex-wrap gap-3">
                    {Object.entries(data.classificationDistribution).map(([label, count]) => (
                      <div key={label} className="rounded-xl border border-slate-200 bg-slate-50 px-4 py-3">
                        <p className="text-xs font-medium text-slate-500">{label}</p>
                        <p className="mt-1 text-xl font-bold tabular-nums text-slate-900">{count}</p>
                      </div>
                    ))}
                  </div>
                )}
              </Card>
            </div>

            <Card title="Sinh viên rủi ro cao cần ưu tiên hỗ trợ">
              {data.highRiskStudents.length === 0 ? (
                <EmptyState title="Không có sinh viên rủi ro cao" description="Tất cả sinh viên được phụ trách đang ở mức an toàn hoặc chưa có cảnh báo." />
              ) : (
                <div className="overflow-x-auto">
                  <table className="min-w-full divide-y divide-slate-200 text-sm">
                    <thead>
                      <tr className="text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
                        <th className="py-3 pr-4">Sinh viên</th>
                        <th className="py-3 pr-4">Ngành</th>
                        <th className="py-3 pr-4">GPA</th>
                        <th className="py-3 pr-4">Xếp loại AI</th>
                        <th className="py-3 pr-4">Rủi ro</th>
                        <th className="py-3 pr-4">Cập nhật</th>
                        <th className="py-3 text-right">Thao tác</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {data.highRiskStudents.map((s) => (
                        <tr key={s.studentId} className="hover:bg-slate-50">
                          <td className="py-3 pr-4">
                            <p className="font-medium text-slate-900">{s.fullName}</p>
                            <p className="text-xs text-slate-500">{s.studentCode}</p>
                          </td>
                          <td className="py-3 pr-4 text-slate-600">{s.major}</td>
                          <td className="py-3 pr-4 font-semibold tabular-nums">{formatNumber(s.cumulativeGpa)}</td>
                          <td className="py-3 pr-4">
                            {s.predictedClass ? <Badge tone="indigo">{s.predictedClass}</Badge> : '—'}
                          </td>
                          <td className="py-3 pr-4">
                            <RiskBadge risk={s.riskLevel} />
                          </td>
                          <td className="py-3 pr-4 text-xs text-slate-500">{formatDateTime(s.predictedAt)}</td>
                          <td className="py-3 text-right">
                            <Link to={`/advisor/students/${s.studentId}`}>
                              <Button size="sm" variant="secondary">
                                Xem chi tiết
                              </Button>
                            </Link>
                          </td>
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
