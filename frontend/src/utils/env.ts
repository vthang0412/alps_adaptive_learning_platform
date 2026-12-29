const env = import.meta.env;

export function getEnv(key: 'VITE_API_BASE_URL' | 'VITE_AI_SERVICE_URL', fallback: string): string {
  const value = env[key];
  return typeof value === 'string' && value.trim().length > 0 ? value : fallback;
}
