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
| [0001](0001-modular-monolith-hexagonal-ddd.md) | Modular monolith, hexagonal bên trong mỗi module, mô hình hóa theo DDD | Proposed | 2026-12-10 |
| [0002](0002-tech-stack.md) | Tech stack: Spring Boot, Next.js, PostgreSQL trong một monorepo | Proposed | 2026-12-10 |
| [0003](0003-token-storage.md) | Access token trong bộ nhớ, refresh token trong cookie `HttpOnly` | Proposed | 2026-12-10 |
