# API: Stridely (bản 1)

| | |
|---|---|
| Trạng thái | Bản nháp |
| Ngày | 2026-12-10 |
| Liên quan | [PRD](prd.md) · [ERD](erd.md) · [architecture.md](architecture.md) mục 5.1 |

Tài liệu này là **hợp đồng** giữa frontend và backend, viết trước khi code. Khi backend chạy, nguồn sự thật chuyển sang OpenAPI sinh tự động (`/v3/api-docs`, Swagger UI ở `/swagger-ui.html`); tài liệu này giữ phần quy ước và lý do. Kiến thức nền: G4.01, G4.02.

---

## 1. Quy ước

| Chủ đề | Quy ước | Vì sao |
|---|---|---|
| Tiền tố | `/api/v1` | Có version từ ngày đầu; thêm sau là thay đổi phá vỡ (G4.01 mục 9) |
| URL | Danh từ số nhiều, chữ thường, gạch ngang: `/products`, `/order-items` | Method đã nói hành động |
| Hành động ngoài CRUD | Biến thành tài nguyên con: `POST /orders/{code}/cancellation` | Không cho `PATCH status` đi vòng luật nghiệp vụ (G4.01 mục 13) |
| Định dạng | JSON, `camelCase` | Frontend dùng thẳng |
| Thời gian | ISO-8601 UTC có `Z`: `"2026-12-10T08:30:00Z"` | Không mơ hồ múi giờ; frontend tự đổi sang giờ Việt Nam |
| Tiền | `{"amount": "1250000", "currency": "VND"}`, `amount` là chuỗi | Tránh JavaScript đọc thành số thực; thống nhất nếu sau này có USD |
| ID công khai | Sản phẩm dùng `slug`, đơn hàng dùng `code` (`STR-20261210-0001`) | URL đẹp; không lộ số lượng đơn qua ID tăng dần |
| Enum | Chuỗi in hoa: `"PENDING"` | Frontend phải chịu được giá trị lạ (có thể thêm enum mới) |
| Trường không có giá trị | Bỏ hẳn trường khỏi JSON | Nhất quán, frontend chỉ cần kiểm `undefined` |
| Tham số lạ | Trả `400` | Lỗi chính tả của client lộ ra ngay |

### 1.1. Xác thực

Session phía server ([ADR-0003](adr/0003-server-side-session.md)), không có token trong body hay header `Authorization`.

- **Cookie session** `stridely_session` (`HttpOnly; Secure; SameSite=Lax; Path=/`) do backend đặt khi đăng ký hoặc đăng nhập. Hết hạn sau 7 ngày không dùng. Frontend gửi kèm bằng `credentials: 'include'`, không đọc được và không cần đọc.
- **Token CSRF**: backend đặt cookie `XSRF-TOKEN` (đọc được bằng JavaScript) ở response đầu tiên. Mọi request **ghi** (`POST`, `PUT`, `DELETE`), kể cả đăng nhập, phải gửi lại giá trị đó qua header `X-XSRF-TOKEN`. Thiếu hoặc sai → `403 csrf-token-invalid`.
- **Mặc định là từ chối**: endpoint không có trong danh sách 🌐 ở mục 2 đều cần đăng nhập. Khách gọi đường dẫn không tồn tại cũng nhận `401`, không phải `404`, để không lộ đường dẫn nào có thật.
- Endpoint `/api/v1/admin/**` yêu cầu vai trò `ADMIN`.
- Chưa đăng nhập → `401 unauthorized`; đăng nhập nhưng không đủ quyền → `403 forbidden`.

### 1.2. Phân trang

Dùng **offset** (`page`, `limit`) cho bản 1.

```
GET /api/v1/products?page=0&limit=20
```

```json
{
  "items": [ ... ],
  "page": 0,
  "limit": 20,
  "totalItems": 137,
  "totalPages": 7
}
```

- `limit` mặc định 20, tối đa 100; lớn hơn → `400`.
- Đã cân nhắc **cursor** (G4.01 mục 8.3): đúng hơn khi dữ liệu thay đổi liên tục và nhanh ở trang sâu. Loại cho bản 1 vì: danh mục sản phẩm ít thay đổi, giao diện cửa hàng cần hiện "trang 3/7" và nhảy trang, số sản phẩm nhỏ (≤ 10.000). Xem lại nếu NFR-02 không đạt ở trang sâu.

