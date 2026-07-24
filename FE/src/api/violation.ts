import { post } from './client';

export async function reportListing(payload: any) {
  return post('/api/violation-reports', payload);
}
