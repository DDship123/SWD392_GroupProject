import { post, get } from './client';

export async function getShippingQuote(payload: any) {
  return post('/api/shipping/quote', payload);
}

export async function getShippingStatus(orderId: string | number) {
  return get(`/api/shipping/${orderId}`);
}