### 1.3. Lỗi: Problem Details (RFC 9457)

Mọi lỗi trả `Content-Type: application/problem+json`:

```json
{
  "type": "https://stridely.dev/problems/out-of-stock",
  "title": "Sản phẩm không đủ hàng",
  "status": 409,
  "detail": "Biến thể AR-BLK-42 chỉ còn 1, yêu cầu 2.",
  "instance": "/api/v1/orders",
  "requestId": "6f1c2a9e",
  "items": [ { "sku": "AR-BLK-42", "available": 1, "requested": 2 } ]
}
```

Lỗi `422 validation-error` có thêm `errors`, mỗi phần tử ứng với một trường (tên trường khớp body request) để frontend hiện lỗi dưới đúng ô:

```json
{
  "type": "https://stridely.dev/problems/validation-error",
  "title": "Dữ liệu không hợp lệ",
  "status": 422,
  "instance": "/api/v1/auth/register",
  "requestId": "a41d07c3",
  "errors": [
    { "field": "password", "code": "too-short", "message": "Mật khẩu phải có ít nhất 8 ký tự." }
  ]
}
```

| Status | Khi nào | Ví dụ |
|---|---|---|
| `400` | Request sai **hình dạng**: JSON hỏng, sai kiểu, tham số query lạ hoặc sai | `quantity: "abc"`, `?limit=500` |
| `401` | Chưa đăng nhập hoặc session hết hạn | |
| `403` | Không đủ quyền, hoặc thiếu token CSRF | Khách hàng gọi API admin (`forbidden`); `POST` thiếu `X-XSRF-TOKEN` (`csrf-token-invalid`) |
| `404` | Không tìm thấy | `GET /products/khong-ton-tai` |
| `429` | Gửi quá nhiều lần trong thời gian ngắn; header `Retry-After` cho biết bao nhiêu giây nữa thử lại | Đăng nhập sai 5 lần trong 15 phút (`login-locked`, [ADR-0004](adr/0004-login-throttling.md)) |
| `409` | Xung đột **trạng thái** | Hết hàng, đơn đã giao không hủy được, email đã dùng |
| `422` | Body JSON đúng hình dạng nhưng **giá trị** không hợp lệ, kể cả thiếu trường bắt buộc | Mật khẩu < 8 ký tự, số lượng ≤ 0 |
| `500` | Lỗi bất ngờ phía server | Chỉ có câu chung chung + `requestId`, không có stack trace |

Frontend rẽ nhánh theo `type`, không theo `detail` (câu chữ có thể đổi).

Mã `code` trong `errors[]` của `422`: `required`, `too-short`, `too-long`, `too-small`, `too-large`, `not-allowed`, `invalid`.

Danh sách `type` bản 1: `validation-error`, `invalid-input`, `unauthorized`, `forbidden`, `csrf-token-invalid`, `not-found`, `email-already-used`, `invalid-credentials`, `login-locked`, `out-of-stock`, `cart-full`, `cart-empty`, `invalid-order-transition`, `sku-already-exists`, `idempotency-key-reused`, `internal-error` (500).

### 1.4. Gửi lại an toàn (idempotency)

- `GET`, `PUT`, `DELETE` vốn idempotent.
- `POST /api/v1/orders` **bắt buộc** header `Idempotency-Key` (UUID do frontend sinh mỗi lần bấm "Đặt hàng"). Gửi lại cùng key và cùng nội dung → trả lại **đúng đơn đã tạo** với `201`, không tạo đơn mới. Cùng key nhưng khác nội dung → `422 idempotency-key-reused`.
- Vì sao: mạng chập chờn, người dùng bấm hai lần, hoặc frontend tự thử lại sau timeout đều có thể tạo hai đơn và trừ kho hai lần (G4.01 mục 4.3, G4.12).
- Bản 1 lưu key trong cột `orders.idempotency_key` (unique theo user), không cần bảng riêng.

---

## 2. Endpoint bản 1

Ký hiệu quyền: 🌐 ai cũng gọi được · 👤 cần đăng nhập · 🔑 cần `ADMIN`. Mọi request ghi cần thêm header `X-XSRF-TOKEN` (mục 1.1).

