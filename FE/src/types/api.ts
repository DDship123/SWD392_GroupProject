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
export interface Review { id: Id; orderId: Id; reviewerId: Id; sellerId: Id; rating: number; comment?: string; createdAt: string }
export interface Brand { id: number; name: string; country?: string; logoUrl?: string; active: boolean }
export interface Category { id: number; name: string; description?: string; active: boolean }
export interface Notification { id: Id; title: string; content: string; type: string; referenceId?: Id; read: boolean; createdAt: string; readAt?: string }
export interface ApiMessage { message: string }
export interface ListingInput { title: string; description: string; price: number; negotiable: boolean; location: string; categoryId: number; bicycle: Bicycle; media: Media[] }
export type InspectionStatus = 'REQUESTED' | 'ASSIGNED' | 'SCHEDULED' | 'INSPECTING' | 'NEED_MORE_INFORMATION' | 'REPORT_PENDING' | 'COMPLETED' | 'REJECTED' | 'CANCELLED';
export type InspectionResult = 'PASSED' | 'CONDITIONALLY_PASSED' | 'FAILED';
export type ReportStatus = 'PENDING' | 'UNDER_REVIEW' | 'RESOLVED' | 'REJECTED';
export type DisputeStatus = 'OPEN' | 'EVIDENCE_COLLECTION' | 'WAITING_FOR_INSPECTION' | 'UNDER_REVIEW' | 'RESOLVED' | 'CLOSED' | 'APPEALED';
export interface Participant { userId: Id; fullName: string }
export interface Conversation { id: Id; listingId?: Id; listingTitle?: string; participants: Participant[]; active: boolean; updatedAt: string }
export interface Message { id: Id; conversationId: Id; senderId: Id; senderName: string; content: string; messageType: MediaType; attachmentUrl?: string; sentAt: string; readAt?: string; deleted: boolean }
export interface InspectionDetail { id?: Id; componentName: string; score: number; conditionDescription: string; issueFound: boolean; recommendation?: string }
export interface InspectionReport { id: Id; reportCode: string; overallScore: number; result: InspectionResult; summary: string; recommendation?: string; reportFileUrl?: string; inspectedAt: string; details: InspectionDetail[]; media: Array<{ id?: Id; mediaUrl: string; mediaType: MediaType; description?: string }> }
export interface Inspection { id: Id; requesterId: Id; listingId: Id; listingTitle: string; inspectorId?: Id; requestedDate: string; scheduledDate?: string; inspectionLocation: string; customerNote?: string; estimatedFee: number; status: InspectionStatus; report?: InspectionReport }
export interface ViolationReport { id: Id; reporterId: Id; targetListingId?: Id; targetUserId?: Id; reason: string; description: string; evidenceUrl?: string; status: ReportStatus; adminResponse?: string; createdAt: string; resolvedAt?: string }
export interface DisputeEvidence { id: Id; submittedById: Id; evidenceType: MediaType; description?: string; fileUrl: string; submittedAt: string }
export interface Dispute { id: Id; orderId: Id; openedById: Id; resolvedByAdminId?: Id; supportedByInspectorId?: Id; inspectionReportId?: Id; reason: string; description: string; status: DisputeStatus; resolution?: string; refundAmount?: number; openedAt: string; resolvedAt?: string; evidence: DisputeEvidence[] }
