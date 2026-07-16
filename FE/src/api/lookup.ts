import { get } from './client';
import { BrandDto } from './types';

export async function getBrands(): Promise<BrandDto[]> {
  return get<BrandDto[]>('/api/lookups/brands');
}
