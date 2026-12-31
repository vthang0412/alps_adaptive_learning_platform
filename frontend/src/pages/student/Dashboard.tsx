import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { GoalStatus, StudentDashboardResponse } from '../../types/api';
import { Button } from '../../ui/Button';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatDateTime,
  formatNumber,
  LoadingState,
  PriorityBadge,
  RiskBadge,
  SimpleBarChart,
  StatCard,
  StatusBadge,
  SuccessAlert,
} from '../../ui/Primitives';

const NEXT_GOAL_STATUS: Record<GoalStatus, GoalStatus> = {
  PENDING: 'IN_PROGRESS',
  IN_PROGRESS: 'COMPLETED',
  COMPLETED: 'PENDING',
};

export const StudentDashboard = () => {
  const [data, setData] = useState<StudentDashboardResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busyAction, setBusyAction] = useState<string | null>(null);

  const load = useCallback(async () => {
    setError(null);
    try {
      const res = await alpsApi.getStudentDashboard();
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải dữ liệu bảng điều khiển');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const handleRunPredict = async () => {
    if (!data) return;
    setBusyAction('predict');
    setError(null);
    setNotice(null);
    try {
      await alpsApi.runPredict(data.profile.id);
      setNotice('Đã cập nhật dự đoán học tập mới từ AI Service.');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể chạy dự đoán AI');
    } finally {
      setBusyAction(null);
    }
  };

  const handleRecommend = async () => {
    if (!data) return;
    setBusyAction('recommend');
    setError(null);
    setNotice(null);
    try {
      await alpsApi.recommendLearningPath(data.profile.id);
      setNotice('Đã tạo lộ trình học tập đề xuất mới từ AI Service.');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể đề xuất lộ trình học tập');
    } finally {
      setBusyAction(null);
    }
  };

  const handleCycleGoal = async (goalId: number, current: GoalStatus) => {
    setBusyAction(`goal-${goalId}`);
    setError(null);
    try {
      await alpsApi.updateGoalStatus(goalId, NEXT_GOAL_STATUS[current]);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể cập nhật trạng thái mục tiêu');
    } finally {
      setBusyAction(null);
    }
  };

  return (
    <DashboardLayout
      title={data ? `Xin chào, ${data.profile.fullName}` : 'Bảng điều khiển Sinh viên'}
      subtitle={
        data
          ? `${data.profile.studentCode} • ${data.profile.major} • Khóa ${data.profile.enrollmentYear}`
          : 'Theo dõi kết quả học tập, dự đoán AI và lộ trình cá nhân hóa'
      }
      actions={
        data && (
          <>
            <Button variant="secondary" disabled={busyAction !== null} onClick={handleRunPredict}>
              {busyAction === 'predict' ? 'Đang dự đoán...' : 'Chạy dự đoán AI'}
            </Button>
            <Button disabled={busyAction !== null} onClick={handleRecommend}>
              {busyAction === 'recommend' ? 'Đang đề xuất...' : 'Đề xuất lộ trình AI'}
            </Button>
          </>
        )
      }
    >
      <div className="space-y-6">
        {error && <ErrorAlert message={error} onDismiss={() => setError(null)} />}
        {notice && <SuccessAlert message={notice} onDismiss={() => setNotice(null)} />}

        {loading ? (
          <LoadingState />
        ) : !data ? (
          <EmptyState title="Chưa có dữ liệu sinh viên" description="Vui lòng thử tải lại hoặc liên hệ quản trị viên." />
        ) : (
          <>
            {/* KPI Row */}
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
              <StatCard label="GPA tích lũy (hệ 4)" value={formatNumber(data.currentGpa)} hint="Tính trọng số theo tín chỉ" accent="indigo" />
              <StatCard
                label="Tỷ lệ chuyên cần"
                value={data.averageAttendanceRate !== null ? `${formatNumber(data.averageAttendanceRate, 1)}%` : '—'}
                hint="Trung bình các môn đã học"
                accent="emerald"
              />
              <StatCard
                label="Giờ tự học TB"
                value={data.averageStudyHours !== null ? `${formatNumber(data.averageStudyHours, 1)}h` : '—'}
                hint="Trung bình theo bản ghi"
                accent="orange"
              />
              <StatCard
                label="Tiến độ lộ trình"
                value={`${formatNumber(data.overallGoalProgressPercent, 0)}%`}
                hint={`${data.activeLearningPaths.length} lộ trình đang hoạt động`}
                accent="indigo"
              />
            </div>

            {/* AI Prediction & GPA Trend */}
            <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
              <Card
                title="Đánh giá & Dự đoán AI mới nhất"
                subtitle={data.latestPrediction ? `Mô hình ${data.latestPrediction.modelVersion} • ${formatDateTime(data.latestPrediction.predictedAt)}` : undefined}
              >
                {data.latestPrediction || data.latestClassification || data.latestClustering ? (
                  <div className="space-y-4">
                    <div className="flex flex-wrap items-center gap-2">
                      <RiskBadge risk={data.latestPrediction?.riskLevel} />
                      {data.latestPrediction?.predictedClass && (
                        <Badge tone="indigo">Xếp loại: {data.latestPrediction.predictedClass}</Badge>
                      )}
                      {data.latestClustering?.clusterLabel && (
                        <Badge tone="slate">Nhóm học tập: {data.latestClustering.clusterLabel}</Badge>
                      )}
                      {data.latestPrediction?.confidenceScore !== null &&
                        data.latestPrediction?.confidenceScore !== undefined && (
                          <Badge tone="emerald">
                            Độ tin cậy: {(Number(data.latestPrediction.confidenceScore) * 100).toFixed(1)}%
                          </Badge>
                        )}
                    </div>
                    {data.latestPrediction?.explanations && data.latestPrediction.explanations.length > 0 && (
                      <div className="rounded-lg bg-slate-50 p-3.5">
                        <p className="mb-1.5 text-xs font-semibold uppercase tracking-wide text-slate-500">
                          Giải thích từ AI
                        </p>
                        <ul className="list-disc space-y-1 pl-4 text-sm text-slate-700">
                          {data.latestPrediction.explanations.map((ex, i) => (
                            <li key={i}>{ex}</li>
                          ))}
                        </ul>
                      </div>
                    )}
                  </div>
                ) : (
                  <EmptyState
                    title="Chưa có kết quả dự đoán AI"
                    description="Nhấn 'Chạy dự đoán AI' ở góc trên để phân tích kết quả học tập hiện tại."
                  />
                )}
              </Card>

              <Card
                title="Xu hướng GPA theo học kỳ"
                action={
                  <Link to="/student/performance" className="text-xs font-semibold text-indigo-600 hover:text-indigo-700">
                    Xem chi tiết →
                  </Link>
                }
              >
                <SimpleBarChart
                  maxValue={4}
                  items={data.semesterTrends.map((s) => ({
                    label: s.semesterName,
                    sublabel: `${s.courseCount} môn`,
                    value: Number(s.semesterGpa),
                  }))}
                />
              </Card>
            </div>

            {/* Active Learning Paths & Weak Courses */}
            <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
              <Card
                title="Lộ trình học tập đang thực hiện"
                className="lg:col-span-2"
                action={
                  <Link to="/student/learning-paths" className="text-xs font-semibold text-indigo-600 hover:text-indigo-700">
                    Tất cả lộ trình →
                  </Link>
                }
              >
                {data.activeLearningPaths.length === 0 ? (
                  <EmptyState
                    title="Chưa có lộ trình học tập"
                    description="Nhấn 'Đề xuất lộ trình AI' hoặc trao đổi với cố vấn học tập để thiết lập mục tiêu."
                  />
                ) : (
                  <div className="space-y-4">
                    {data.activeLearningPaths.map((path) => (
                      <div key={path.id} className="rounded-xl border border-slate-200 p-4">
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <div>
                            <h3 className="text-sm font-semibold text-slate-900">{path.title}</h3>
                            {path.recommendationReason && (
                              <p className="mt-0.5 text-xs text-slate-500">{path.recommendationReason}</p>
                            )}
                          </div>
                          <div className="flex items-center gap-2">
                            <PriorityBadge priority={path.priority} />
                            <span className="text-xs font-semibold tabular-nums text-indigo-700">
                              {path.progressPercent.toFixed(0)}%
                            </span>
                          </div>
                        </div>

                        <div className="mt-2.5 h-2 w-full overflow-hidden rounded-full bg-slate-100">
                          <div
                            className="h-full rounded-full bg-indigo-600 transition-all"
                            style={{ width: `${Math.min(100, path.progressPercent)}%` }}
                          />
                        </div>

                        {path.goals.length > 0 && (
                          <ul className="mt-3 divide-y divide-slate-100">
                            {path.goals.map((goal) => (
                              <li key={goal.id} className="flex flex-wrap items-center justify-between gap-2 py-2">
                                <div className="min-w-0 flex-1">
                                  <p
                                    className={`text-sm font-medium ${
                                      goal.status === 'COMPLETED' ? 'text-slate-400 line-through' : 'text-slate-800'
                                    }`}
                                  >
                                    {goal.title}
                                  </p>
                                  {goal.recommendedActivity && (
                                    <p className="text-xs text-slate-500">{goal.recommendedActivity}</p>
                                  )}
                                </div>
                                <div className="flex items-center gap-2">
                                  <StatusBadge status={goal.status} />
                                  <Button
                                    size="sm"
                                    variant="secondary"
                                    disabled={busyAction === `goal-${goal.id}`}
                                    onClick={() => handleCycleGoal(goal.id, goal.status)}
                                  >
                                    Đổi trạng thái
                                  </Button>
                                </div>
                              </li>
                            ))}
                          </ul>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </Card>

              <Card title="Môn học cần cải thiện" subtitle="Điểm tổng kết < 6.5 / 10">
                {data.weakCourses.length === 0 ? (
                  <EmptyState title="Không có môn học yếu" description="Kết quả các môn học của bạn đang ở mức ổn định." />
                ) : (
                  <ul className="divide-y divide-slate-100">
                    {data.weakCourses.map((c) => (
                      <li key={`${c.courseId}-${c.semesterCode}`} className="flex items-center justify-between py-2.5">
                        <div>
                          <p className="text-sm font-medium text-slate-900">{c.courseName}</p>
                          <p className="text-xs text-slate-500">
                            {c.courseCode} • {c.semesterCode}
                          </p>
                        </div>
                        <Badge tone="rose">{formatNumber(c.score, 1)} / 10</Badge>
                      </li>
                    ))}
                  </ul>
                )}
              </Card>
            </div>
          </>
        )}
      </div>
    </DashboardLayout>
  );
};
