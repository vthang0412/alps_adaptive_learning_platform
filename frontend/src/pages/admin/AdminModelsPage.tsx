import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { AuditLogResponse, ModelStage, ModelVersionResponse } from '../../types/api';
import { Button } from '../../ui/Button';
import { Input, Select } from '../../ui/Input';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatDateTime,
  LoadingState,
  SuccessAlert,
} from '../../ui/Primitives';

export const AdminModelsPage = () => {
  const [models, setModels] = useState<ModelVersionResponse[]>([]);
  const [logs, setLogs] = useState<AuditLogResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const [modelName, setModelName] = useState('');
  const [algorithm, setAlgorithm] = useState('XGBoost');
  const [version, setVersion] = useState('1.0.0');
  const [stage, setStage] = useState<ModelStage>('PRODUCTION');
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [m, l] = await Promise.all([alpsApi.listModelVersions(0, 30), alpsApi.listAuditLogs({ size: 30 })]);
      setModels(m.content);
      setLogs(l.content);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải dữ liệu mô hình & nhật ký');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const handleRegister = async (e: FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError(null);
    try {
      await alpsApi.createModelVersion({
        modelName: modelName.trim(),
        algorithm: algorithm.trim(),
        version: version.trim(),
        stage,
        isActive: false,
      });
      setModelName('');
      setNotice('Đã đăng ký phiên bản mô hình mới.');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể đăng ký mô hình');
    } finally {
      setSaving(false);
    }
  };

  const handleActivate = async (id: number) => {
    setError(null);
    try {
      await alpsApi.activateModelVersion(id);
      setNotice('Đã kích hoạt phiên bản mô hình.');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể kích hoạt mô hình');
    }
  };

  return (
    <DashboardLayout title="Mô hình AI & Nhật ký kiểm toán" subtitle="Quản lý phiên bản mô hình ML và theo dõi thay đổi hệ thống">
      <div className="space-y-6">
        {error && <ErrorAlert message={error} onDismiss={() => setError(null)} />}
        {notice && <SuccessAlert message={notice} onDismiss={() => setNotice(null)} />}

        {loading ? (
          <LoadingState />
        ) : (
          <>
            <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
              <Card title="Đăng ký phiên bản mô hình">
                <form onSubmit={handleRegister} className="space-y-3">
                  <Input label="Tên mô hình" placeholder="alps-risk-classifier" value={modelName} onChange={(e) => setModelName(e.target.value)} required />
                  <Input label="Thuật toán" value={algorithm} onChange={(e) => setAlgorithm(e.target.value)} required />
                  <Input label="Phiên bản" value={version} onChange={(e) => setVersion(e.target.value)} required />
                  <Select label="Giai đoạn" value={stage} onChange={(e) => setStage(e.target.value as ModelStage)}>
                    <option value="STAGING">STAGING</option>
                    <option value="PRODUCTION">PRODUCTION</option>
                    <option value="ARCHIVED">ARCHIVED</option>
                  </Select>
                  <Button type="submit" disabled={saving} className="w-full">
                    Đăng ký mô hình
                  </Button>
                </form>
              </Card>

              <Card title="Danh sách phiên bản mô hình" className="lg:col-span-2">
                {models.length === 0 ? (
                  <EmptyState title="Chưa có phiên bản mô hình" />
                ) : (
                  <div className="overflow-x-auto">
                    <table className="min-w-full divide-y divide-slate-200 text-sm">
                      <thead>
                        <tr className="text-left text-xs font-semibold uppercase text-slate-500">
                          <th className="py-2 pr-3">Mô hình</th>
                          <th className="py-2 pr-3">Phiên bản</th>
                          <th className="py-2 pr-3">Giai đoạn</th>
                          <th className="py-2 text-right">Trạng thái</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100">
                        {models.map((m) => (
                          <tr key={m.id}>
                            <td className="py-2.5 pr-3">
                              <p className="font-medium text-slate-900">{m.modelName}</p>
                              <p className="text-xs text-slate-500">{m.algorithm}</p>
                            </td>
                            <td className="py-2.5 pr-3">
                              <Badge tone="indigo">{m.version}</Badge>
                            </td>
                            <td className="py-2.5 pr-3 text-slate-600">{m.stage}</td>
                            <td className="py-2.5 text-right">
                              {m.isActive ? (
                                <Badge tone="emerald">Đang kích hoạt</Badge>
                              ) : (
                                <Button size="sm" variant="secondary" onClick={() => handleActivate(m.id)}>
                                  Kích hoạt
                                </Button>
                              )}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </Card>
            </div>

            <Card title="Nhật ký kiểm toán (Audit Logs)">
              {logs.length === 0 ? (
                <EmptyState title="Chưa có nhật ký kiểm toán" />
              ) : (
                <div className="overflow-x-auto">
                  <table className="min-w-full divide-y divide-slate-200 text-sm">
                    <thead>
                      <tr className="text-left text-xs font-semibold uppercase text-slate-500">
                        <th className="py-2 pr-3">Thời gian</th>
                        <th className="py-2 pr-3">Người thực hiện</th>
                        <th className="py-2 pr-3">Hành động</th>
                        <th className="py-2 pr-3">Đối tượng</th>
                        <th className="py-2">ID</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {logs.map((l) => (
                        <tr key={l.id}>
                          <td className="py-2 pr-3 text-xs text-slate-500">{formatDateTime(l.createdAt)}</td>
                          <td className="py-2 pr-3 font-medium text-slate-800">{l.actorUsername ?? 'system'}</td>
                          <td className="py-2 pr-3">
                            <Badge tone="slate">{l.action}</Badge>
                          </td>
                          <td className="py-2 pr-3 text-slate-600">{l.entityType}</td>
                          <td className="py-2 text-xs text-slate-500">{l.entityId ?? '—'}</td>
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
