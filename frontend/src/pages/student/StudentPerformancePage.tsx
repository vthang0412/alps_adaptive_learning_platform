import { useEffect, useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { StudentPerformanceResponse } from '../../types/api';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatNumber,
  LoadingState,
  SimpleBarChart,
  StatCard,
} from '../../ui/Primitives';

export const StudentPerformancePage = () => {
  const { user } = useAuth();
  const [data, setData] = useState<StudentPerformanceResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!user?.studentId) {
      setError('Tài khoản chưa được liên kết với hồ sơ sinh viên.');
      setLoading(false);
      return;
    }
    alpsApi
      .getStudentPerformance(user.studentId)
      .then(setData)
      .catch((err) => setError(err instanceof Error ? err.message : 'Không thể tải kết quả học tập'))
      .finally(() => setLoading(false));
  }, [user?.studentId]);

  return (
    <DashboardLayout title="Kết quả học tập" subtitle="Bảng điểm chi tiết theo học kỳ và môn học">
      <div className="space-y-6">
        {error && <ErrorAlert message={error} />}
        {loading ? (
          <LoadingState />
        ) : !data ? (
          <EmptyState title="Chưa có dữ liệu kết quả học tập" />
        ) : (
          <>
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
              <StatCard label="GPA tích lũy" value={formatNumber(data.cumulativeGpa)} accent="indigo" />
              <StatCard label="Điểm TB hệ 10" value={formatNumber(data.averageScore)} accent="emerald" />
              <StatCard label="Tổng tín chỉ" value={data.totalCredits} accent="orange" />
              <StatCard
                label="Hoàn thành bài tập"
                value={
                  data.averageAssignmentCompletion !== null ? `${formatNumber(data.averageAssignmentCompletion, 1)}%` : '—'
                }
                accent="indigo"
              />
            </div>

            <Card title="Biểu đồ GPA theo học kỳ">
              <SimpleBarChart
                maxValue={4}
                items={data.semesterTrends.map((s) => ({
                  label: `${s.semesterName} (${s.semesterCode})`,
                  sublabel: `${s.totalCredits} tín chỉ`,
                  value: Number(s.semesterGpa),
                }))}
              />
            </Card>

            <Card title="Bảng điểm chi tiết">
              {data.records.length === 0 ? (
                <EmptyState title="Chưa có bản ghi điểm" />
              ) : (
                <div className="overflow-x-auto">
                  <table className="min-w-full divide-y divide-slate-200 text-sm">
                    <thead>
                      <tr className="text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
                        <th className="py-3 pr-4">Học kỳ</th>
                        <th className="py-3 pr-4">Môn học</th>
                        <th className="py-3 pr-4">Tín chỉ</th>
                        <th className="py-3 pr-4">Điểm (10)</th>
                        <th className="py-3 pr-4">GPA (4)</th>
                        <th className="py-3 pr-4">Chuyên cần</th>
                        <th className="py-3">Bài tập</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {data.records.map((r) => (
                        <tr key={r.id} className="hover:bg-slate-50">
                          <td className="py-3 pr-4 font-medium text-slate-700">{r.semesterCode}</td>
                          <td className="py-3 pr-4">
                            <p className="font-medium text-slate-900">{r.courseName}</p>
                            <p className="text-xs text-slate-500">{r.courseCode}</p>
                          </td>
                          <td className="py-3 pr-4 tabular-nums">{r.credits}</td>
                          <td className="py-3 pr-4 tabular-nums">
                            <Badge tone={Number(r.score) < 6.5 ? 'rose' : 'emerald'}>{formatNumber(r.score, 2)}</Badge>
                          </td>
                          <td className="py-3 pr-4 font-semibold tabular-nums">{formatNumber(r.gpa, 2)}</td>
                          <td className="py-3 pr-4 tabular-nums">{formatNumber(r.attendanceRate, 1)}%</td>
                          <td className="py-3 tabular-nums">{formatNumber(r.assignmentCompletion, 1)}%</td>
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
