import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type {
  AcademicRecordResponse,
  AdvisorResponse,
  CourseResponse,
  SemesterResponse,
  StudentResponse,
} from '../../types/api';
import { Button } from '../../ui/Button';
import { Input, Select } from '../../ui/Input';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatNumber,
  LoadingState,
  SuccessAlert,
} from '../../ui/Primitives';

type TabKey = 'students' | 'advisors' | 'courses' | 'semesters' | 'records';

export const AdminAcademicsPage = () => {
  const [tab, setTab] = useState<TabKey>('students');
  const [students, setStudents] = useState<StudentResponse[]>([]);
  const [advisors, setAdvisors] = useState<AdvisorResponse[]>([]);
  const [courses, setCourses] = useState<CourseResponse[]>([]);
  const [semesters, setSemesters] = useState<SemesterResponse[]>([]);
  const [records, setRecords] = useState<AcademicRecordResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  // Forms
  const [stForm, setStForm] = useState({
    username: '',
    email: '',
    password: '',
    studentCode: '',
    fullName: '',
    major: '',
    enrollmentYear: String(new Date().getFullYear()),
    advisorId: '',
  });
  const [advForm, setAdvForm] = useState({
    username: '',
    email: '',
    password: '',
    advisorCode: '',
    fullName: '',
    department: '',
  });
  const [courseForm, setCourseForm] = useState({ courseCode: '', courseName: '', credits: '3', department: '' });
  const [semForm, setSemForm] = useState({ code: '', name: '', startDate: '', endDate: '', isCurrent: true });
  const [recForm, setRecForm] = useState({
    studentId: '',
    courseId: '',
    semesterId: '',
    score: '8.0',
    attendanceRate: '90',
    studyHours: '12',
    assignmentCompletion: '85',
  });

  const loadAll = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [s, a, c, sem, r] = await Promise.all([
        alpsApi.listStudents({ size: 50 }),
        alpsApi.listAdvisors({ size: 50 }),
        alpsApi.listCourses(0, 50),
        alpsApi.listSemesters(0, 50),
        alpsApi.listAcademicRecords({ size: 50 }),
      ]);
      setStudents(s.content);
      setAdvisors(a.content);
      setCourses(c.content);
      setSemesters(sem.content);
      setRecords(r.content);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải dữ liệu học vụ');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadAll();
  }, [loadAll]);

  const submitWithFeedback = async (fn: () => Promise<unknown>, okMsg: string) => {
    setSaving(true);
    setError(null);
    setNotice(null);
    try {
      await fn();
      setNotice(okMsg);
      await loadAll();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Thao tác không thành công');
    } finally {
      setSaving(false);
    }
  };

  const handleCreateStudent = (e: FormEvent) => {
    e.preventDefault();
    void submitWithFeedback(
      () =>
        alpsApi.createStudent({
          username: stForm.username.trim(),
          email: stForm.email.trim(),
          password: stForm.password,
          studentCode: stForm.studentCode.trim(),
          fullName: stForm.fullName.trim(),
          major: stForm.major.trim(),
          enrollmentYear: Number(stForm.enrollmentYear),
          advisorId: stForm.advisorId ? Number(stForm.advisorId) : undefined,
        }),
      'Đã tạo sinh viên mới.',
    );
  };

  const handleCreateAdvisor = (e: FormEvent) => {
    e.preventDefault();
    void submitWithFeedback(
      () =>
        alpsApi.createAdvisor({
          username: advForm.username.trim(),
          email: advForm.email.trim(),
          password: advForm.password,
          advisorCode: advForm.advisorCode.trim(),
          fullName: advForm.fullName.trim(),
          department: advForm.department.trim() || undefined,
        }),
      'Đã tạo cố vấn học tập mới.',
    );
  };

  const handleCreateCourse = (e: FormEvent) => {
    e.preventDefault();
    void submitWithFeedback(
      () =>
        alpsApi.createCourse({
          courseCode: courseForm.courseCode.trim(),
          courseName: courseForm.courseName.trim(),
          credits: Number(courseForm.credits),
          department: courseForm.department.trim() || undefined,
        }),
      'Đã thêm môn học mới.',
    );
  };

  const handleCreateSemester = (e: FormEvent) => {
    e.preventDefault();
    void submitWithFeedback(
      () =>
        alpsApi.createSemester({
          code: semForm.code.trim(),
          name: semForm.name.trim(),
          startDate: semForm.startDate,
          endDate: semForm.endDate,
          isCurrent: semForm.isCurrent,
        }),
      'Đã thêm học kỳ mới.',
    );
  };

  const handleCreateRecord = (e: FormEvent) => {
    e.preventDefault();
    void submitWithFeedback(
      () =>
        alpsApi.createAcademicRecord({
          studentId: Number(recForm.studentId),
          courseId: Number(recForm.courseId),
          semesterId: Number(recForm.semesterId),
          score: Number(recForm.score),
          attendanceRate: Number(recForm.attendanceRate),
          studyHours: Number(recForm.studyHours),
          assignmentCompletion: Number(recForm.assignmentCompletion),
        }),
      'Đã thêm bản ghi kết quả học tập.',
    );
  };

  const tabs: Array<{ key: TabKey; label: string; count: number }> = [
    { key: 'students', label: 'Sinh viên', count: students.length },
    { key: 'advisors', label: 'Cố vấn', count: advisors.length },
    { key: 'courses', label: 'Môn học', count: courses.length },
    { key: 'semesters', label: 'Học kỳ', count: semesters.length },
    { key: 'records', label: 'Bảng điểm', count: records.length },
  ];

  return (
    <DashboardLayout title="Quản lý Học vụ & Điểm số" subtitle="Quản lý sinh viên, cố vấn, môn học, học kỳ và điểm">
      <div className="space-y-6">
        {error && <ErrorAlert message={error} onDismiss={() => setError(null)} />}
        {notice && <SuccessAlert message={notice} onDismiss={() => setNotice(null)} />}

        <div className="flex flex-wrap gap-2 border-b border-slate-200 pb-3">
          {tabs.map((t) => (
            <button
              key={t.key}
              type="button"
              onClick={() => setTab(t.key)}
              className={`cursor-pointer rounded-lg px-3.5 py-2 text-sm font-medium transition-colors ${
                tab === t.key
                  ? 'bg-indigo-600 text-white shadow-sm'
                  : 'bg-white text-slate-600 ring-1 ring-slate-200 hover:bg-slate-50'
              }`}
            >
              {t.label} <span className="ml-1 opacity-75">({t.count})</span>
            </button>
          ))}
        </div>

        {loading ? (
          <LoadingState />
        ) : (
          <>
            {tab === 'students' && (
              <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
                <Card title="Thêm sinh viên mới">
                  <form onSubmit={handleCreateStudent} className="space-y-3">
                    <Input label="Mã SV" value={stForm.studentCode} onChange={(e) => setStForm({ ...stForm, studentCode: e.target.value })} required />
                    <Input label="Họ và tên" value={stForm.fullName} onChange={(e) => setStForm({ ...stForm, fullName: e.target.value })} required />
                    <Input label="Username" value={stForm.username} onChange={(e) => setStForm({ ...stForm, username: e.target.value })} required />
                    <Input label="Email" type="email" value={stForm.email} onChange={(e) => setStForm({ ...stForm, email: e.target.value })} required />
                    <Input label="Mật khẩu" type="password" minLength={6} value={stForm.password} onChange={(e) => setStForm({ ...stForm, password: e.target.value })} required />
                    <Input label="Ngành học" value={stForm.major} onChange={(e) => setStForm({ ...stForm, major: e.target.value })} required />
                    <Input label="Năm nhập học" type="number" value={stForm.enrollmentYear} onChange={(e) => setStForm({ ...stForm, enrollmentYear: e.target.value })} required />
                    <Select label="Cố vấn phụ trách" value={stForm.advisorId} onChange={(e) => setStForm({ ...stForm, advisorId: e.target.value })}>
                      <option value="">— Chưa phân công —</option>
                      {advisors.map((a) => (
                        <option key={a.id} value={a.id}>
                          {a.advisorCode} - {a.fullName}
                        </option>
                      ))}
                    </Select>
                    <Button type="submit" disabled={saving} className="w-full">
                      Thêm sinh viên
                    </Button>
                  </form>
                </Card>

                <Card title="Danh sách sinh viên" className="lg:col-span-2">
                  {students.length === 0 ? (
                    <EmptyState title="Chưa có sinh viên" />
                  ) : (
                    <div className="overflow-x-auto">
                      <table className="min-w-full divide-y divide-slate-200 text-sm">
                        <thead>
                          <tr className="text-left text-xs font-semibold uppercase text-slate-500">
                            <th className="py-2 pr-3">Mã SV</th>
                            <th className="py-2 pr-3">Họ tên</th>
                            <th className="py-2 pr-3">Ngành</th>
                            <th className="py-2">Cố vấn</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100">
                          {students.map((s) => (
                            <tr key={s.id}>
                              <td className="py-2.5 pr-3 font-semibold text-indigo-700">{s.studentCode}</td>
                              <td className="py-2.5 pr-3">
                                <p className="font-medium text-slate-900">{s.fullName}</p>
                                <p className="text-xs text-slate-500">{s.email}</p>
                              </td>
                              <td className="py-2.5 pr-3 text-slate-600">{s.major}</td>
                              <td className="py-2.5 text-slate-600">{s.advisorName ?? '—'}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </Card>
              </div>
            )}

            {tab === 'advisors' && (
              <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
                <Card title="Thêm cố vấn mới">
                  <form onSubmit={handleCreateAdvisor} className="space-y-3">
                    <Input label="Mã cố vấn" value={advForm.advisorCode} onChange={(e) => setAdvForm({ ...advForm, advisorCode: e.target.value })} required />
                    <Input label="Họ tên" value={advForm.fullName} onChange={(e) => setAdvForm({ ...advForm, fullName: e.target.value })} required />
                    <Input label="Khoa / Bộ môn" value={advForm.department} onChange={(e) => setAdvForm({ ...advForm, department: e.target.value })} />
                    <Input label="Username" value={advForm.username} onChange={(e) => setAdvForm({ ...advForm, username: e.target.value })} required />
                    <Input label="Email" type="email" value={advForm.email} onChange={(e) => setAdvForm({ ...advForm, email: e.target.value })} required />
                    <Input label="Mật khẩu" type="password" minLength={6} value={advForm.password} onChange={(e) => setAdvForm({ ...advForm, password: e.target.value })} required />
                    <Button type="submit" disabled={saving} className="w-full">
                      Thêm cố vấn
                    </Button>
                  </form>
                </Card>
                <Card title="Danh sách cố vấn" className="lg:col-span-2">
                  {advisors.length === 0 ? (
                    <EmptyState title="Chưa có cố vấn" />
                  ) : (
                    <div className="overflow-x-auto">
                      <table className="min-w-full divide-y divide-slate-200 text-sm">
                        <thead>
                          <tr className="text-left text-xs font-semibold uppercase text-slate-500">
                            <th className="py-2 pr-3">Mã CV</th>
                            <th className="py-2 pr-3">Họ tên</th>
                            <th className="py-2 pr-3">Khoa</th>
                            <th className="py-2">SV phụ trách</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100">
                          {advisors.map((a) => (
                            <tr key={a.id}>
                              <td className="py-2.5 pr-3 font-semibold text-indigo-700">{a.advisorCode}</td>
                              <td className="py-2.5 pr-3 font-medium text-slate-900">{a.fullName}</td>
                              <td className="py-2.5 pr-3 text-slate-600">{a.department ?? '—'}</td>
                              <td className="py-2.5 tabular-nums">{a.assignedStudentCount}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </Card>
              </div>
            )}

            {tab === 'courses' && (
              <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
                <Card title="Thêm môn học">
                  <form onSubmit={handleCreateCourse} className="space-y-3">
                    <Input label="Mã môn" value={courseForm.courseCode} onChange={(e) => setCourseForm({ ...courseForm, courseCode: e.target.value })} required />
                    <Input label="Tên môn học" value={courseForm.courseName} onChange={(e) => setCourseForm({ ...courseForm, courseName: e.target.value })} required />
                    <Input label="Số tín chỉ" type="number" min={1} max={20} value={courseForm.credits} onChange={(e) => setCourseForm({ ...courseForm, credits: e.target.value })} required />
                    <Input label="Khoa" value={courseForm.department} onChange={(e) => setCourseForm({ ...courseForm, department: e.target.value })} />
                    <Button type="submit" disabled={saving} className="w-full">
                      Thêm môn học
                    </Button>
                  </form>
                </Card>
                <Card title="Danh sách môn học" className="lg:col-span-2">
                  {courses.length === 0 ? (
                    <EmptyState title="Chưa có môn học" />
                  ) : (
                    <div className="overflow-x-auto">
                      <table className="min-w-full divide-y divide-slate-200 text-sm">
                        <thead>
                          <tr className="text-left text-xs font-semibold uppercase text-slate-500">
                            <th className="py-2 pr-3">Mã môn</th>
                            <th className="py-2 pr-3">Tên môn</th>
                            <th className="py-2 pr-3">Tín chỉ</th>
                            <th className="py-2">Khoa</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100">
                          {courses.map((c) => (
                            <tr key={c.id}>
                              <td className="py-2.5 pr-3 font-semibold text-indigo-700">{c.courseCode}</td>
                              <td className="py-2.5 pr-3 font-medium text-slate-900">{c.courseName}</td>
                              <td className="py-2.5 pr-3 tabular-nums">{c.credits}</td>
                              <td className="py-2.5 text-slate-600">{c.department ?? '—'}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </Card>
              </div>
            )}

            {tab === 'semesters' && (
              <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
                <Card title="Thêm học kỳ">
                  <form onSubmit={handleCreateSemester} className="space-y-3">
                    <Input label="Mã học kỳ" placeholder="2026-HK1" value={semForm.code} onChange={(e) => setSemForm({ ...semForm, code: e.target.value })} required />
                    <Input label="Tên học kỳ" placeholder="Học kỳ 1 năm 2026" value={semForm.name} onChange={(e) => setSemForm({ ...semForm, name: e.target.value })} required />
                    <Input label="Ngày bắt đầu" type="date" value={semForm.startDate} onChange={(e) => setSemForm({ ...semForm, startDate: e.target.value })} required />
                    <Input label="Ngày kết thúc" type="date" value={semForm.endDate} onChange={(e) => setSemForm({ ...semForm, endDate: e.target.value })} required />
                    <label className="flex items-center gap-2 text-sm text-slate-700">
                      <input
                        type="checkbox"
                        checked={semForm.isCurrent}
                        onChange={(e) => setSemForm({ ...semForm, isCurrent: e.target.checked })}
                      />
                      Đặt làm học kỳ hiện tại
                    </label>
                    <Button type="submit" disabled={saving} className="w-full">
                      Thêm học kỳ
                    </Button>
                  </form>
                </Card>
                <Card title="Danh sách học kỳ" className="lg:col-span-2">
                  {semesters.length === 0 ? (
                    <EmptyState title="Chưa có học kỳ" />
                  ) : (
                    <ul className="divide-y divide-slate-100">
                      {semesters.map((s) => (
                        <li key={s.id} className="flex items-center justify-between py-3 text-sm">
                          <div>
                            <p className="font-medium text-slate-900">
                              {s.name} ({s.code})
                            </p>
                            <p className="text-xs text-slate-500">
                              {s.startDate} → {s.endDate}
                            </p>
                          </div>
                          {s.isCurrent && <Badge tone="emerald">Hiện tại</Badge>}
                        </li>
                      ))}
                    </ul>
                  )}
                </Card>
              </div>
            )}

            {tab === 'records' && (
              <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
                <Card title="Nhập kết quả học tập">
                  <form onSubmit={handleCreateRecord} className="space-y-3">
                    <Select label="Sinh viên" value={recForm.studentId} onChange={(e) => setRecForm({ ...recForm, studentId: e.target.value })} required>
                      <option value="">— Chọn sinh viên —</option>
                      {students.map((s) => (
                        <option key={s.id} value={s.id}>
                          {s.studentCode} - {s.fullName}
                        </option>
                      ))}
                    </Select>
                    <Select label="Môn học" value={recForm.courseId} onChange={(e) => setRecForm({ ...recForm, courseId: e.target.value })} required>
                      <option value="">— Chọn môn học —</option>
                      {courses.map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.courseCode} - {c.courseName}
                        </option>
                      ))}
                    </Select>
                    <Select label="Học kỳ" value={recForm.semesterId} onChange={(e) => setRecForm({ ...recForm, semesterId: e.target.value })} required>
                      <option value="">— Chọn học kỳ —</option>
                      {semesters.map((s) => (
                        <option key={s.id} value={s.id}>
                          {s.code} - {s.name}
                        </option>
                      ))}
                    </Select>
                    <div className="grid grid-cols-2 gap-3">
                      <Input label="Điểm (0-10)" type="number" step="0.1" min={0} max={10} value={recForm.score} onChange={(e) => setRecForm({ ...recForm, score: e.target.value })} required />
                      <Input label="Chuyên cần (%)" type="number" step="1" min={0} max={100} value={recForm.attendanceRate} onChange={(e) => setRecForm({ ...recForm, attendanceRate: e.target.value })} required />
                      <Input label="Giờ học" type="number" step="0.5" min={0} value={recForm.studyHours} onChange={(e) => setRecForm({ ...recForm, studyHours: e.target.value })} required />
                      <Input label="Bài tập (%)" type="number" step="1" min={0} max={100} value={recForm.assignmentCompletion} onChange={(e) => setRecForm({ ...recForm, assignmentCompletion: e.target.value })} required />
                    </div>
                    <Button type="submit" disabled={saving} className="w-full">
                      Lưu bảng điểm
                    </Button>
                  </form>
                </Card>

                <Card title="Bản ghi điểm gần đây" className="lg:col-span-2">
                  {records.length === 0 ? (
                    <EmptyState title="Chưa có bản ghi điểm" />
                  ) : (
                    <div className="overflow-x-auto">
                      <table className="min-w-full divide-y divide-slate-200 text-sm">
                        <thead>
                          <tr className="text-left text-xs font-semibold uppercase text-slate-500">
                            <th className="py-2 pr-3">SV</th>
                            <th className="py-2 pr-3">Môn</th>
                            <th className="py-2 pr-3">HK</th>
                            <th className="py-2 pr-3">Điểm / GPA</th>
                            <th className="py-2 text-right">Xóa</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100">
                          {records.map((r) => (
                            <tr key={r.id}>
                              <td className="py-2.5 pr-3 font-medium text-slate-900">{r.studentCode}</td>
                              <td className="py-2.5 pr-3 text-slate-700">{r.courseCode}</td>
                              <td className="py-2.5 pr-3 text-slate-500">{r.semesterCode}</td>
                              <td className="py-2.5 pr-3 tabular-nums">
                                {formatNumber(r.score, 1)} / <strong>{formatNumber(r.gpa, 2)}</strong>
                              </td>
                              <td className="py-2.5 text-right">
                                <Button
                                  size="sm"
                                  variant="ghost"
                                  onClick={() =>
                                    void submitWithFeedback(
                                      () => alpsApi.deleteAcademicRecord(r.id),
                                      'Đã xóa bản ghi điểm.',
                                    )
                                  }
                                >
                                  Xóa
                                </Button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </Card>
              </div>
            )}
          </>
        )}
      </div>
    </DashboardLayout>
  );
};
