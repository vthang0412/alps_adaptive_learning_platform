import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { DashboardLayout } from '../../layouts/DashboardLayout';
import { alpsApi } from '../../services/alpsApi';
import type { RoleName, UserResponse, UserStatus } from '../../types/api';
import { Button } from '../../ui/Button';
import { Input, Select } from '../../ui/Input';
import {
  Badge,
  Card,
  EmptyState,
  ErrorAlert,
  formatDateTime,
  LoadingState,
  Modal,
  StatusBadge,
  SuccessAlert,
} from '../../ui/Primitives';

export const AdminUsersPage = () => {
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [q, setQ] = useState('');
  const [roleFilter, setRoleFilter] = useState<RoleName | ''>('');
  const [statusFilter, setStatusFilter] = useState<UserStatus | ''>('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<RoleName>('ADMIN');
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await alpsApi.listUsers({
        q: q.trim(),
        role: roleFilter,
        status: statusFilter,
        size: 50,
      });
      setUsers(res.content);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh sách người dùng');
    } finally {
      setLoading(false);
    }
  }, [q, roleFilter, statusFilter]);

  useEffect(() => {
    void load();
  }, [load]);

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError(null);
    try {
      await alpsApi.createUser({ username: username.trim(), email: email.trim(), password, role });
      setModalOpen(false);
      setUsername('');
      setEmail('');
      setPassword('');
      setNotice('Đã tạo tài khoản người dùng mới.');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tạo người dùng');
    } finally {
      setSaving(false);
    }
  };

  const handleStatusChange = async (userId: number, status: UserStatus) => {
    setError(null);
    try {
      await alpsApi.updateUserStatus(userId, status);
      setNotice('Đã cập nhật trạng thái tài khoản.');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể cập nhật trạng thái');
    }
  };

  return (
    <DashboardLayout
      title="Quản lý Người dùng"
      subtitle="Quản trị tài khoản, phân quyền và trạng thái hoạt động"
      actions={<Button onClick={() => setModalOpen(true)}>+ Tạo tài khoản</Button>}
    >
      <div className="space-y-6">
        {error && <ErrorAlert message={error} onDismiss={() => setError(null)} />}
        {notice && <SuccessAlert message={notice} onDismiss={() => setNotice(null)} />}

        <Card>
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-4">
            <div className="sm:col-span-2">
              <Input placeholder="Tìm username hoặc email..." value={q} onChange={(e) => setQ(e.target.value)} />
            </div>
            <Select value={roleFilter} onChange={(e) => setRoleFilter(e.target.value as RoleName | '')}>
              <option value="">Tất cả vai trò</option>
              <option value="ADMIN">ADMIN</option>
              <option value="ADVISOR">ADVISOR</option>
              <option value="STUDENT">STUDENT</option>
            </Select>
            <Select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value as UserStatus | '')}>
              <option value="">Tất cả trạng thái</option>
              <option value="ACTIVE">ACTIVE</option>
              <option value="INACTIVE">INACTIVE</option>
              <option value="LOCKED">LOCKED</option>
            </Select>
          </div>
        </Card>

        {loading ? (
          <LoadingState />
        ) : users.length === 0 ? (
          <EmptyState title="Không tìm thấy người dùng" />
        ) : (
          <Card>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-slate-200 text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
                    <th className="py-3 pr-4">Username</th>
                    <th className="py-3 pr-4">Email</th>
                    <th className="py-3 pr-4">Vai trò</th>
                    <th className="py-3 pr-4">Trạng thái</th>
                    <th className="py-3 pr-4">Đăng nhập gần nhất</th>
                    <th className="py-3 text-right">Đổi trạng thái</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {users.map((u) => (
                    <tr key={u.id} className="hover:bg-slate-50">
                      <td className="py-3 pr-4 font-medium text-slate-900">{u.username}</td>
                      <td className="py-3 pr-4 text-slate-600">{u.email}</td>
                      <td className="py-3 pr-4">
                        <Badge tone="indigo">{u.role}</Badge>
                      </td>
                      <td className="py-3 pr-4">
                        <StatusBadge status={u.status} />
                      </td>
                      <td className="py-3 pr-4 text-xs text-slate-500">{formatDateTime(u.lastLoginAt)}</td>
                      <td className="py-3 text-right">
                        <select
                          aria-label={`Trạng thái của ${u.username}`}
                          value={u.status}
                          onChange={(e) => handleStatusChange(u.id, e.target.value as UserStatus)}
                          className="cursor-pointer rounded-lg border border-slate-300 bg-white px-2.5 py-1 text-xs font-medium text-slate-700"
                        >
                          <option value="ACTIVE">ACTIVE</option>
                          <option value="INACTIVE">INACTIVE</option>
                          <option value="LOCKED">LOCKED</option>
                        </select>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>
        )}
      </div>

      <Modal open={modalOpen} title="Tạo tài khoản mới" onClose={() => setModalOpen(false)}>
        <form onSubmit={handleCreate} className="space-y-4">
          <Input id="u-name" label="Tên đăng nhập" value={username} onChange={(e) => setUsername(e.target.value)} required />
          <Input id="u-email" label="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          <Input
            id="u-pass"
            label="Mật khẩu (tối thiểu 6 ký tự)"
            type="password"
            minLength={6}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <Select id="u-role" label="Vai trò" value={role} onChange={(e) => setRole(e.target.value as RoleName)}>
            <option value="ADMIN">ADMIN</option>
            <option value="ADVISOR">ADVISOR</option>
            <option value="STUDENT">STUDENT</option>
          </Select>
          <div className="flex justify-end gap-2 pt-2">
            <Button variant="secondary" onClick={() => setModalOpen(false)}>
              Hủy
            </Button>
            <Button type="submit" disabled={saving}>
              {saving ? 'Đang tạo...' : 'Tạo tài khoản'}
            </Button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
};
