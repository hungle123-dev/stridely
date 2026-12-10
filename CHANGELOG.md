# Changelog

Theo [Keep a Changelog](https://keepachangelog.com/vi/1.1.0/) và [SemVer](https://semver.org/lang/vi/).

## [Unreleased]

### Added
- US-04 (backend): giỏ hàng `GET /api/v1/cart`, `PUT` và `DELETE /api/v1/cart/items/{variantId}`, `POST /api/v1/cart/merge`; mọi endpoint trả cả giỏ kèm tạm tính. `PUT` đặt số lượng tuyệt đối 1–10; vượt tồn kho trả `409 out-of-stock` và giữ số lượng cũ; dòng thứ 21 trả `409 cart-full`. Gộp giỏ tạm cộng dồn số lượng, cắt về giới hạn và tồn kho, không báo lỗi. Ghi giỏ khóa dòng bằng `SELECT ... FOR UPDATE` để hai tab không ghi đè nhau (erd.md quyết định 6). Cart hỏi giá, tồn kho qua `CatalogApi`, API công khai đầu tiên giữa hai module.
- US-04 (frontend): nút "Thêm vào giỏ" chạy thật; trang `/cart` đổi số lượng, xóa dòng, hiện tạm tính và dòng không đủ hàng; header có link "Giỏ hàng (n)". Khách chưa đăng nhập dùng giỏ tạm ở `localStorage`; đăng nhập xong giỏ tạm được gộp vào giỏ tài khoản.
- US-03 (frontend): trang `/login`, `/register`; header hiện "Xin chào, <tên>" và nút đăng xuất, hoặc link đăng nhập kèm `?next=` để quay lại trang đang xem. Lỗi hiện đúng chỗ: sai mật khẩu báo chung, bị khóa báo số phút từ `Retry-After`, email đã dùng, `422` dưới đúng ô. `?next=` chỉ nhận đường dẫn trong site (chặn open redirect).
- Frontend gọi API từ trình duyệt qua `lib/browser-api-client.ts`: cùng origin nên tự gửi cookie session, header `X-XSRF-TOKEN`, tự gửi lại một lần khi token CSRF đổi. ESLint cấm `fetch` ngoài `lib/`.
- Lúc dev, Nginx (Docker Compose, cổng 8000) gộp web và API về một origin: `/api/` tới Spring Boot, còn lại tới Next.js. Bỏ CORS ở backend và `NEXT_PUBLIC_API_URL` ở frontend. Backend đọc IP người dùng từ `X-Forwarded-For` do Nginx ghi đè, chỉ khi kết nối đến từ proxy nội bộ (ADR-0005).
- Header bảo mật cho mọi trang: `Content-Security-Policy`, `X-Content-Type-Options`, `Referrer-Policy`.
- US-03 (backend): đăng ký `POST /api/v1/auth/register`, đăng nhập `/auth/login`, đăng xuất `/auth/logout`, `GET /api/v1/me`. Session phía server lưu trong PostgreSQL (Spring Session JDBC), cookie `HttpOnly; SameSite=Lax; Secure`, đổi session ID khi đăng nhập, chống CSRF bằng cookie `XSRF-TOKEN` + header `X-XSRF-TOKEN` (ADR-0003). Mật khẩu băm bằng Argon2id. Sai mật khẩu 5 lần trong 15 phút từ cùng IP thì khóa cặp (email, IP) 15 phút, trả `429` kèm `Retry-After` (ADR-0004).
- Phân quyền mặc định là từ chối: endpoint không khai báo công khai đều cần đăng nhập; `/api/v1/admin/**` cần `ADMIN`. `401`, `403` trả Problem Details.
- Body JSON không hợp lệ trả `422 validation-error` kèm `errors` cho từng trường.
- US-01: danh sách sản phẩm `GET /api/v1/products` lọc theo danh mục (gồm danh mục con), giới tính, size và màu còn hàng, khoảng giá, tên; sắp xếp, phân trang; trang `/products` với bộ lọc trên URL.
- US-02: chi tiết sản phẩm `GET /api/v1/products/{slug}` (biến thể chỉ có cờ còn hàng, sản phẩm ẩn trả `404`); trang `/products/[slug]` chọn màu và size, size hết hàng bị mờ và không chọn được, bấm "Thêm vào giỏ" khi chưa chọn size thì nhắc chọn size. Thẻ sản phẩm trong danh sách dẫn tới trang chi tiết.
- Tham số query lạ hoặc sai trả `400 invalid-input` kèm `errors` cho từng tham số.
- ID dùng UUID v7 (erd.md quyết định 1).
- Bộ tài liệu nền: PRD, ERD, kiến trúc, ADR-0001..0003, API, chiến lược test, coding conventions, glossary.
- Walking skeleton: monorepo, Docker Compose (PostgreSQL 18), backend Spring Boot 4 (modular monolith, hexagonal) với Flyway, health check, `GET /api/v1/categories`; frontend Next.js 16 hiển thị cây danh mục.
- Test kiến trúc (Spring Modulith, ArchUnit, eslint-plugin-boundaries), integration test với Testcontainers, CI GitHub Actions.

### Changed
- Frontend bỏ Zustand khỏi stack dự kiến: giỏ tạm dùng `useSyncExternalStore` của React (ghi chú trong ADR-0002).

### Fixed
- Trang `/products`: giá trị bộ lọc trên URL mà backend từ chối (ví dụ `?color=Black`, `?page=99999999999`) giờ bị bỏ qua, thay vì làm trang chỉ còn thông báo lỗi.
