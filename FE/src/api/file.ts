import { post } from './client';

export async function uploadFile(formData: FormData): Promise<{ url: string }> {
  // backend expects multipart/form-data on /api/files or similar
  return post('/api/files', formData, { headers: { 'Content-Type': 'multipart/form-data' } });
}
