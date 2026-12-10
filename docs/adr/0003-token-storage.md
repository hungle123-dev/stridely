# ADR-0003: Access token trong bộ nhớ, refresh token trong cookie `HttpOnly`

| | |
|---|---|
| Trạng thái | Proposed |
| Ngày | 2026-12-10 |
| Liên quan | US-03, NFR-03 · [api.md](../api.md) mục 1.1, 2.1 · [architecture.md](../architecture.md) mục 6 · G8.01 mục 6.4, G8.02 mục 4.2, 5.6, 7 |

## Bối cảnh

- Backend cấp JWT access token sống 15 phút và refresh token sống 7 ngày (NFR-03).
- Frontend là Next.js chạy trong trình duyệt. Trang sản phẩm render phía server; dữ liệu riêng của người dùng (giỏ, đơn, admin) lấy ở client.
- Trình duyệt có hai mối đe dọa chính với token (G8.02 mục 5.6):
  - **XSS**: script lạ chạy trong trang đọc được mọi thứ JavaScript đọc được.
  - **CSRF**: trang lạ khiến trình duyệt gửi request kèm cookie tự động.
- Lúc dev, frontend chạy ở `localhost:3000`, API ở `localhost:8080`. Khi deploy, cả hai nằm sau một domain qua Nginx ([evolution.md](../evolution.md) mục 2, giai đoạn A). Cả hai trường hợp đều là **cùng site** (site không tính cổng), nên cookie `SameSite` dùng được.
- Project một người làm, không có identity provider riêng (không Keycloak).

## Tiêu chí

| Tiêu chí | Trọng số |
|---|---|
| Lỗ XSS không làm lộ phiên đăng nhập dài hạn | 3 |
| Chống CSRF không cần cơ chế phức tạp | 2 |
| Ít thành phần phải xây và vận hành | 2 |
| Người dùng tải lại trang vẫn còn đăng nhập | 2 |

## Các lựa chọn đã cân nhắc

### 1. Cả hai token trong `localStorage`
- Ưu: đơn giản nhất; không có CSRF vì token gắn vào header thủ công.
- Nhược: một lỗ XSS là mất refresh token 7 ngày. G8.02 mục 5.6 xếp đây là cách tệ nhất.

### 2. Access token trong bộ nhớ JS, refresh token trong cookie `HttpOnly` do backend đặt
- Ưu:
  - JavaScript không đọc được refresh token.
  - Access token chỉ sống 15 phút và mất khi đóng tab.
  - Các API nghiệp vụ dùng header `Authorization`, không dùng cookie, nên không bị CSRF.
- Nhược:
  - XSS vẫn gọi được API **trong lúc** người dùng đang mở trang. Không cách nào ở trình duyệt chặn được điều này; chỉ CSP và escape output giảm được.
  - `/auth/refresh` và `/auth/logout` dùng cookie, nên phải chống CSRF riêng cho hai endpoint này.
  - Mỗi lần tải trang phải gọi refresh một lần để lấy access token.

### 3. BFF: Next.js giữ token phía server, trình duyệt chỉ có cookie session
- Ưu: token không bao giờ vào trình duyệt; G8.02 mục 5.6 khuyến nghị cho web app.
- Nhược:
  - Next.js phải proxy **mọi** request API và giữ kho session (Redis hoặc cookie mã hóa), tức là thêm một thành phần có trạng thái.
  - Mỗi request thêm một chặng mạng.
  - Mọi API nghiệp vụ đi qua cookie session, nên chống CSRF phải áp cho toàn bộ, không chỉ hai endpoint.

### Chấm điểm (1–5)

| Tiêu chí (trọng số) | 1. localStorage | 2. Bộ nhớ + cookie refresh | 3. BFF |
|---|---|---|---|
| XSS không lộ phiên dài hạn (3) | 1 | 4 | 5 |
| Chống CSRF đơn giản (2) | 5 | 4 | 3 |
| Ít thành phần (2) | 5 | 4 | 2 |
| Tải lại trang vẫn đăng nhập (2) | 5 | 4 | 5 |
| **Tổng** | **33** | **36** | **35** |

