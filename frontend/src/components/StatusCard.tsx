import { HealthStatus } from '../types/health';

interface StatusCardProps {
  name: string;
  status: HealthStatus;
  detail: string;
  'data-testid'?: string;
}

const statusStyles: Record<HealthStatus, string> = {
  UP: 'bg-emerald-100 text-emerald-800 border-emerald-300',
  DOWN: 'bg-rose-100 text-rose-800 border-rose-300',
  CHECKING: 'bg-amber-100 text-amber-800 border-amber-300',
};

export function StatusCard({ name, status, detail }: StatusCardProps) {
  return (
    <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm" data-testid="status-card">
      <div className="flex items-center justify-between gap-3">
        <h2 className="text-base font-semibold text-slate-900">{name}</h2>
        <span
          className={`rounded-full border px-3 py-1 text-xs font-bold tracking-wide ${statusStyles[status]}`}>
          {status}
        </span>
      </div>
      <p className="mt-3 text-sm text-slate-600">{detail}</p>
    </div>
  );
}