# Architecture Decision Records

Mỗi ADR ghi lại **một** quyết định kiến trúc: bối cảnh, các lựa chọn đã cân nhắc, lựa chọn cuối cùng, hệ quả và khi nào cần xem lại. Kiến thức nền: G3.10.

## Khi nào viết ADR

Viết khi quyết định có ít nhất một đặc điểm sau:
- Khó đảo ngược (cửa một chiều)
- Ảnh hưởng nhiều phần của hệ thống
- Có lựa chọn khác hợp lý mà người đọc sau sẽ hỏi "sao không làm thế kia?"

Không viết ADR cho quyết định nhỏ, dễ đổi: ghi trong mô tả PR là đủ.

## Quy tắc

- Đánh số tăng dần, không dùng lại số.
- ADR đã **Accepted** thì không sửa nội dung; muốn đổi thì viết ADR mới và đánh dấu ADR cũ là **Superseded by ADR-xxxx**.
- Dùng [template.md](template.md).

## Danh sách

| # | Tiêu đề | Trạng thái | Ngày |
|---|---|---|---|
| [0001](0001-modular-monolith-hexagonal-ddd.md) | Modular monolith, hexagonal bên trong mỗi module, mô hình hóa theo DDD | Accepted | 2026-12-10 |
| [0002](0002-tech-stack.md) | Tech stack: Spring Boot, Next.js, PostgreSQL trong một monorepo | Accepted | 2026-12-10 |
| [0003](0003-server-side-session.md) | Đăng nhập bằng session phía server, không dùng JWT | Accepted | 2026-12-10 |
| [0004](0004-login-throttling.md) | Khóa đăng nhập theo cặp (email, IP), lưu trong PostgreSQL | Accepted | 2026-12-10 |
| [0005](0005-nginx-single-origin-in-dev.md) | Dùng Nginx ngay từ lúc dev để web và API chung một origin | Accepted | 2026-12-10 |
