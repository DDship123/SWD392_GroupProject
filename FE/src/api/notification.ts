import { get } from './client';

export async function getNotifications(query: Record<string, any> = {}) {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/notifications?${params.toString()}`);
}
