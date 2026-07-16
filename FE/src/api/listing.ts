import { get, post } from './client';
import { PageResponse, ListingDto, CreateListingPayload } from './types';

export async function searchListings(query: Record<string, any>): Promise<PageResponse<ListingDto>> {
  const params = new URLSearchParams();
  Object.entries(query || {}).forEach(([k, v]) => { if (v !== undefined && v !== null) params.append(k, String(v)); });
  return get<PageResponse<ListingDto>>(`/api/listings?${params.toString()}`);
}

export async function getListing(id: string | number): Promise<ListingDto> {
  return get<ListingDto>(`/api/listings/${id}`);
}

export async function createListing(payload: CreateListingPayload): Promise<ListingDto> {
  return post<ListingDto>('/api/listings', payload);
}
