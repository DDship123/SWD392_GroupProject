# LookupController API

Base URL: `/api/lookups`

Controller này quản lý dữ liệu tra cứu cho `Brand` và `Category`.

## Quy ước chung

- Các API `GET` dùng để lấy danh sách public, không yêu cầu role.
- Các API `POST`, `PUT`, `PATCH` yêu cầu đăng nhập bằng tài khoản có role `ADMIN`.
- Request body dùng JSON.
- Khi field có `@NotBlank`, không được để thiếu, `null`, rỗng hoặc chỉ chứa khoảng trắng.
- Khi field `active` có `@NotNull`, phải truyền `true` hoặc `false`.

## Object Response

### Brand

```json
{
  "id": 1,
  "name": "Trek",
  "country": "USA",
  "logoUrl": "https://example.com/trek.png",
  "active": true
}
```

### Category

```json
{
  "id": 1,
  "name": "Road Bike",
  "description": "Xe đạp đua đường trường",
  "active": true
}
```

## Brand APIs

### 1. Lấy danh sách Brand đang active

```http
GET /api/lookups/brands
```

Role cần có: Không yêu cầu.

Input:

- Không có path variable.
- Không có query param.
- Không có request body.

Output `200 OK`:

```json
[
  {
    "id": 1,
    "name": "Trek",
    "country": "USA",
    "logoUrl": null,
    "active": true
  }
]
```

Ghi chú: API chỉ trả về các brand có `active = true`, sắp xếp theo `name` tăng dần.

### 2. Tạo Brand

```http
POST /api/lookups/brands
```

Role cần có: `ADMIN`.

Input body:

```json
{
  "name": "Cervelo",
  "country": "Canada",
  "logoUrl": "https://example.com/cervelo.png"
}
```

Field:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `name` | string | Yes | Tên thương hiệu, không được rỗng |
| `country` | string | No | Quốc gia của thương hiệu |
| `logoUrl` | string | No | URL logo của thương hiệu |

Output `200 OK`:

```json
{
  "id": 5,
  "name": "Cervelo",
  "country": "Canada",
  "logoUrl": "https://example.com/cervelo.png",
  "active": true
}
```

Lỗi có thể gặp:

- `400 Bad Request`: `name` rỗng hoặc request body không hợp lệ.
- `401 Unauthorized`: Chưa đăng nhập.
- `403 Forbidden`: Không có role `ADMIN`.
- `409 Conflict`: Tên brand đã tồn tại.

### 3. Cập nhật Brand

```http
PUT /api/lookups/brands/{id}
```

Role cần có: `ADMIN`.

Path variable:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `id` | number | Yes | ID của brand cần cập nhật |

Input body:

```json
{
  "name": "Cervelo Bikes",
  "country": "Canada",
  "logoUrl": "https://example.com/cervelo-new.png"
}
```

Field:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `name` | string | Yes | Tên mới của thương hiệu |
| `country` | string | No | Quốc gia mới |
| `logoUrl` | string | No | URL logo mới |

Output `200 OK`:

```json
{
  "id": 5,
  "name": "Cervelo Bikes",
  "country": "Canada",
  "logoUrl": "https://example.com/cervelo-new.png",
  "active": true
}
```

Lỗi có thể gặp:

- `400 Bad Request`: `name` rỗng hoặc request body không hợp lệ.
- `401 Unauthorized`: Chưa đăng nhập.
- `403 Forbidden`: Không có role `ADMIN`.
- `404 Not Found`: Không tìm thấy brand theo `id`.
- `409 Conflict`: Tên brand mới đã được brand khác sử dụng.

### 4. Cập nhật trạng thái Brand

```http
PATCH /api/lookups/brands/{id}/status
```

Role cần có: `ADMIN`.

Path variable:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `id` | number | Yes | ID của brand cần bật/tắt |

Input body:

```json
{
  "active": false
}
```

Field:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `active` | boolean | Yes | `true` để bật, `false` để ẩn |

Output `200 OK`:

```json
{
  "id": 5,
  "name": "Cervelo Bikes",
  "country": "Canada",
  "logoUrl": "https://example.com/cervelo-new.png",
  "active": false
}
```

Lỗi có thể gặp:

- `400 Bad Request`: Thiếu field `active` hoặc request body không hợp lệ.
- `401 Unauthorized`: Chưa đăng nhập.
- `403 Forbidden`: Không có role `ADMIN`.
- `404 Not Found`: Không tìm thấy brand theo `id`.

## Category APIs

### 1. Lấy danh sách Category đang active

```http
GET /api/lookups/categories
```

Role cần có: Không yêu cầu.

Input:

- Không có path variable.
- Không có query param.
- Không có request body.

Output `200 OK`:

```json
[
  {
    "id": 1,
    "name": "Road Bike",
    "description": "Xe đạp đua đường trường",
    "active": true
  }
]
```

Ghi chú: API chỉ trả về các category có `active = true`, sắp xếp theo `name` tăng dần.

### 2. Tạo Category

```http
POST /api/lookups/categories
```

Role cần có: `ADMIN`.

Input body:

```json
{
  "name": "Aero Road Bike",
  "description": "Xe đạp đường trường khí động học"
}
```

Field:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `name` | string | Yes | Tên loại xe, không được rỗng |
| `description` | string | No | Mô tả loại xe |

Output `200 OK`:

```json
{
  "id": 5,
  "name": "Aero Road Bike",
  "description": "Xe đạp đường trường khí động học",
  "active": true
}
```

Lỗi có thể gặp:

- `400 Bad Request`: `name` rỗng hoặc request body không hợp lệ.
- `401 Unauthorized`: Chưa đăng nhập.
- `403 Forbidden`: Không có role `ADMIN`.
- `409 Conflict`: Tên category đã tồn tại.

### 3. Cập nhật Category

```http
PUT /api/lookups/categories/{id}
```

Role cần có: `ADMIN`.

Path variable:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `id` | number | Yes | ID của category cần cập nhật |

Input body:

```json
{
  "name": "Endurance Bike",
  "description": "Xe đường trường dành cho quãng đường dài"
}
```

Field:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `name` | string | Yes | Tên mới của loại xe |
| `description` | string | No | Mô tả mới |

Output `200 OK`:

```json
{
  "id": 6,
  "name": "Endurance Bike",
  "description": "Xe đường trường dành cho quãng đường dài",
  "active": true
}
```

Lỗi có thể gặp:

- `400 Bad Request`: `name` rỗng hoặc request body không hợp lệ.
- `401 Unauthorized`: Chưa đăng nhập.
- `403 Forbidden`: Không có role `ADMIN`.
- `404 Not Found`: Không tìm thấy category theo `id`.
- `409 Conflict`: Tên category mới đã được category khác sử dụng.

### 4. Cập nhật trạng thái Category

```http
PATCH /api/lookups/categories/{id}/status
```

Role cần có: `ADMIN`.

Path variable:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `id` | number | Yes | ID của category cần bật/tắt |

Input body:

```json
{
  "active": false
}
```

Field:

| Field | Type | Required | Mô tả |
|---|---|---:|---|
| `active` | boolean | Yes | `true` để bật, `false` để ẩn |

Output `200 OK`:

```json
{
  "id": 6,
  "name": "Endurance Bike",
  "description": "Xe đường trường dành cho quãng đường dài",
  "active": false
}
```

Lỗi có thể gặp:

- `400 Bad Request`: Thiếu field `active` hoặc request body không hợp lệ.
- `401 Unauthorized`: Chưa đăng nhập.
- `403 Forbidden`: Không có role `ADMIN`.
- `404 Not Found`: Không tìm thấy category theo `id`.
