import { useCallback, useEffect, useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { GoalStatus, LearningPathResponse } from '../../types/api';
import { Button } from '../../ui/Button';
import {
  Card,
  EmptyState,
  ErrorAlert,
  LoadingState,
  PriorityBadge,
  StatusBadge,
  SuccessAlert,
} from '../../ui/Primitives';

export const StudentLearningPathsPage = () => {
  const { user } = useAuth();
  const [paths, setPaths] = useState<LearningPathResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    if (!user?.studentId) {
      setError('Tài khoản chưa liên kết hồ sơ sinh viên.');
      setLoading(false);
      return;
    }
    setError(null);
    try {
      const res = await alpsApi.getStudentLearningPaths(user.studentId);
      setPaths(res.learningPaths);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải lộ trình học tập');
    } finally {
      setLoading(false);
    }
  }, [user?.studentId]);

  useEffect(() => {
    void load();
  }, [load]);

  const handleRecommend = async () => {
    if (!user?.studentId) return;
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      await alpsApi.recommendLearningPath(user.studentId);
      setNotice('Đã tạo lộ trình đề xuất mới từ AI.');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể đề xuất lộ trình');
    } finally {
      setBusy(false);
    }
  };

  const handleStatusChange = async (goalId: number, status: GoalStatus) => {
    setError(null);
    try {
      await alpsApi.updateGoalStatus(goalId, status);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể cập nhật mục tiêu');
    }
  };

  return (
    <DashboardLayout
      title="Lộ trình học tập"
      subtitle="Theo dõi và cập nhật tiến độ từng mục tiêu cá nhân hóa"
      actions={
        <Button disabled={busy} onClick={handleRecommend}>
          {busy ? 'Đang tạo đề xuất...' : 'Đề xuất lộ trình AI'}
        </Button>
      }
    >
      <div className="space-y-6">
        {error && <ErrorAlert message={error} onDismiss={() => setError(null)} />}
        {notice && <SuccessAlert message={notice} onDismiss={() => setNotice(null)} />}

        {loading ? (
          <LoadingState />
        ) : paths.length === 0 ? (
          <EmptyState
            title="Chưa có lộ trình học tập nào"
            description="Nhấn 'Đề xuất lộ trình AI' để hệ thống xây dựng kế hoạch dựa trên điểm số của bạn."
          />
        ) : (
          <div className="space-y-5">
            {paths.map((path) => (
              <Card
                key={path.id}
                title={path.title}
                subtitle={path.recommendationReason || path.description || undefined}
                action={
                  <div className="flex items-center gap-2">
                    <PriorityBadge priority={path.priority} />
                    <StatusBadge status={path.status} />
                  </div>
                }
              >
                <div className="mb-4">
                  <div className="mb-1 flex justify-between text-xs text-slate-600">
                    <span>Tiến độ hoàn thành</span>
                    <span className="font-semibold tabular-nums">{path.progressPercent.toFixed(0)}%</span>
                  </div>
                  <div className="h-2.5 w-full overflow-hidden rounded-full bg-slate-100">
                    <div
                      className="h-full rounded-full bg-indigo-600 transition-all"
                      style={{ width: `${Math.min(100, path.progressPercent)}%` }}
                    />
                  </div>
                </div>

                {path.goals.length === 0 ? (
                  <p className="text-xs text-slate-500">Lộ trình chưa có mục tiêu con.</p>
                ) : (
                  <ul className="divide-y divide-slate-100">
                    {path.goals.map((goal) => (
                      <li key={goal.id} className="flex flex-wrap items-center justify-between gap-3 py-3">
                        <div className="min-w-0 flex-1">
                          <p className="text-sm font-medium text-slate-900">{goal.title}</p>
                          {goal.targetSubject && (
                            <p className="text-xs text-slate-500">Môn/Kỹ năng: {goal.targetSubject}</p>
                          )}
                          {goal.recommendedActivity && (
                            <p className="mt-0.5 text-xs text-slate-600">{goal.recommendedActivity}</p>
                          )}
                        </div>
                        <div className="flex items-center gap-2">
                          <PriorityBadge priority={goal.priority} />
                          <select
                            aria-label={`Trạng thái mục tiêu ${goal.title}`}
                            value={goal.status}
                            onChange={(e) => handleStatusChange(goal.id, e.target.value as GoalStatus)}
                            className="cursor-pointer rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-xs font-medium text-slate-700 focus:border-indigo-500 focus:outline-none"
                          >
                            <option value="PENDING">Chưa bắt đầu</option>
                            <option value="IN_PROGRESS">Đang thực hiện</option>
                            <option value="COMPLETED">Hoàn thành</option>
                          </select>
                        </div>
                      </li>
                    ))}
                  </ul>
                )}
              </Card>
            ))}
          </div>
        )}
      </div>
    </DashboardLayout>
  );
};
