import { post, get } from './client';

export async function createPayment(orderId: string | number, payload: any) {
  return post(`/api/orders/${orderId}/payments`, payload);
}

export async function getPaymentHistory(orderId: string | number) {
  return get(`/api/orders/${orderId}/payments`);
}

export async function completeMockPayment(id: string | number, success = true) {
  return post(`/api/payments/mock/${id}/complete?success=${success}`);
}
