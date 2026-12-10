# ADR-0003: Đăng nhập bằng session phía server, không dùng JWT

| | |
|---|---|
| Trạng thái | Accepted |
| Ngày | 2026-12-10 |
| Liên quan | US-03, NFR-03 · [ADR-0004](0004-login-throttling.md) · [api.md](../api.md) mục 1.1, 2.1 · [architecture.md](../architecture.md) mục 6.5 · G8.01 mục 6.4, G8.02 mục 4, 5.6, 6 |

## Bối cảnh

- Stridely có **một** frontend (Next.js chạy trong trình duyệt) và **một** backend (Spring Boot). Không có app mobile, không có service khác gọi API, không có bên thứ ba.
- Không có identity provider riêng (không Keycloak), không có "Đăng nhập bằng Google" ở bản 1.
- Lúc dev, frontend chạy ở `localhost:3000`, API ở `localhost:8080`. Khi deploy, cả hai nằm sau một domain qua Nginx ([evolution.md](../evolution.md) giai đoạn A). Cả hai trường hợp đều là **cùng site** (site không tính cổng), nên cookie `SameSite` dùng được.
- Trình duyệt có hai mối đe dọa chính (G8.02 mục 5.6):
  - **XSS**: script lạ chạy trong trang, đọc được mọi thứ JavaScript đọc được.
  - **CSRF**: trang lạ khiến trình duyệt gửi request kèm cookie tự động.
- Bản nháp đầu của ADR này chọn JWT access token trong bộ nhớ + refresh token xoay vòng trong cookie, nhưng chưa từng so JWT với session. G8.02 mục 6.3 nói thẳng: *với một web app và một backend, session thuần là lựa chọn đơn giản và đúng*; lý do thật để dùng JWT là kiến trúc (auth server riêng, nhiều API, client không phải trình duyệt), không phải "hiện đại hơn" hay "scale tốt hơn" (mục 6.2).

## Tiêu chí

| Tiêu chí | Trọng số |
|---|---|
| Lỗ XSS không lấy được credential đăng nhập | 3 |
| Đăng xuất, khóa tài khoản có hiệu lực **ngay** | 2 |
| Ít thành phần phải tự xây và tự bảo trì | 2 |
| Người dùng tải lại trang vẫn còn đăng nhập | 1 |

## Các lựa chọn đã cân nhắc

### 1. JWT access token trong bộ nhớ, refresh token trong cookie `HttpOnly` (bản nháp cũ)
- Ưu:
  - API không tra kho mỗi request, chỉ kiểm chữ ký.
  - Hợp nếu sau này có mobile app hoặc service khác cùng xác minh token.
- Nhược:
  - Tự xây nhiều: ký và kiểm JWT, quản lý khóa bí mật, bảng `refresh_tokens`, xoay vòng theo họ, phát hiện dùng lại, ân hạn cho hai tab, client gộp refresh khi nhiều request cùng `401`.
  - Đăng xuất không có hiệu lực ngay: access token đã cấp vẫn dùng được tới khi hết 15 phút (G8.02 mục 5.5).
  - Mỗi lần tải trang phải gọi refresh trước khi biết người dùng là ai.

### 2. Session phía server, trình duyệt chỉ giữ cookie `HttpOnly`
- Ưu:
  - JavaScript không đọc được cookie: XSS không lấy được session.
  - Đăng xuất hoặc khóa là xóa dòng session, có hiệu lực ngay.
  - Spring Security và Spring Session làm sẵn gần hết: lưu session, đổi session ID khi đăng nhập, đăng xuất, CSRF.
- Nhược:
  - Cookie tự gửi theo mọi request, nên **mọi** API ghi phải chống CSRF (token), không chỉ vài endpoint.
  - Mỗi request tra kho session một lần. Ở quy mô này dưới 1 ms (G8.02 mục 6.2).
  - Nhiều instance backend phải dùng chung kho session (G8.02 mục 4.4).

### 3. BFF: Next.js giữ token phía server, trình duyệt chỉ có cookie session
- Ưu: token không bao giờ vào trình duyệt; hợp khi có OAuth/OIDC.
- Nhược: Next.js phải proxy mọi request API và giữ kho session riêng, thêm một chặng mạng. Với một backend tự viết, đây là lựa chọn 2 cộng thêm một lớp trung gian.

### Chấm điểm (1–5)

