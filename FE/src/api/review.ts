import { get, post } from './client';

export async function getReviewsForSeller(sellerId: string | number) {
  return get(`/api/reviews/seller/${sellerId}`);
}

export async function submitReview(listingId: string | number, payload: any) {
  return post(`/api/reviews/${listingId}`, payload);
}
