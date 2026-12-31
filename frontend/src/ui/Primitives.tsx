import type { ReactNode } from 'react';
import type { GoalStatus, PathStatus, PriorityLevel, RiskLevel, UserStatus } from '../types/api';

export function Card({
  title,
  subtitle,
  action,
  children,
  className = '',
}: {
  title?: string;
  subtitle?: string;
  action?: ReactNode;
  children: ReactNode;
  className?: string;
}) {
  return (
    <section className={`rounded-xl border border-slate-200 bg-white p-5 shadow-sm ${className}`}>
      {(title || action) && (
        <div className="mb-4 flex flex-wrap items-start justify-between gap-3">
          <div>
            {title && <h2 className="text-base font-semibold text-slate-900">{title}</h2>}
            {subtitle && <p className="mt-0.5 text-xs text-slate-500">{subtitle}</p>}
          </div>
          {action}
        </div>
      )}
      {children}
    </section>
  );
}

export function Badge({
  children,
  tone = 'slate',
}: {
  children: ReactNode;
  tone?: 'slate' | 'indigo' | 'emerald' | 'amber' | 'rose' | 'orange';
}) {
  const styles = {
    slate: 'bg-slate-100 text-slate-700 ring-slate-200',
    indigo: 'bg-indigo-50 text-indigo-700 ring-indigo-200',
    emerald: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    amber: 'bg-amber-50 text-amber-800 ring-amber-200',
    rose: 'bg-rose-50 text-rose-700 ring-rose-200',
    orange: 'bg-orange-50 text-orange-700 ring-orange-200',
  };
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ring-inset ${styles[tone]}`}>
      {children}
    </span>
  );
}

export function RiskBadge({ risk }: { risk: RiskLevel | string | null | undefined }) {
  if (!risk) return <Badge tone="slate">Chưa đánh giá</Badge>;
  const map: Record<string, { label: string; tone: 'emerald' | 'amber' | 'rose' }> = {
    LOW: { label: 'Rủi ro thấp', tone: 'emerald' },
    MEDIUM: { label: 'Rủi ro trung bình', tone: 'amber' },
    HIGH: { label: 'Rủi ro cao', tone: 'rose' },
  };
  const info = map[risk] ?? { label: risk, tone: 'slate' as const };
  return <Badge tone={info.tone}>{info.label}</Badge>;
}

export function PriorityBadge({ priority }: { priority: PriorityLevel | string }) {
  const map: Record<string, { label: string; tone: 'slate' | 'amber' | 'orange' }> = {
    LOW: { label: 'Ưu tiên thấp', tone: 'slate' },
    MEDIUM: { label: 'Ưu tiên vừa', tone: 'amber' },
    HIGH: { label: 'Ưu tiên cao', tone: 'orange' },
  };
  const info = map[priority] ?? { label: priority, tone: 'slate' as const };
  return <Badge tone={info.tone}>{info.label}</Badge>;
}

export function StatusBadge({ status }: { status: UserStatus | PathStatus | GoalStatus | string }) {
  const map: Record<string, { label: string; tone: 'emerald' | 'amber' | 'rose' | 'indigo' | 'slate' }> = {
    ACTIVE: { label: 'Đang hoạt động', tone: 'emerald' },
    INACTIVE: { label: 'Tạm ngưng', tone: 'amber' },
    LOCKED: { label: 'Đã khóa', tone: 'rose' },
    PENDING: { label: 'Chưa bắt đầu', tone: 'slate' },
    IN_PROGRESS: { label: 'Đang thực hiện', tone: 'indigo' },
    COMPLETED: { label: 'Hoàn thành', tone: 'emerald' },
    ARCHIVED: { label: 'Lưu trữ', tone: 'slate' },
    UP: { label: 'Hoạt động', tone: 'emerald' },
    DOWN: { label: 'Ngưng kết nối', tone: 'rose' },
  };
  const info = map[status] ?? { label: status, tone: 'slate' as const };
  return <Badge tone={info.tone}>{info.label}</Badge>;
}

export function StatCard({
  label,
  value,
  hint,
  accent = 'indigo',
}: {
  label: string;
  value: string | number;
  hint?: string;
  accent?: 'indigo' | 'emerald' | 'orange' | 'rose';
}) {
  const bars = {
    indigo: 'bg-indigo-600',
    emerald: 'bg-emerald-600',
    orange: 'bg-orange-500',
    rose: 'bg-rose-600',
  };
  return (
    <div className="relative overflow-hidden rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className={`absolute inset-x-0 top-0 h-1 ${bars[accent]}`} />
      <p className="text-xs font-medium uppercase tracking-wide text-slate-500">{label}</p>
      <p className="mt-2 text-2xl font-bold tabular-nums text-slate-900">{value}</p>
      {hint && <p className="mt-1 text-xs text-slate-500">{hint}</p>}
    </div>
  );
}

export function ErrorAlert({ message, onDismiss }: { message: string; onDismiss?: () => void }) {
  return (
    <div
      role="alert"
      className="flex items-start justify-between gap-3 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800"
    >
      <span>{message}</span>
      {onDismiss && (
        <button
          type="button"
          onClick={onDismiss}
          className="cursor-pointer text-xs font-semibold text-rose-700 hover:text-rose-900"
        >
          Đóng
        </button>
      )}
    </div>
  );
}

export function SuccessAlert({ message, onDismiss }: { message: string; onDismiss?: () => void }) {
  return (
    <div
      role="status"
      className="flex items-start justify-between gap-3 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800"
    >
      <span>{message}</span>
      {onDismiss && (
        <button
          type="button"
          onClick={onDismiss}
          className="cursor-pointer text-xs font-semibold text-emerald-700 hover:text-emerald-900"
        >
          Đóng
        </button>
      )}
    </div>
  );
}

export function LoadingState({ label = 'Đang tải dữ liệu...' }: { label?: string }) {
  return (
    <div className="flex items-center justify-center rounded-xl border border-slate-200 bg-white py-14 text-sm text-slate-500">
      <svg className="mr-2.5 h-5 w-5 animate-spin text-indigo-600" viewBox="0 0 24 24" fill="none">
        <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
        <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z" />
      </svg>
      {label}
    </div>
  );
}

export function EmptyState({ title, description }: { title: string; description?: string }) {
  return (
    <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50/70 px-6 py-10 text-center">
      <p className="text-sm font-medium text-slate-700">{title}</p>
      {description && <p className="mt-1 text-xs text-slate-500">{description}</p>}
    </div>
  );
}

export function SimpleBarChart({
  items,
  maxValue = 4,
  unit = '',
}: {
  items: Array<{ label: string; value: number; sublabel?: string }>;
  maxValue?: number;
  unit?: string;
}) {
  if (items.length === 0) {
    return <EmptyState title="Chưa có dữ liệu biểu đồ" />;
  }
  const safeMax = Math.max(maxValue, ...items.map((i) => i.value), 1);

  return (
    <div className="space-y-3">
      {items.map((item) => {
        const pct = Math.min(100, Math.max(0, (item.value / safeMax) * 100));
        return (
          <div key={item.label}>
            <div className="mb-1 flex items-center justify-between text-xs">
              <span className="font-medium text-slate-700">
                {item.label}
                {item.sublabel ? <span className="ml-1.5 font-normal text-slate-400">({item.sublabel})</span> : null}
              </span>
              <span className="font-semibold tabular-nums text-slate-900">
                {item.value.toFixed(2)}
                {unit}
              </span>
            </div>
            <div className="h-2.5 w-full overflow-hidden rounded-full bg-slate-100">
              <div
                className="h-full rounded-full bg-indigo-600 transition-all duration-300"
                style={{ width: `${pct}%` }}
              />
            </div>
          </div>
        );
      })}
    </div>
  );
}

export function Modal({
  open,
  title,
  onClose,
  children,
}: {
  open: boolean;
  title: string;
  onClose: () => void;
  children: ReactNode;
}) {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs"
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <div className="max-h-[90vh] w-full max-w-lg overflow-y-auto rounded-2xl bg-white p-6 shadow-xl">
        <div className="mb-4 flex items-center justify-between border-b border-slate-100 pb-3">
          <h3 className="text-lg font-semibold text-slate-900">{title}</h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng"
            className="cursor-pointer rounded-lg p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
          >
            <svg className="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
              <path
                fillRule="evenodd"
                d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z"
                clipRule="evenodd"
              />
            </svg>
          </button>
        </div>
        {children}
      </div>
    </div>
  );
}

export function formatNumber(val: number | null | undefined, digits = 2): string {
  if (val === null || val === undefined || Number.isNaN(val)) return '—';
  return Number(val).toFixed(digits);
}

export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) return '—';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString('vi-VN', { dateStyle: 'short', timeStyle: 'short' });
}
