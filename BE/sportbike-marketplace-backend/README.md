# SportBike Marketplace Backend

Backend Spring Boot monolithic modular cho website kết nối mua bán xe đạp thể thao cũ. Dự án được dựng từ bộ UML gồm Use Case, Class, Sequence, Activity, State Machine, Component, Deployment và Package Diagram.

## Công nghệ

- Java 17
- Spring Boot 3.5.16
- Spring Web, Validation, Security, Data JPA, WebSocket, Actuator
- JWT HMAC-SHA256 tự triển khai, không phụ thuộc thư viện JWT bên ngoài
- H2 cho môi trường phát triển, PostgreSQL cho production
- Lombok và Maven

## Chức năng đã có

- Đăng ký/đăng nhập, JWT và phân quyền `BUYER`, `SELLER`, `INSPECTOR`, `ADMIN`.
- Seller đăng và chỉnh sửa tin; Admin duyệt hoặc từ chối tin.
- Tìm kiếm theo từ khóa, hãng, loại xe, giá, kích thước khung, tình trạng và nhãn kiểm định.
- Wishlist với bảng liên kết khóa kép.
- Chat REST và phát tin nhắn real-time qua WebSocket/STOMP.
- Tạo đơn, đặt cọc, mock payment callback, xác nhận/giao/hoàn tất đơn.
- Tạo và xử lý yêu cầu kiểm định, báo cáo chi tiết và media.
- Đánh giá Seller, báo cáo vi phạm, tranh chấp, bằng chứng và hoàn tiền.
- Notification, upload file cục bộ, báo giá vận chuyển và dashboard Admin.

## Chạy nhanh bằng H2

Yêu cầu Java 17 và Maven 3.6.3 trở lên.

```bash
mvn clean test
mvn spring-boot:run
```

Ứng dụng chạy tại `http://localhost:8080`. H2 Console: `http://localhost:8080/h2-console`.

- JDBC URL: `jdbc:h2:file:./data/sportbike`
- Username: `sa`
- Password: để trống

## Tài khoản demo

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin | `admin@sportbike.local` | `Admin@123` |
| Inspector | `inspector@sportbike.local` | `Inspector@123` |
| Seller | `seller@sportbike.local` | `Seller@123` |
| Buyer | `buyer@sportbike.local` | `Buyer@123` |

Các tài khoản chỉ được tạo khi chạy profile `dev`.

## Chạy bằng Docker và PostgreSQL

```bash
docker compose up --build
```

Trước khi triển khai thật, thay `JWT_SECRET`, mật khẩu PostgreSQL và `CORS_ALLOWED_ORIGINS` trong `docker-compose.yml`.

## WebSocket

- Handshake endpoint: `/ws`
- Client gửi tin nhắn bằng REST: `POST /api/conversations/{id}/messages`
- Client subscribe: `/topic/conversations/{id}`

Sau khi lưu message, backend phát `MessageResponse` tới topic tương ứng.

## Cấu trúc package

```text
com.sportbike.marketplace
├── config
├── controller
├── dto
├── entity
│   └── id
├── enums
├── exception
├── mapper
├── repository
├── security
├── service
├── shipping
└── util
```

Chi tiết ánh xạ UML nằm tại [`docs/UML_MAPPING.md`](docs/UML_MAPPING.md). Ví dụ request nằm tại [`docs/api-examples.http`](docs/api-examples.http).

## Ghi chú production

- Profile `prod` dùng PostgreSQL qua `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
- `ddl-auto=update` giúp chạy bản đầu nhanh. Với production chính thức, nên chuyển sang `validate` và quản lý migration bằng Flyway/Liquibase.
- Payment Gateway hiện là mock endpoint để mô phỏng callback. Thay `PaymentService.completeMock` bằng adapter VNPay/MoMo/Stripe tùy yêu cầu.
- File Storage hiện lưu local. Có thể thay `FileStorageService` bằng Cloudinary, AWS S3 hoặc Firebase Storage mà không đổi controller nghiệp vụ.
