export type HealthStatus = 'UP' | 'DOWN' | 'CHECKING';

export interface ServiceHealth {
  name: string;
  status: HealthStatus;
  detail: string;
}
