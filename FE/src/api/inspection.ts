import { get, post } from './client';

export async function getInspectionQueue(query: Record<string, any> = {}) {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/inspections?${params.toString()}`);
}

export async function submitInspectionReport(listingId: string | number, payload: any) {
  return post(`/api/inspections/${listingId}/report`, payload);
}
