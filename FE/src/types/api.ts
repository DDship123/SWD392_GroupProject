export type Id = string;
export type UserRole = 'BUYER' | 'SELLER' | 'INSPECTOR' | 'ADMIN';
export type BicycleCondition = 'NEW' | 'LIKE_NEW' | 'GOOD' | 'FAIR' | 'NEED_REPAIR';
export type DeliveryMethod = 'PICKUP' | 'STANDARD_SHIPPING' | 'EXPRESS_SHIPPING';
export type MediaType = 'TEXT' | 'IMAGE' | 'VIDEO' | 'DOCUMENT';
export type ListingStatus = 'DRAFT' | 'PENDING_APPROVAL' | 'ACTIVE' | 'REJECTED' | 'HIDDEN' | 'RESERVED' | 'SOLD' | 'EXPIRED' | 'REMOVED' | 'ARCHIVED';
export type OrderStatus = 'PENDING' | 'DEPOSIT_PENDING' | 'DEPOSIT_PAID' | 'SELLER_CONFIRMED' | 'PROCESSING' | 'DELIVERED' | 'COMPLETED' | 'REJECTED' | 'CANCELLED' | 'REFUND_PENDING' | 'REFUNDED' | 'DISPUTED';
export interface PageResponse<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; last: boolean }
export interface ApiError { timestamp: string; status: number; error: string; message: string; path: string; validationErrors?: Record<string, string> }
export interface User { id: Id; fullName: string; email: string; phoneNumber?: string; avatarUrl?: string; role: UserRole; status: string; createdAt: string }
export interface AuthResponse { accessToken: string; tokenType: string; expiresInSeconds: number; user: User }
export interface Media { id?: Id; mediaUrl: string; mediaType: MediaType; displayOrder: number; thumbnail: boolean }
export interface Bicycle { id?: Id; brandId: number; brandName?: string; modelName: string; manufactureYear?: number; frameSize: string; frameMaterial: string; wheelSize: string; color: string; groupset?: string; brakeType: string; mileage?: number; condition: BicycleCondition; usageHistory?: string; repairHistory?: string }
export interface Listing { id: Id; sellerId: Id; sellerName: string; title: string; description: string; price: number; negotiable: boolean; location: string; status: ListingStatus; rejectionReason?: string; viewCount: number; categoryId: number; categoryName?: string; bicycle: Bicycle; media: Media[]; inspected: boolean; publishedAt?: string; createdAt: string; updatedAt: string }
export interface Order { id: Id; orderCode: string; listingId: Id; listingTitle: string; buyerId: Id; sellerId: Id; agreedPrice: number; depositAmount: number; serviceFeeAmount: number; status: OrderStatus; deliveryMethod: DeliveryMethod; deliveryAddress?: string; buyerNote?: string; sellerNote?: string; createdAt: string; completedAt?: string }
export interface Payment { id: Id; orderId: Id; transactionCode: string; amount: number; paymentType: string; paymentMethod: string; status: string; checkoutUrl?: string; paidAt?: string; createdAt: string }
export interface Brand { id: number; name: string; country?: string; logoUrl?: string; active: boolean }
export interface Category { id: number; name: string; description?: string; active: boolean }
export interface Notification { id: Id; title: string; content: string; type: string; referenceId?: Id; read: boolean; createdAt: string; readAt?: string }
export interface ApiMessage { message: string }
export interface ListingInput { title: string; description: string; price: number; negotiable: boolean; location: string; categoryId: number; bicycle: Bicycle; media: Media[] }
