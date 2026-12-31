import { useEffect, useState, type FormEvent } from 'react';
import { useAuth } from '../../context/AuthContext';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { PredictionResponse, StudentDashboardResponse } from '../../types/api';
import { Button } from '../../ui/Button';
import { Input } from '../../ui/Input';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatDateTime,
  LoadingState,
  RiskBadge,
  SuccessAlert,
} from '../../ui/Primitives';

export const StudentProfilePage = () => {
  const { user } = useAuth();
  const [dashboard, setDashboard] = useState<StudentDashboardResponse | null>(null);
  const [predictions, setPredictions] = useState<PredictionResponse[]>([]);
  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  useEffect(() => {
    if (!user?.studentId) {
      setError('Tài khoản chưa liên kết hồ sơ sinh viên.');
      setLoading(false);
      return;
    }
    Promise.all([alpsApi.getStudentDashboard(), alpsApi.getStudentPredictions(user.studentId)])
      .then(([dash, preds]) => {
        setDashboard(dash);
        setFullName(dash.profile.fullName);
        setPhone(dash.profile.phone ?? '');
        setPredictions(preds.content);
      })
      .catch((err) => setError(err instanceof Error ? err.message : 'Không thể tải hồ sơ'))
      .finally(() => setLoading(false));
  }, [user?.studentId]);

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    if (!dashboard) return;
    setSaving(true);
    setError(null);
    setNotice(null);
    try {
      const updated = await alpsApi.updateStudentProfile(dashboard.profile.id, {
        fullName: fullName.trim(),
        phone: phone.trim() || undefined,
      });
      setDashboard({ ...dashboard, profile: updated });
      setNotice('Đã cập nhật thông tin cá nhân.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể cập nhật hồ sơ');
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout title="Hồ sơ & Lịch sử AI" subtitle="Cập nhật thông tin liên hệ và xem lịch sử phân tích">
      <div className="space-y-6">
        {error && <ErrorAlert message={error} onDismiss={() => setError(null)} />}
        {notice && <SuccessAlert message={notice} onDismiss={() => setNotice(null)} />}

        {loading ? (
          <LoadingState />
        ) : !dashboard ? (
          <EmptyState title="Không có dữ liệu hồ sơ" />
        ) : (
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
            <Card title="Thông tin sinh viên" className="lg:col-span-1">
              <form onSubmit={handleSave} className="space-y-4">
                <Input label="Mã sinh viên" value={dashboard.profile.studentCode} disabled />
                <Input label="Email" value={dashboard.profile.email} disabled />
                <Input label="Ngành học" value={dashboard.profile.major} disabled />
                <Input label="Cố vấn phụ trách" value={dashboard.profile.advisorName ?? 'Chưa phân công'} disabled />
                <Input
                  id="fullName"
                  label="Họ và tên"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  required
                />
                <Input
                  id="phone"
                  label="Số điện thoại"
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                  placeholder="09xxxxxxxx"
                />
                <Button type="submit" disabled={saving} className="w-full">
                  {saving ? 'Đang lưu...' : 'Lưu thay đổi'}
                </Button>
              </form>
            </Card>

            <Card title="Lịch sử dự đoán & phân tích AI" className="lg:col-span-2">
              {predictions.length === 0 ? (
                <EmptyState title="Chưa có lịch sử dự đoán" />
              ) : (
                <div className="overflow-x-auto">
                  <table className="min-w-full divide-y divide-slate-200 text-sm">
                    <thead>
                      <tr className="text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
                        <th className="py-2.5 pr-4">Thời gian</th>
                        <th className="py-2.5 pr-4">Loại</th>
                        <th className="py-2.5 pr-4">Kết quả</th>
                        <th className="py-2.5 pr-4">Mức rủi ro</th>
                        <th className="py-2.5">Mô hình</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {predictions.map((p) => (
                        <tr key={p.predictionId}>
                          <td className="py-2.5 pr-4 text-xs text-slate-500">{formatDateTime(p.predictedAt)}</td>
                          <td className="py-2.5 pr-4">
                            <Badge tone="indigo">{p.predictionType}</Badge>
                          </td>
                          <td className="py-2.5 pr-4 font-medium text-slate-800">
                            {p.predictedClass || p.clusterLabel || '—'}
                          </td>
                          <td className="py-2.5 pr-4">
                            <RiskBadge risk={p.riskLevel} />
                          </td>
                          <td className="py-2.5 text-xs text-slate-500">{p.modelVersion}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </Card>
          </div>
        )}
      </div>
    </DashboardLayout>
  );
};
