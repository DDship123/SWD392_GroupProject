import { request } from './client';

export type Brand = { id: number; name: string };

export async function getBrands(): Promise<Brand[]> {
  return request('/api/lookups/brands');
}

export async function createListing(payload: any) {
  return request('/api/listings', {
    method: 'POST',
    body: JSON.stringify(payload),
  });
}
