# Changelog

Theo [Keep a Changelog](https://keepachangelog.com/vi/1.1.0/) và [SemVer](https://semver.org/lang/vi/).

## [Unreleased]

### Added
- US-01: danh sách sản phẩm `GET /api/v1/products` lọc theo danh mục (gồm danh mục con), giới tính, size và màu còn hàng, khoảng giá, tên; sắp xếp, phân trang; trang `/products` với bộ lọc trên URL.
- US-02: chi tiết sản phẩm `GET /api/v1/products/{slug}` (biến thể chỉ có cờ còn hàng, sản phẩm ẩn trả `404`); trang `/products/[slug]` chọn màu và size, size hết hàng bị mờ và không chọn được, bấm "Thêm vào giỏ" khi chưa chọn size thì nhắc chọn size. Thẻ sản phẩm trong danh sách dẫn tới trang chi tiết.
- Tham số query lạ hoặc sai trả `400 invalid-input` kèm `errors` cho từng tham số.
- ID dùng UUID v7 (erd.md quyết định 1).
- Bộ tài liệu nền: PRD, ERD, kiến trúc, ADR-0001..0003, API, chiến lược test, coding conventions, glossary.
- Walking skeleton: monorepo, Docker Compose (PostgreSQL 18), backend Spring Boot 4 (modular monolith, hexagonal) với Flyway, health check, `GET /api/v1/categories`; frontend Next.js 16 hiển thị cây danh mục.
- Test kiến trúc (Spring Modulith, ArchUnit, eslint-plugin-boundaries), integration test với Testcontainers, CI GitHub Actions.

### Fixed
- Trang `/products`: giá trị bộ lọc trên URL mà backend từ chối (ví dụ `?color=Black`, `?page=99999999999`) giờ bị bỏ qua, thay vì làm trang chỉ còn thông báo lỗi.