Lựa chọn 2 và 3 gần bằng nhau. Lựa chọn 3 thắng nếu "ít thành phần" hạ xuống 1. Nghĩa là BFF là đích đến hợp lý khi project có thêm hạ tầng (Redis ở bản 2) hoặc thêm đăng nhập OAuth.

## Quyết định

Dùng **lựa chọn 2**:

1. **Đăng nhập, đăng ký, refresh** trả `{ accessToken, expiresIn, user }` trong body và đặt refresh token bằng:
   `Set-Cookie: stridely_rt=<token>; HttpOnly; Secure; SameSite=Strict; Path=/api/v1/auth; Max-Age=604800`.
   `Secure` được bỏ ở profile `dev` (HTTP). `Path` giới hạn để cookie chỉ đi tới các endpoint auth.
2. **Access token** chỉ nằm trong bộ nhớ (`features/auth` store, không persist). Mọi API nghiệp vụ dùng `Authorization: Bearer`.
3. **Khởi động phiên**: khi tải app, `AuthProvider` gọi `POST /auth/refresh` một lần; `401` nghĩa là khách chưa đăng nhập.
4. **Xoay vòng refresh token** (G8.02 mục 7.2–7.3):
   - Mỗi lần refresh cấp token mới, đánh dấu token cũ đã dùng.
   - Dùng lại token đã dùng → thu hồi cả **họ** token.
   - Cho phép **ân hạn 10 giây** để hai tab refresh cùng lúc không bị đăng xuất oan.
   - Chỉ lưu **SHA-256** của refresh token (bảng `refresh_tokens`, [erd.md](../erd.md)).
5. **Client gộp refresh** (single-flight): nhiều request cùng gặp `401` chỉ gây ra một lần refresh, rồi gửi lại.
6. **Chống CSRF cho `/auth/refresh`, `/auth/logout`**: `SameSite=Strict`, thêm kiểm header `Origin` khớp danh sách cho phép. Các endpoint khác không dùng cookie nên không cần CSRF token.
7. **Giảm thiệt hại khi có XSS**: Content-Security-Policy chặt do Next.js đặt; không dùng `dangerouslySetInnerHTML` với dữ liệu người dùng (G8.01 mục 6.4).
8. **CORS** lúc dev: chỉ cho phép `http://localhost:3000`, `allowCredentials=true`. Khi deploy cùng domain thì không cần CORS.

## Hệ quả

- (+) Lỗ XSS không lấy được refresh token; phiên bị lộ tối đa 15 phút sau khi tab đóng.
- (+) Không cần CSRF token cho phần lớn API.
- (+) Không thêm thành phần có trạng thái ở frontend.
- (−) XSS vẫn hành động được thay người dùng khi trang đang mở. Chấp nhận, giảm bằng CSP.
- (−) Mỗi lần tải trang có thêm một request refresh; trang cần đăng nhập hiện trạng thái loading ngắn.
- (−) Next.js server không biết người dùng là ai (cookie chỉ gửi tới `/api/v1/auth`), nên **không có `middleware.ts` chặn trang theo đăng nhập**. Trang cần đăng nhập là client component tự chuyển hướng; quyền thật luôn do backend kiểm.
- (−) Backend phải có bảng `refresh_tokens` và logic xoay vòng, phát hiện dùng lại.
- Cách kiểm chứng:
  - IT: dùng lại refresh token cũ → `401` và token mới nhất cũng bị thu hồi.
  - IT: hai refresh cùng lúc trong 10 giây → cả hai thành công.
  - IT: `/auth/refresh` với `Origin` lạ → `403`.
  - E2E: tải lại trang vẫn đăng nhập; đăng xuất xong tải lại thì là khách.
  - Kiểm header: cookie có `HttpOnly`, `SameSite=Strict`, `Path=/api/v1/auth`; trang có `Content-Security-Policy`.

## Khi nào xem lại

- Thêm "Đăng nhập bằng Google" (OAuth/OIDC, G8.02 mục 8–9): chuyển sang BFF (lựa chọn 3).
- Bản 2 đã có Redis và cần SSR cho trang của người dùng đăng nhập: cân nhắc BFF.
- Frontend và API phải nằm ở hai site khác nhau: `SameSite=Strict` không còn dùng được, phải xem lại toàn bộ.
