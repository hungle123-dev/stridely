# ADR-0005: Dùng Nginx ngay từ lúc dev để web và API chung một origin

| | |
|---|---|
| Trạng thái | Accepted |
| Ngày | 2026-12-10 |
| Liên quan | US-03, NFR-03, ADR-0003 (mục 9), ADR-0004 (mục 6), [evolution.md](../evolution.md) mục 1 |

## Bối cảnh

- Frontend chạy ở `localhost:3000`, API ở `localhost:8080`. Trình duyệt coi đây là hai origin, nên lúc dev phải bật CORS (ADR-0003 mục 9). Khi deploy, Nginx gộp cả hai về một domain (evolution.md giai đoạn A).
- Khi làm frontend của US-03, đăng xuất trên trình duyệt báo lỗi dù backend đã xóa session. Nguyên nhân: CORS khai báo ở Spring MVC chỉ áp cho request đi tới controller. Response do Spring Security tự trả (đăng xuất `204`, `401`, `403` CSRF) không có header CORS, nên trình duyệt chặn. curl và MockMvc không kiểm CORS nên test không bắt được.
- Như vậy dev và deploy đang chạy theo hai cấu hình khác nhau. Lỗi kiểu này chỉ lộ ra ở một trong hai môi trường.

## Tiêu chí

1. Dev giống deploy: cùng cách trình duyệt gọi API, cùng cookie, cùng CSP.
2. Ít cấu hình bảo mật phải giữ đồng bộ (CORS, danh sách origin).
3. Không làm hỏng khóa đăng nhập theo IP (ADR-0004).
4. Vẫn giữ hot reload của backend và frontend.

## Các lựa chọn đã cân nhắc

### 1. Giữ CORS, chuyển cấu hình sang Spring Security (`CorsConfigurationSource`)
- Ưu: sửa nhỏ; không thêm container.
- Nhược: dev vẫn khác deploy; phải giữ danh sách origin, header được phép, `allowCredentials`; mỗi lần đổi cổng frontend phải đổi cả backend.

### 2. Next.js `rewrites` chuyển `/api/*` sang backend
- Ưu: không thêm container.
- Nhược: Next.js thành proxy cho cả request ghi. Deploy vẫn dùng Nginx, nên dev và deploy dùng hai proxy khác nhau.

### 3. Nginx trong Docker Compose: `/api/` tới Spring Boot, còn lại tới Next.js
- Ưu: giống deploy (G9.01 mục 6.2); bỏ hẳn CORS; cookie và CSRF cùng origin; CSP chỉ cần `connect-src 'self'`.
- Nhược: thêm một container và một file cấu hình; backend thấy IP của Nginx, phải cấu hình để thấy IP người dùng.

## Quyết định

Chọn **3**.

1. `compose.yaml` có service `web` (Nginx), mở `http://localhost:${WEB_PORT:-8000}`. Cấu hình ở `nginx/dev.conf.template`: `/api/` tới `host.docker.internal:${BACKEND_PORT}`, còn lại tới `host.docker.internal:${FRONTEND_PORT}` (có WebSocket cho hot reload).
2. Backend bỏ toàn bộ CORS (`stridely.cors.*`, `http.cors()`).
3. Frontend gọi API bằng đường dẫn tương đối (`/api/v1/...`), không còn `NEXT_PUBLIC_API_URL`. Server Next.js vẫn gọi thẳng backend qua `STRIDELY_API_URL` (server tới server, không qua trình duyệt).
4. **IP người dùng** (thay ADR-0004 mục 6):
   - Nginx **ghi đè** `X-Forwarded-For` bằng `$remote_addr`, không nối thêm, nên header client tự gửi bị bỏ.
   - Backend đặt `server.forward-headers-strategy: native`: Tomcat chỉ đọc header này khi kết nối đến từ địa chỉ nội bộ (`server.tomcat.remoteip.internal-proxies`), rồi đặt lại `remoteAddr`. Code vẫn chỉ đọc `remoteAddr`.

## Hệ quả

- (+) Lỗi CORS trên response của Spring Security biến mất từ gốc, không phải vá từng chỗ.
- (+) Bớt cấu hình bảo mật: không còn danh sách origin, CSP không cần biết địa chỉ API.
- (−) Lúc dev phải chạy thêm `docker compose up -d` cho Nginx, và mở web qua cổng 8000 thay vì 3000.
- (−) Gọi thẳng backend từ chính máy chạy backend (127.0.0.1 là địa chỉ nội bộ) thì `X-Forwarded-For` vẫn được tin. Chỉ đúng lúc dev; khi deploy, cổng backend không mở ra ngoài.
- Cách kiểm chứng: qua Nginx, luồng khách → đăng ký → `/me` 200 → đăng xuất 204 → `/me` 401 chạy đúng; 5 lần sai mật khẩu, mỗi lần giả một `X-Forwarded-For` khác nhau, vẫn bị khóa ở lần thứ 5.

## Khi nào xem lại

- Khi deploy (evolution.md giai đoạn A): dùng lại file cấu hình này, thêm TLS, HSTS và rate limit theo IP.
- Nếu có client khác origin thật sự cần gọi API (app mobile, domain khác): lúc đó mới thêm CORS, khai báo cho Spring Security.