### 2.1. Auth và tài khoản (US-03)

| Method | Path | Quyền | Mô tả | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| POST | `/auth/register` | 🌐 | Đăng ký và đăng nhập luôn | `201` + `UserResponse` + cookie session | `409 email-already-used`, `422` |
| POST | `/auth/login` | 🌐 | Đăng nhập; đổi session ID | `200` + `UserResponse` + cookie session | `401 invalid-credentials`, `429 login-locked` |
| POST | `/auth/logout` | 👤 | Xóa session | `204` | |
| GET | `/me` | 👤 | Người đang đăng nhập; frontend gọi khi tải trang để biết đã đăng nhập chưa | `200` + `UserResponse` | `401` |
| GET | `/me/addresses` | 👤 | Danh sách địa chỉ | `200` | |
| POST | `/me/addresses` | 👤 | Thêm địa chỉ | `201` | `422` |
| PUT | `/me/addresses/{id}` | 👤 | Sửa địa chỉ | `200` | `404` |
| DELETE | `/me/addresses/{id}` | 👤 | Xóa địa chỉ | `204` | `404` |

Request đăng ký (`/auth/login` chỉ có `email`, `password`):

```json
{ "email": "An@Example.com", "password": "mat-khau-du-dai", "fullName": "Nguyễn An" }
```

- `email` được chuẩn hóa: bỏ khoảng trắng hai đầu, chữ thường. `An@Example.com` và `an@example.com` là một tài khoản.
- `password` từ 8 đến 128 ký tự, không bắt chữ hoa, số hay ký tự đặc biệt (NIST SP 800-63B, G8.02 mục 3.5).
- Sai mật khẩu và email không tồn tại trả **cùng** `401 invalid-credentials`, để không dò được email nào đã đăng ký qua trang đăng nhập.
- Đăng ký với email đã dùng thì vẫn báo `409 email-already-used`, tức là trang đăng ký **có** lộ email nào đã đăng ký. Chấp nhận cho bản 1: người dùng cần biết vì sao không đăng ký được, và cách chặn triệt để (gửi email xác minh cho cả hai trường hợp) cần hệ thống gửi email, chưa có ở bản 1.

`UserResponse`:

```json
{ "id": "0193b0f2-...", "email": "an@example.com", "fullName": "Nguyễn An", "role": "CUSTOMER" }
```

### 2.2. Catalog (US-01, US-02)

| Method | Path | Quyền | Mô tả |
|---|---|---|---|
| GET | `/categories` | 🌐 | Cây danh mục |
| GET | `/products` | 🌐 | Danh sách có lọc, sắp xếp, phân trang |
| GET | `/products/{slug}` | 🌐 | Chi tiết, kèm biến thể và ảnh |

Tham số của `GET /products`:

| Tham số | Ví dụ | Ghi chú |
|---|---|---|
| `category` | `running` | slug danh mục, gồm cả danh mục con |
| `gender` | `MEN` | |
| `size` | `42` | chỉ trả sản phẩm còn ít nhất một biến thể size này **còn hàng** |
| `color` | `black` | như `size`; có cả `size` và `color` thì phải là **cùng một** biến thể còn hàng |
| `minPrice`, `maxPrice` | `1000000` | VND, so với `priceFrom`; `minPrice > maxPrice` → `400` |
| `q` | `runner` | tìm theo tên |
| `sort` | `newest`, `price_asc`, `price_desc` | chỉ nhận giá trị trong danh sách này |
| `page`, `limit` | `0`, `20` | |

- Danh mục không tồn tại → trang rỗng, không phải `404` (bộ lọc không khớp gì).
- Sản phẩm hết hàng vẫn hiện trong danh sách (khi không lọc size, màu), kèm `inStock: false`.
- Tham số sai → `400 invalid-input`, `errors` chỉ rõ tham số: `{ "field": "limit", "code": "too-large", ... }`. Các `code`: `too-large`, `too-small`, `too-long`, `not-allowed`, `invalid-format`, `unknown-parameter`, `less-than-min-price`.

Response rút gọn của `GET /products?category=running&size=42&sort=price_asc`:

```json
{
  "items": [
    { "slug": "pace-one", "name": "Pace One", "gender": "UNISEX",
      "category": { "slug": "running", "name": "Giày chạy bộ" },
      "priceFrom": { "amount": "1290000", "currency": "VND" }, "inStock": true }
  ],
  "page": 0, "limit": 20, "totalItems": 6, "totalPages": 1
}
```

