export interface HealthStatus {
  status: 'UP' | 'DOWN' | 'CHECKING';
  detail?: string;
}

export interface ServiceHealth {
  name: string;
  status: HealthStatus;
}
