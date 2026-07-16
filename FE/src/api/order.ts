import { get, post } from './client';
import { PageResponse } from './types';

export async function getOrders(query: Record<string, any> = {}): Promise<PageResponse<any>> {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/orders?${params.toString()}`);
}

export async function getOrder(id: string | number) {
  return get(`/api/orders/${id}`);
}

export async function createOrder(payload: any) {
  return post('/api/orders', payload);
}