Response rút gọn của `GET /products/air-runner`:

```json
{
  "slug": "air-runner",
  "name": "Air Runner",
  "description": "...",
  "gender": "UNISEX",
  "category": { "slug": "running", "name": "Giày chạy bộ" },
  "priceFrom": { "amount": "1890000", "currency": "VND" },
  "images": [ { "url": "https://...", "color": "black" } ],
  "variants": [
    { "id": "0b6f1c2e-...", "sku": "AR-BLK-41", "size": "41", "color": "black",
      "price": { "amount": "1890000", "currency": "VND" }, "inStock": true },
    { "id": "7d2a9e41-...", "sku": "AR-BLK-42", "size": "42", "color": "black",
      "price": { "amount": "1890000", "currency": "VND" }, "inStock": false }
  ]
}
```

Khách chỉ thấy `inStock` (còn hay hết), không thấy số tồn kho chính xác: đây là thông tin kinh doanh.

- Chỉ sản phẩm `ACTIVE` có ít nhất một biến thể mới xem được, cùng luật với danh sách. Sản phẩm ẩn, đang soạn, không có biến thể hoặc không tồn tại đều trả `404 not-found`, để không lộ là sản phẩm ẩn có tồn tại.
- `images[].color` là `null` khi ảnh dùng chung cho mọi màu.
- Thứ tự `variants` chỉ ổn định, không có nghĩa: giao diện tự sắp size theo thang (39 < 40, S < M < L).

### 2.3. Giỏ hàng (US-04)

| Method | Path | Quyền | Mô tả | Lỗi chính |
|---|---|---|---|---|
| GET | `/cart` | 👤 | Xem giỏ, kèm tạm tính; chưa có giỏ thì trả giỏ rỗng | |
| PUT | `/cart/items/{variantId}` | 👤 | Đặt số lượng 1–10 (body `{"quantity": 2}`); chưa có dòng thì thêm | `404 not-found`, `409 out-of-stock`, `409 cart-full`, `422` |
| DELETE | `/cart/items/{variantId}` | 👤 | Xóa một dòng; dòng không có thì không làm gì | |
| POST | `/cart/merge` | 👤 | Gộp giỏ tạm (lưu ở trình duyệt khi chưa đăng nhập) vào giỏ tài khoản; body `{"items": [{"variantId": "...", "quantity": 2}]}`, tối đa 20 dòng | `422` |

Mọi endpoint trả `200` kèm **cả giỏ** (`CartResponse`), kể cả `DELETE`: frontend thay cả giỏ trong cache, khỏi gọi lại `GET`.

```json
{
  "items": [{
    "variantId": "01a2...", "sku": "AR3-BLA-41", "productName": "Aero Run 3", "productSlug": "aero-run-3",
    "size": "41", "color": "black", "unitPrice": {"amount": "1890000", "currency": "VND"},
    "quantity": 2, "lineTotal": {"amount": "3780000", "currency": "VND"}, "inStock": true
  }],
  "subtotal": {"amount": "3780000", "currency": "VND"}
}
```

- Dùng `PUT` với số lượng tuyệt đối thay vì `POST` "thêm 1": gửi lại nhiều lần vẫn cho cùng kết quả. "Thêm vào giỏ" gửi số đang có + 1.
- Giá là giá hiện tại của catalog, chưa chốt; đặt hàng mới chốt (US-05). `inStock` là tồn kho đủ cho **số lượng của dòng**, không trả số tồn kho.
- `409 out-of-stock`: số lượng lớn hơn tồn kho, giỏ giữ nguyên. `409 cart-full`: thêm dòng thứ 21. `404`: biến thể không có, hoặc sản phẩm chưa bán hay đã ẩn.
- Dòng của sản phẩm vừa bị ẩn không hiện trong giỏ (vẫn nằm trong database, hiện lại nếu bán lại).
- `merge` không báo lỗi nghiệp vụ: cộng dồn số lượng, cắt về 10 và về tồn kho, bỏ qua dòng hết hàng, sản phẩm đã ẩn hoặc vượt 20 dòng; không bao giờ giảm số lượng đã có. Khách vừa đăng nhập không nên gặp lỗi vì giỏ cũ của chính mình.

