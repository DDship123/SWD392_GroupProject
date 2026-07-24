import { get, post } from './client';

export async function getMyInspections(query: Record<string, any> = {}) {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/inspections/mine?${params.toString()}`);
}

export async function getAvailableInspections(query: Record<string, any> = {}) {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/inspections/available?${params.toString()}`);
}

export async function submitInspectionReport(inspectionId: string | number, payload: any) {
  return post(`/api/inspections/${inspectionId}/report`, payload);
}
