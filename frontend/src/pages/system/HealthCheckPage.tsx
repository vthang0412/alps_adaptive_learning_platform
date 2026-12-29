import { StatusCard } from '../../components/StatusCard';
import { useSystemHealth } from '../../hooks/useSystemHealth';
import { MainLayout } from '../../layouts/MainLayout';

export function HealthCheckPage() {
  const { services, loading, refresh } = useSystemHealth();

  return (
    <MainLayout>
      <div className="mb-8 flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Kiểm tra kết nối hệ thống</h1>
          <p className="mt-2 text-sm text-slate-600">
            Trạng thái kết nối tới Backend và AI Service trong Base Project ALPS.
          </p>
        </div>
        <button
          type="button"
          onClick={() => void refresh()}
          disabled={loading}
          className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
        >
          {loading ? 'Đang kiểm tra...' : 'Kiểm tra lại'}
        </button>
      </div>
      <div className="grid gap-4 sm:grid-cols-2">
        {services.map((service) => (
          <StatusCard
            key={service.name}
            name={service.name}
            status={service.status}
            detail={service.detail}
          />
        ))}
      </div>
    </MainLayout>
  );
}