| Tiêu chí (trọng số) | 1. JWT + refresh | 2. Session | 3. BFF |
|---|---|---|---|
| XSS không lấy được credential (3) | 4 | 5 | 5 |
| Đăng xuất có hiệu lực ngay (2) | 2 | 5 | 5 |
| Ít thành phần tự xây (2) | 2 | 5 | 2 |
| Tải lại trang vẫn đăng nhập (1) | 4 | 5 | 5 |
| **Tổng** | **24** | **40** | **34** |

## Quyết định

Dùng **lựa chọn 2**, với Spring Security + Spring Session JDBC:

1. **Kho session** là PostgreSQL (bảng `spring_session`, `spring_session_attributes`, tạo bằng Flyway). Không thêm Redis ở bản 1.
2. **Cookie** `stridely_session`: `HttpOnly; SameSite=Lax; Path=/`, có `Secure` ở mọi môi trường trừ máy dev (HTTP). Khai báo bằng code (`SessionConfig`) để test và production giống hệt nhau.
3. **Thời hạn**: hết hạn sau **7 ngày không dùng**. Mỗi request kéo dài lại.
4. **Đăng ký, đăng nhập** thành công thì **đổi session ID** rồi mới gắn người dùng vào session, chống session fixation (G8.02 mục 4.3). Response trả thông tin người dùng, không có token.
5. **Đăng xuất**: `POST /api/v1/auth/logout` xóa session, trả `204`.
6. **CSRF**: token kiểu SPA của Spring Security. Backend đặt cookie `XSRF-TOKEN` (JavaScript đọc được); frontend gửi lại giá trị qua header `X-XSRF-TOKEN` cho mọi request ghi. Trang khác không đọc được cookie của Stridely nên không giả được header. `SameSite=Lax` là lớp thứ hai.
7. **Mặc định là từ chối**: endpoint không khai báo trong `SecurityConfig` đòi đăng nhập. Chỉ danh sách công khai (xem hàng, đăng ký, đăng nhập, health, OpenAPI) mở cho khách.
8. **Giảm thiệt hại khi có XSS**: Content-Security-Policy do Next.js đặt; không dùng `dangerouslySetInnerHTML` với dữ liệu người dùng (G8.01 mục 6.4).
9. *(Thay bởi [ADR-0005](0005-nginx-single-origin-in-dev.md): dev cũng đi qua Nginx, không còn CORS.)* **CORS** lúc dev: chỉ `http://localhost:3000`, `allowCredentials=true`, cho phép header `X-XSRF-TOKEN`. Khi deploy cùng domain thì không cần CORS.

## Hệ quả

- (+) Không tự viết code ký, xoay vòng hay thu hồi token. US-03 gọn lại từ ba PR còn hai (backend, frontend).
- (+) Đăng xuất có hiệu lực ngay. Sau này làm "đăng xuất mọi thiết bị" chỉ cần xóa các session theo cột `principal_name` (đã là ID người dùng).
- (+) Next.js server cũng nhận được cookie (cùng site), nên sau này có thể chuyển hướng phía server nếu cần.
- (−) Mọi API ghi cần token CSRF; frontend phải gửi header `X-XSRF-TOKEN`. Quên thì bị `403 csrf-token-invalid`, lộ ra ngay khi test.
- (−) Mỗi request tra một dòng trong `spring_session`. Đo lại khi làm NFR-02.
- (−) XSS vẫn hành động được thay người dùng khi trang đang mở. Không cách nào ở trình duyệt chặn hẳn; giảm bằng CSP.
- Cách kiểm chứng (`AuthApiIT`, `AuthorizationMatrixIT`):
  - Đăng ký rồi gọi `/me` bằng cookie session → `200`; đăng xuất rồi gọi lại → `401`.
  - Cookie có `HttpOnly`, `SameSite=Lax`, `Secure`.
  - Session ID đổi sau khi đăng nhập.
  - `POST` không có token CSRF → `403 csrf-token-invalid`.
  - Ma trận quyền: khách, khách hàng, admin với từng nhóm endpoint; đường dẫn lạ với khách → `401`.

## Khi nào xem lại

- Có mobile app, service khác, hoặc bên thứ ba cần gọi API: thêm JWT cho các client đó (G8.02 mục 6.3), giữ session cho web.
- Thêm "Đăng nhập bằng Google" (OAuth/OIDC, G8.02 mục 8–9): cân nhắc BFF hoặc Spring Authorization Server.
- Chạy từ hai instance backend trở lên mà PostgreSQL thành điểm nghẽn vì tra session: chuyển kho session sang Redis ([evolution.md](../evolution.md) giai đoạn B). Chỉ đổi dependency và cấu hình, code không đổi.
- Frontend và API phải nằm ở hai site khác nhau: `SameSite` không còn bảo vệ được, phải xem lại toàn bộ.
