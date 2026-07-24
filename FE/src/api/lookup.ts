import { get, patch, post, put } from './client';
import { BrandDto } from './types';

export async function getBrands(): Promise<BrandDto[]> {
  return get<BrandDto[]>('/api/lookups/brands');
}

export async function createBrand(payload: { name: string; country?: string; logoUrl?: string }) {
  return post('/api/lookups/brands', payload);
}

export async function updateBrand(id: string | number, payload: { name: string; country?: string; logoUrl?: string }) {
  return put(`/api/lookups/brands/${id}`, payload);
}

export async function updateBrandStatus(id: string | number, active: boolean) {
  return patch(`/api/lookups/brands/${id}/status`, { active });
}

export async function getCategories() {
  return get('/api/lookups/categories');
}

export async function createCategory(payload: { name: string; description?: string }) {
  return post('/api/lookups/categories', payload);
}

export async function updateCategory(id: string | number, payload: { name: string; description?: string }) {
  return put(`/api/lookups/categories/${id}`, payload);
}

export async function updateCategoryStatus(id: string | number, active: boolean) {
  return patch(`/api/lookups/categories/${id}/status`, { active });
}
