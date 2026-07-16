# Ánh xạ UML sang mã nguồn

## Package chính

| UML / nghiệp vụ | Package triển khai |
|---|---|
| Authentication, User | `security`, `entity.User`, `service.AuthService` |
| Bicycle, Listing, Brand, Category | `entity`, `ListingService`, `ListingController` |
| Favorite / Wishlist | `Wishlist`, `WishlistItem`, `WishlistService` |
| Chat thời gian thực | `Conversation`, `Message`, `ChatService`, WebSocket `/ws` |
| Order, Deposit, Payment | `OrderService`, `PaymentService` |
| Inspection | `InspectionService` và bốn entity kiểm định |
| Review, Report, Dispute | `ReviewService`, `ViolationReportService`, `DisputeService` |
| Notification | `NotificationService` |
| File Storage | `FileStorageService`, `/api/files` |
| Shipping | package `shipping` |

## Bảng liên kết và khóa

- `WishlistItem`: khóa kép `(wishlist_id, listing_id)`.
- `ConversationParticipant`: khóa kép `(conversation_id, user_id)`.
- `BuyerProfile`, `SellerProfile`, `InspectorProfile`, `AdminProfile`: dùng shared primary key với `User` thông qua `@MapsId`.
- `Order.listing_id`, `Review.order_id`, `Dispute.order_id`, `InspectionReport.request_id`: unique để bảo toàn quan hệ 1–0..1.
- `Notification.referenceId`: logical reference, không phải foreign key vật lý.

## State machine được áp dụng

- Listing: `DRAFT → PENDING_APPROVAL → ACTIVE → RESERVED → SOLD`, kèm `REJECTED`, `HIDDEN`.
- Order: `PENDING → DEPOSIT_PENDING → DEPOSIT_PAID → SELLER_CONFIRMED → PROCESSING → DELIVERED → COMPLETED`.
- Inspection: `REQUESTED → ASSIGNED → SCHEDULED → INSPECTING → COMPLETED`.
- Dispute: `OPEN → EVIDENCE_COLLECTION → UNDER_REVIEW → RESOLVED/CLOSED`.

Các service kiểm tra trạng thái trước khi cập nhật để ngăn chuyển trạng thái không hợp lệ.
