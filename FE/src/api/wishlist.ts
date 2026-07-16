import { get, post, del } from './client';
import { ListingDto } from './types';

export async function getWishlist(): Promise<ListingDto[]> {
  return get<ListingDto[]>('/api/wishlist');
}

export async function addToWishlist(listingId: string | number) {
  return post(`/api/wishlist/${listingId}`);
}

export async function removeFromWishlist(listingId: string | number) {
  return del(`/api/wishlist/${listingId}`);
}
