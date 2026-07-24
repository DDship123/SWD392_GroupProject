import { get, post } from './client';

export async function getReports(query: Record<string, any> = {}) {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/violations?${params.toString()}`);
}

export async function reportListing(payload: any) {
  return post('/api/violations', payload);
}
