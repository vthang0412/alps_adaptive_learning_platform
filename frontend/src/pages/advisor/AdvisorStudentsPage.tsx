import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { RiskLevel, StudentResponse } from '../../types/api';
import { Button } from '../../ui/Button';
import { Input, Select } from '../../ui/Input';
import { Card, EmptyState, ErrorAlert, LoadingState, StatusBadge } from '../../ui/Primitives';

export const AdvisorStudentsPage = () => {
  const [students, setStudents] = useState<StudentResponse[]>([]);
  const [q, setQ] = useState('');
  const [riskLevel, setRiskLevel] = useState<RiskLevel | ''>('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async (search: string, risk: RiskLevel | '') => {
    setLoading(true);
    setError(null);
    try {
      const res = await alpsApi.getAdvisorStudents({ q: search.trim(), riskLevel: risk, size: 50 });
      setStudents(res.content);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh sách sinh viên');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load('', '');
  }, [load]);

  const handleFilter = (e: FormEvent) => {
    e.preventDefault();
    void load(q, riskLevel);
  };

  return (
    <DashboardLayout title="Sinh viên phụ trách" subtitle="Tìm kiếm và lọc theo mức độ rủi ro học tập">
      <div className="space-y-6">
        {error && <ErrorAlert message={error} />}

        <Card>
          <form onSubmit={handleFilter} className="grid grid-cols-1 gap-3 sm:grid-cols-4">
            <div className="sm:col-span-2">
              <Input
                placeholder="Tìm theo mã SV, họ tên, email..."
                value={q}
                onChange={(e) => setQ(e.target.value)}
              />
            </div>
            <Select value={riskLevel} onChange={(e) => setRiskLevel(e.target.value as RiskLevel | '')}>
              <option value="">Tất cả mức rủi ro</option>
              <option value="HIGH">Rủi ro cao (HIGH)</option>
              <option value="MEDIUM">Rủi ro trung bình (MEDIUM)</option>
              <option value="LOW">Rủi ro thấp (LOW)</option>
            </Select>
            <Button type="submit">Lọc danh sách</Button>
          </form>
        </Card>

        {loading ? (
          <LoadingState />
        ) : students.length === 0 ? (
          <EmptyState title="Không tìm thấy sinh viên phù hợp" />
        ) : (
          <Card>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-slate-200 text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
                    <th className="py-3 pr-4">Mã SV</th>
                    <th className="py-3 pr-4">Họ và tên</th>
                    <th className="py-3 pr-4">Ngành / Khóa</th>
                    <th className="py-3 pr-4">Trạng thái</th>
                    <th className="py-3 text-right">Hành động</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {students.map((s) => (
                    <tr key={s.id} className="hover:bg-slate-50">
                      <td className="py-3 pr-4 font-semibold text-indigo-700">{s.studentCode}</td>
                      <td className="py-3 pr-4">
                        <p className="font-medium text-slate-900">{s.fullName}</p>
                        <p className="text-xs text-slate-500">{s.email}</p>
                      </td>
                      <td className="py-3 pr-4 text-slate-600">
                        {s.major} • K{s.enrollmentYear}
                      </td>
                      <td className="py-3 pr-4">
                        <StatusBadge status={s.status} />
                      </td>
                      <td className="py-3 text-right">
                        <Link to={`/advisor/students/${s.id}`}>
                          <Button size="sm" variant="secondary">
                            Chi tiết & Lộ trình
                          </Button>
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>
        )}
      </div>
    </DashboardLayout>
  );
};
