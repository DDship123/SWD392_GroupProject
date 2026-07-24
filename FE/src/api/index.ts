import { api, body } from './client';
import type { ApiMessage, AuthResponse, Brand, Category, Conversation, Dispute, Id, Inspection, Listing, ListingInput, MediaType, Message, Notification, Order, PageResponse, Payment, Review, User, ViolationReport } from '../types/api';

export const authApi = {
  login: (payload: { email: string; password: string }) => body<AuthResponse>(api.post('/auth/login', payload)),
  register: (payload: { fullName: string; email: string; password: string; phoneNumber?: string; role: 'BUYER' | 'SELLER'; shopName?: string }) => body<AuthResponse>(api.post('/auth/register', payload)),
  me: () => body<User>(api.get('/auth/me')),
};
export const listingApi = {
  search: (params: Record<string, string | number | boolean | undefined>) => body<PageResponse<Listing>>(api.get('/listings', { params })),
  get: (id: Id) => body<Listing>(api.get(`/listings/${id}`)), create: (payload: ListingInput) => body<Listing>(api.post('/listings', payload)),
  update: (id: Id, payload: ListingInput) => body<Listing>(api.put(`/listings/${id}`, payload)), hide: (id: Id) => body<Listing>(api.post(`/listings/${id}/hide`)),
  mine: (params: { page?: number; size?: number }) => body<PageResponse<Listing>>(api.get('/listings/mine', { params })),
};
export const wishlistApi = { mine: () => body<Listing[]>(api.get('/wishlist')), add: (id: Id) => body<ApiMessage>(api.post(`/wishlist/${id}`)), remove: (id: Id) => body<ApiMessage>(api.delete(`/wishlist/${id}`)) };
export const orderApi = {
  mine: (params: { page?: number; size?: number }) => body<PageResponse<Order>>(api.get('/orders', { params })), get: (id: Id) => body<Order>(api.get(`/orders/${id}`)),
  create: (payload: { listingId: Id; depositAmount: number; deliveryMethod: string; deliveryAddress?: string; buyerNote?: string }) => body<Order>(api.post('/orders', payload)),
  decision: (id: Id, payload: { accepted: boolean; sellerNote?: string }) => body<Order>(api.post(`/orders/${id}/seller-decision`, payload)),
  action: (id: Id, action: 'processing' | 'delivered' | 'complete' | 'cancel') => body<Order>(api.post(`/orders/${id}/${action}`)),
};
export const paymentApi = { create: (orderId: Id, payload: { paymentType: string; paymentMethod: string }) => body<Payment>(api.post(`/orders/${orderId}/payments`, payload)), byOrder: (orderId: Id) => body<Payment[]>(api.get(`/orders/${orderId}/payments`)), mockComplete: (id: Id, success: boolean) => body<Payment>(api.post(`/payments/mock/${id}/complete`, null, { params: { success } })) };
export const lookupApi = {
  brands: () => body<Brand[]>(api.get('/lookups/brands')),
  createBrand: (payload: { name: string; country?: string; logoUrl?: string }) => body<Brand>(api.post('/lookups/brands', payload)),
  updateBrand: (id: number, payload: { name: string; country?: string; logoUrl?: string }) => body<Brand>(api.put(`/lookups/brands/${id}`, payload)),
  setBrandStatus: (id: number, payload: { active: boolean }) => body<Brand>(api.patch(`/lookups/brands/${id}/status`, payload)),
  categories: () => body<Category[]>(api.get('/lookups/categories')),
  createCategory: (payload: { name: string; description?: string }) => body<Category>(api.post('/lookups/categories', payload)),
  updateCategory: (id: number, payload: { name: string; description?: string }) => body<Category>(api.put(`/lookups/categories/${id}`, payload)),
  setCategoryStatus: (id: number, payload: { active: boolean }) => body<Category>(api.patch(`/lookups/categories/${id}/status`, payload)),
};
export const notificationApi = { mine: (params: { page?: number; size?: number }) => body<PageResponse<Notification>>(api.get('/notifications', { params })), unread: () => body<{ count: number }>(api.get('/notifications/unread-count')), read: (id: Id) => body<Notification>(api.post(`/notifications/${id}/read`)) };
export const fileApi = { upload: (file: File) => { const form = new FormData(); form.append('file', file); return body<{ url: string }>(api.post('/files', form, { headers: { 'Content-Type': undefined } })); } };
export const chatApi = { list: () => body<Conversation[]>(api.get('/conversations')), create: (payload: { recipientUserId: Id; listingId?: Id }) => body<Conversation>(api.post('/conversations', payload)), messages: (id: Id, params: { page?: number; size?: number }) => body<PageResponse<Message>>(api.get(`/conversations/${id}/messages`, { params })), send: (id: Id, payload: { content: string; messageType?: MediaType; attachmentUrl?: string }) => body<Message>(api.post(`/conversations/${id}/messages`, payload)) };
export const inspectionApi = { mine: (params: { page?: number; size?: number }) => body<PageResponse<Inspection>>(api.get('/inspections/mine', { params })), available: (params: { page?: number; size?: number }) => body<PageResponse<Inspection>>(api.get('/inspections/available', { params })), create: (payload: { listingId: Id; inspectionLocation: string; customerNote?: string; preferredDate?: string }) => body<Inspection>(api.post('/inspections', payload)), action: (id: Id, action: 'accept' | 'start') => body<Inspection>(api.post(`/inspections/${id}/${action}`)), schedule: (id: Id, payload: { scheduledDate: string }) => body<Inspection>(api.post(`/inspections/${id}/schedule`, payload)), report: (id: Id, payload: { overallScore: number; result: string; summary: string; recommendation?: string; reportFileUrl?: string; details: Array<{ componentName: string; score: number; conditionDescription: string; issueFound: boolean; recommendation?: string }>; media?: Array<{ mediaUrl: string; mediaType: MediaType; description?: string }> }) => body<Inspection>(api.post(`/inspections/${id}/report`, payload)) };
export const adminApi = { dashboard: () => body<Record<string, number>>(api.get('/admin/dashboard')), pendingListings: (params: { page?: number; size?: number }) => body<PageResponse<Listing>>(api.get('/admin/listings/pending', { params })), moderate: (id: Id, payload: { approved: boolean; rejectionReason?: string }) => body<Listing>(api.post(`/admin/listings/${id}/moderate`, payload)), pendingReports: (params: { page?: number; size?: number }) => body<PageResponse<ViolationReport>>(api.get('/admin/violation-reports/pending', { params })), resolveReport: (id: Id, payload: { valid: boolean; adminResponse?: string; hideListing: boolean; suspendUser: boolean }) => body<ViolationReport>(api.post(`/admin/violation-reports/${id}/resolve`, payload)), reviewDispute: (id: Id) => body<Dispute>(api.post(`/admin/disputes/${id}/review`)), resolveDispute: (id: Id, payload: { resolution: string; refundAmount?: number; closeAfterResolution: boolean }) => body<Dispute>(api.post(`/admin/disputes/${id}/resolve`, payload)) };
export const reviewApi = { create: (payload: { orderId: Id; rating: number; comment?: string }) => body<Review>(api.post('/reviews', payload)), bySeller: (sellerId: Id, params: { page?: number; size?: number }) => body<PageResponse<Review>>(api.get(`/reviews/seller/${sellerId}`, { params })) };
export const violationApi = { create: (payload: { targetListingId?: Id; targetUserId?: Id; reason: string; description: string; evidenceUrl?: string }) => body<ViolationReport>(api.post('/violation-reports', payload)) };
export const disputeApi = { open: (payload: { orderId: Id; reason: string; description: string }) => body<Dispute>(api.post('/disputes', payload)), get: (id: Id) => body<Dispute>(api.get(`/disputes/${id}`)), addEvidence: (id: Id, payload: { evidenceType: MediaType; description?: string; fileUrl: string }) => body<Dispute>(api.post(`/disputes/${id}/evidence`, payload)) };
export const shippingApi = { quote: (destinationCity: string, method: string) => body<{ method: string; fee: number; estimatedDeliveryDate: string }>(api.get('/shipping/quote', { params: { destinationCity, method } })) };
