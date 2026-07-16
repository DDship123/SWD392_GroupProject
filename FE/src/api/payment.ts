import { post, get } from './client';

export async function createPaymentIntent(payload: any) {
  return post('/api/payments', payload);
}

export async function getPaymentHistory(query: Record<string, any> = {}) {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/payments?${params.toString()}`);
}
