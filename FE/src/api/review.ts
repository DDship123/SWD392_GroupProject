import { get, post } from './client';

export async function getReviewsForSeller(sellerId: string | number, query: Record<string, any> = {}) {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/reviews/seller/${sellerId}?${params.toString()}`);
}

export async function submitReview(payload: any) {
  return post('/api/reviews', payload);
}