### 2.4. Đơn hàng (US-05, US-06)

| Method | Path | Quyền | Mô tả | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| POST | `/orders` | 👤 | Đặt hàng từ giỏ (header `Idempotency-Key`) | `201` + `Location` | `409 out-of-stock`, `409 cart-empty`, `422` |
| GET | `/orders` | 👤 | Đơn của tôi, mới nhất trước | `200` | |
| GET | `/orders/{code}` | 👤 | Chi tiết một đơn của tôi | `200` | `404` (cả khi đơn là của người khác) |
| POST | `/orders/{code}/cancellation` | 👤 | Hủy đơn `PENDING` | `200` | `409 invalid-order-transition` |

Body của `POST /orders`: `{"addressId": 5, "note": "Giao giờ hành chính"}`. Hàng lấy từ giỏ trên server, không lấy từ body: giá và số lượng không tin vào client.

Đơn của người khác trả `404` chứ không phải `403`, để không lộ là đơn đó tồn tại.

### 2.5. Admin (US-07, US-08)

| Method | Path | Mô tả |
|---|---|---|
| GET | `/admin/products` | Danh sách, gồm cả `DRAFT`, `HIDDEN` |
| POST | `/admin/products` | Tạo sản phẩm |
| PUT | `/admin/products/{id}` | Sửa thông tin |
| POST | `/admin/products/{id}/variants` | Thêm biến thể (`409 sku-already-exists`) |
| PUT | `/admin/variants/{id}` | Sửa giá (optimistic locking bằng `version`; lệch → `409`) |
| POST | `/admin/variants/{id}/stock-adjustments` | Nhập kho hoặc điều chỉnh (body `{"delta": 20, "reason": "restock"}`); aggregate `StockItem` |
| POST | `/admin/products/{id}/images` | Tải ảnh lên (multipart) |
| DELETE | `/admin/images/{id}` | Xóa ảnh |
| GET | `/admin/orders?status=PENDING` | Danh sách đơn, lọc theo trạng thái |
| GET | `/admin/orders/{code}` | Chi tiết, kèm lịch sử trạng thái |
| POST | `/admin/orders/{code}/status-changes` | Đổi trạng thái (body `{"to": "CONFIRMED"}`); sai luật → `409 invalid-order-transition` |

Tất cả 🔑.

---

## 3. Test case mức API (viết trước khi code)

Dùng `@WebMvcTest` cho hình dạng và mã lỗi; `@SpringBootTest` + Testcontainers cho các case cần database thật (đánh dấu IT).

| # | Given | When | Then |
|---|---|---|---|
| 1 | — | `GET /products?limit=1000` | `400`, `application/problem+json` |
| 2 | — | `GET /products?sort=abc` | `400` |
| 3 | Sản phẩm có biến thể size 42 hết hàng, size 41 còn | `GET /products?size=42` | Sản phẩm không có trong kết quả |
| 4 | — | `GET /products/khong-co` | `404`, `type` kết thúc bằng `/not-found` |
| 5 | Chưa đăng nhập | `GET /cart` | `401` |
| 6 | Đăng nhập là khách | `GET /admin/orders` | `403` |
| 7 | Tồn kho 1 | `PUT /cart/items/{id}` với `quantity: 2` | `409 out-of-stock`, giỏ không đổi |
| 8 (IT) | Giỏ hợp lệ | `POST /orders` hai lần cùng `Idempotency-Key` | Cả hai `201` cùng `code`; database có 1 đơn; tồn kho chỉ trừ một lần |
| 9 (IT) | Tồn kho 10, 50 người cùng đặt 1 đôi | `POST /orders` đồng thời | Đúng 10 đơn `201`, 40 `409 out-of-stock`, tồn kho = 0 (NFR-01) |
| 10 | Đơn `DELIVERED` | Admin đổi sang `PENDING` | `409 invalid-order-transition` |
| 11 | Đơn của user A | User B `GET /orders/{code}` | `404` |
| 12 | Service ném `NullPointerException` | Bất kỳ request | `500`, body có `requestId`, không có tên class Java |
| 13 | — | Body `{"quantity": "abc"}` | `400` |
| 14 | — | Body `{"quantity": 0}` | `422` |
