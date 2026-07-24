import { get, post } from './client';

export async function getAdminDashboard() {
  return get('/api/admin/overview');
}

export async function moderateListing(listingId: string | number, action: 'approve' | 'reject') {
  return post(`/api/admin/listings/${listingId}/${action}`);
}
