import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { PriorityLevel, StudentDashboardResponse } from '../../types/api';
import { Button } from '../../ui/Button';
import { Input, Select } from '../../ui/Input';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatDateTime,
  formatNumber,
  LoadingState,
  Modal,
  PriorityBadge,
  RiskBadge,
  SimpleBarChart,
  StatCard,
  StatusBadge,
  SuccessAlert,
} from '../../ui/Primitives';

export const AdvisorStudentDetailPage = () => {
  const { studentId } = useParams();
  const id = Number(studentId);
  const [data, setData] = useState<StudentDashboardResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [pathTitle, setPathTitle] = useState('');
  const [pathReason, setPathReason] = useState('');
  const [pathPriority, setPathPriority] = useState<PriorityLevel>('HIGH');
  const [goalTitle, setGoalTitle] = useState('');
  const [goalActivity, setGoalActivity] = useState('');

  const load = useCallback(async () => {
    if (!id || Number.isNaN(id)) {
      setError('Mã sinh viên không hợp lệ.');
      setLoading(false);
      return;
    }
    setError(null);
    try {
      const res = await alpsApi.getAdvisorStudentDetail(id);
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải thông tin sinh viên');
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    void load();
  }, [load]);

  const runAi = async (kind: 'predict' | 'recommend') => {
    setBusy(kind);
    setError(null);
    setNotice(null);
    try {
      if (kind === 'predict') {
        await alpsApi.runPredict(id);
        setNotice('Đã chạy dự đoán AI mới cho sinh viên.');
      } else {
        await alpsApi.recommendLearningPath(id);
        setNotice('Đã tạo lộ trình đề xuất AI mới cho sinh viên.');
      }
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Thao tác AI không thành công');
    } finally {
      setBusy(null);
    }
  };

  const handleCreatePath = async (e: FormEvent) => {
    e.preventDefault();
    setBusy('create-path');
    setError(null);
    try {
      await alpsApi.createLearningPath(id, {
        title: pathTitle.trim(),
        recommendationReason: pathReason.trim() || undefined,
        priority: pathPriority,
        goals: goalTitle.trim()
          ? [{ title: goalTitle.trim(), recommendedActivity: goalActivity.trim() || undefined, priority: pathPriority }]
          : [],
      });
      setModalOpen(false);
      setPathTitle('');
      setPathReason('');
      setGoalTitle('');
      setGoalActivity('');
      setNotice('Đã tạo lộ trình học tập cho sinh viên.');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tạo lộ trình');
    } finally {
      setBusy(null);
    }
  };

  return (
    <DashboardLayout
      title={data ? `${data.profile.fullName} (${data.profile.studentCode})` : 'Chi tiết sinh viên'}
      subtitle={data ? `${data.profile.major} • Khóa ${data.profile.enrollmentYear} • ${data.profile.email}` : undefined}
      actions={
        <>
          <Link to="/advisor/students">
            <Button variant="secondary">← Quay lại</Button>
          </Link>
          <Button variant="secondary" disabled={busy !== null} onClick={() => runAi('predict')}>
            {busy === 'predict' ? 'Đang dự đoán...' : 'Chạy dự đoán AI'}
          </Button>
          <Button variant="secondary" disabled={busy !== null} onClick={() => runAi('recommend')}>
            {busy === 'recommend' ? 'Đang đề xuất...' : 'Đề xuất AI'}
          </Button>
          <Button onClick={() => setModalOpen(true)}>+ Tạo lộ trình</Button>
        </>
      }
    >
      <div className="space-y-6">
        {error && <ErrorAlert message={error} onDismiss={() => setError(null)} />}
        {notice && <SuccessAlert message={notice} onDismiss={() => setNotice(null)} />}

        {loading ? (
          <LoadingState />
        ) : !data ? (
          <EmptyState title="Không tìm thấy dữ liệu sinh viên" />
        ) : (
          <>
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
              <StatCard label="GPA tích lũy" value={formatNumber(data.currentGpa)} accent="indigo" />
              <StatCard
                label="Chuyên cần TB"
                value={data.averageAttendanceRate !== null ? `${formatNumber(data.averageAttendanceRate, 1)}%` : '—'}
                accent="emerald"
              />
              <StatCard
                label="Hoàn thành bài tập"
                value={
                  data.averageAssignmentCompletion !== null ? `${formatNumber(data.averageAssignmentCompletion, 1)}%` : '—'
                }
                accent="orange"
              />
              <StatCard label="Tiến độ mục tiêu" value={`${formatNumber(data.overallGoalProgressPercent, 0)}%`} accent="indigo" />
            </div>

            <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
              <Card
                title="Dự đoán AI mới nhất"
                subtitle={data.latestPrediction ? formatDateTime(data.latestPrediction.predictedAt) : undefined}
              >
                {data.latestPrediction ? (
                  <div className="space-y-3">
                    <div className="flex flex-wrap gap-2">
                      <RiskBadge risk={data.latestPrediction.riskLevel} />
                      {data.latestPrediction.predictedClass && (
                        <Badge tone="indigo">{data.latestPrediction.predictedClass}</Badge>
                      )}
                      {data.latestClustering?.clusterLabel && (
                        <Badge tone="slate">{data.latestClustering.clusterLabel}</Badge>
                      )}
                    </div>
                    {data.latestPrediction.explanations?.length ? (
                      <ul className="list-disc space-y-1 pl-4 text-sm text-slate-700">
                        {data.latestPrediction.explanations.map((ex, i) => (
                          <li key={i}>{ex}</li>
                        ))}
                      </ul>
                    ) : null}
                  </div>
                ) : (
                  <EmptyState title="Chưa có dự đoán AI" />
                )}
              </Card>

              <Card title="Xu hướng GPA theo học kỳ">
                <SimpleBarChart
                  maxValue={4}
                  items={data.semesterTrends.map((s) => ({
                    label: s.semesterName,
                    value: Number(s.semesterGpa),
                  }))}
                />
              </Card>
            </div>

            <Card title="Lộ trình học tập đang áp dụng">
              {data.activeLearningPaths.length === 0 ? (
                <EmptyState title="Sinh viên chưa có lộ trình học tập" />
              ) : (
                <div className="space-y-4">
                  {data.activeLearningPaths.map((path) => (
                    <div key={path.id} className="rounded-xl border border-slate-200 p-4">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <div>
                          <p className="font-semibold text-slate-900">{path.title}</p>
                          {path.recommendationReason && (
                            <p className="text-xs text-slate-500">{path.recommendationReason}</p>
                          )}
                        </div>
                        <div className="flex items-center gap-2">
                          <PriorityBadge priority={path.priority} />
                          <StatusBadge status={path.status} />
                          <span className="text-xs font-bold text-indigo-700">{path.progressPercent.toFixed(0)}%</span>
                        </div>
                      </div>
                      {path.goals.length > 0 && (
                        <ul className="mt-3 divide-y divide-slate-100">
                          {path.goals.map((g) => (
                            <li key={g.id} className="flex items-center justify-between py-2 text-sm">
                              <span>{g.title}</span>
                              <StatusBadge status={g.status} />
                            </li>
                          ))}
                        </ul>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </Card>
          </>
        )}
      </div>

      <Modal open={modalOpen} title="Tạo lộ trình học tập cho sinh viên" onClose={() => setModalOpen(false)}>
        <form onSubmit={handleCreatePath} className="space-y-4">
          <Input
            id="pathTitle"
            label="Tên lộ trình"
            value={pathTitle}
            onChange={(e) => setPathTitle(e.target.value)}
            placeholder="VD: Cải thiện môn Cấu trúc dữ liệu"
            required
          />
          <Input
            id="pathReason"
            label="Lý do / ghi chú cố vấn"
            value={pathReason}
            onChange={(e) => setPathReason(e.target.value)}
            placeholder="Điểm giữa kỳ thấp, cần ôn tập lại cây nhị phân"
          />
          <Select
            id="pathPriority"
            label="Mức ưu tiên"
            value={pathPriority}
            onChange={(e) => setPathPriority(e.target.value as PriorityLevel)}
          >
            <option value="HIGH">Cao (HIGH)</option>
            <option value="MEDIUM">Trung bình (MEDIUM)</option>
            <option value="LOW">Thấp (LOW)</option>
          </Select>
          <Input
            id="goalTitle"
            label="Mục tiêu đầu tiên (tuỳ chọn)"
            value={goalTitle}
            onChange={(e) => setGoalTitle(e.target.value)}
            placeholder="Hoàn thành 20 bài tập thực hành"
          />
          <Input
            id="goalActivity"
            label="Hoạt động gợi ý"
            value={goalActivity}
            onChange={(e) => setGoalActivity(e.target.value)}
            placeholder="Làm bài trên LMS 45 phút/ngày"
          />
          <div className="flex justify-end gap-2 pt-2">
            <Button variant="secondary" onClick={() => setModalOpen(false)}>
              Hủy
            </Button>
            <Button type="submit" disabled={busy === 'create-path'}>
              {busy === 'create-path' ? 'Đang lưu...' : 'Tạo lộ trình'}
            </Button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
};
