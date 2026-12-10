# Stridely

Website bán giày và đồ thể thao, xây như một sản phẩm thật: có yêu cầu, thiết kế, quyết định kiến trúc được ghi lại, test tự động và số liệu đo được.

> **Trạng thái:** đang làm **bản 1**. Bản 0 (tài liệu nền, walking skeleton, test kiến trúc, CI) đã xong. Bản 1 đã có US-01 (danh sách sản phẩm có lọc), US-02 (chi tiết sản phẩm, chọn size) US-03 (đăng ký, đăng nhập bằng session, khóa đăng nhập) và US-04 (giỏ hàng, gộp giỏ tạm khi đăng nhập). Xem [lộ trình](#lộ-trình).

<!-- Thêm ảnh chụp màn hình hoặc GIF demo khi có giao diện -->

## Điểm nhấn kỹ thuật

Bảng này sẽ được điền dần. Mỗi dòng gồm một bài toán khó, quyết định đã chọn kèm lý do, test chứng minh và số liệu đo.

| Bài toán | Quyết định | Bằng chứng | Kết quả |
|---|---|---|---|
| Không bán vượt tồn kho khi nhiều người đặt cùng lúc (NFR-01) | _ADR sẽ viết ở US-05_ | _IT đồng thời_ | _—_ |
| Bấm "Đặt hàng" hai lần không tạo hai đơn | `Idempotency-Key` ([api.md](docs/api.md#14-gửi-lại-an-toàn-idempotency)) | _IT_ | _—_ |
| Danh sách sản phẩm nhanh với 10.000 sản phẩm (NFR-02) | _Index sau khi đo_ | _k6_ | _p95 —_ |
| Limited Drop: 1.000 người tranh 100 đôi (bản 2) | _Design doc bản 2_ | _k6_ | _—_ |

## Tài liệu

| Tài liệu | Trả lời câu hỏi |
|---|---|
| [PRD](docs/prd.md) | Làm gì, cho ai, không làm gì, đo thành công thế nào |
| [Kiến trúc](docs/architecture.md) | Bounded context, aggregate, cấu trúc hexagonal của mỗi module; quy ước lỗi, transaction, cấu hình, log |
| [Coding conventions](docs/coding-conventions.md) | Mỗi loại file (aggregate, use case, adapter...) viết thế nào |
| [Glossary](docs/glossary.md) | Ngôn ngữ chung: mỗi thuật ngữ nghĩa là gì, tên gì trong code |
| [ERD](docs/erd.md) | Dữ liệu lưu thế nào và vì sao |
| [API](docs/api.md) | Hợp đồng giữa frontend và backend |
| [Chiến lược kiểm thử](docs/test-strategy.md) | Test gì, ở tầng nào, vì sao |
| [ADR](docs/adr/README.md) | Các quyết định kiến trúc, phương án đã loại và lý do |
| [Lộ trình hạ tầng và scale](docs/evolution.md) | Khi nào thêm Nginx, Redis, replica...; những gì cố ý chưa làm và vì sao |
| [Bản đồ kiến thức](docs/knowledge-map.md) | Mỗi kiến thức kỹ thuật được áp dụng ở đâu, bằng chứng là gì |
| [Quy trình](CONTRIBUTING.md) | Nhánh, commit, PR, Definition of Done |

Tài liệu được viết **đúng lúc cần**: design doc, threat model, runbook sẽ được viết khi tới tính năng hoặc giai đoạn tương ứng, không viết đoán trước.

## Tech stack

| Phần | Công nghệ |
|---|---|
| Backend | Java 25, Spring Boot 4 (Web MVC, Data JPA, Security, Validation), Spring Modulith, Flyway, springdoc-openapi |
| Kiến trúc | Modular monolith + hexagonal + DDD ([ADR-0001](docs/adr/0001-modular-monolith-hexagonal-ddd.md)) |
| Frontend | Next.js (App Router), TypeScript, Tailwind CSS, shadcn/ui, TanStack Query, React Hook Form + Zod; test: Vitest, Testing Library, MSW, Playwright |
| Database | PostgreSQL |
| Test | JUnit 5, AssertJ, Testcontainers, ArchUnit, Vitest, Playwright, k6 |
| Hạ tầng | Docker Compose, GitHub Actions |

Lý do chọn: [ADR-0002](docs/adr/0002-tech-stack.md).

## Chạy trên máy

Yêu cầu: JDK 25 trở lên, Node.js 22 trở lên, Docker.

```bash
git clone <repo-url> stridely && cd stridely
git config core.hooksPath .githooks      # bật hook kiểm commit message
cp .env.example .env                     # giá trị mẫu đủ để chạy local
docker compose up -d                     # PostgreSQL (cổng 15432) và Nginx (cổng 8000)

cd backend && ./mvnw spring-boot:run     # API: http://localhost:8080, Swagger: /swagger-ui.html
cd frontend && npm install && npm run dev   # Next.js ở cổng 3000
```

Mở web ở **http://localhost:8000**. Nginx chuyển `/api/` tới backend, còn lại tới Next.js, nên trình duyệt chỉ thấy một origin và không cần CORS ([ADR-0005](docs/adr/0005-nginx-single-origin-in-dev.md)). Mở thẳng cổng 3000 thì trang vẫn hiện nhưng đăng nhập không chạy, vì `/api/` không có ở đó.

- `spring-boot:run` tự bật profile `dev`: kết nối PostgreSQL của Docker Compose và nạp dữ liệu mẫu (`db/dev-data`).
- Cổng bị chiếm: đổi `POSTGRES_PORT` trong `.env` (và `STRIDELY_DB_URL` cho backend); backend đổi cổng bằng biến `SERVER_PORT`, khi đó đặt `BACKEND_PORT` cho Nginx và chạy frontend với `STRIDELY_API_URL=http://localhost:<cổng>`. Frontend chạy ở cổng khác 3000 thì đặt `FRONTEND_PORT`. Đổi xong chạy lại `docker compose up -d web`.
- Không muốn dùng Docker Compose: chạy `TestStridelyApplication` (thư mục `backend/src/test`) từ IDE, PostgreSQL do Testcontainers tự bật.

## Lệnh thường dùng

| Lệnh | Việc |
|---|---|
| `./mvnw test` | Unit test và test kiến trúc backend (nhanh, không cần Docker) |
| `./mvnw verify` | Toàn bộ test backend gồm integration test với Testcontainers, kiểm format |
| `./mvnw spotless:apply` | Format code Java |
| `npm run lint && npm run typecheck && npm test` | Lint (gồm luật phụ thuộc giữa feature), kiểm kiểu, test frontend |
| `npm run format` | Format code frontend |
| `npm run gen:api` | Sinh kiểu TypeScript từ OpenAPI của backend đang chạy |

## Lộ trình

| Bản | Nội dung | Trạng thái |
|---|---|---|
| 0 | Tài liệu nền; walking skeleton: repo, Docker Compose, health check, Flyway, CI | ✅ Xong |
| 1 | Cửa hàng cơ bản: xem, lọc, giỏ hàng, đặt hàng COD, quản trị | 🟡 Đang làm: US-01..US-04 xong; US-05..08 chưa |
| 2 | Limited Drop, thanh toán sandbox, Redis, load test | ⚪ |
| 3 | Vận hành: log, metric, deploy, runbook | ⚪ |

## Giấy phép và ghi chú

Project học tập và portfolio cá nhân. Tên, logo, dữ liệu sản phẩm là hư cấu; ảnh lấy từ nguồn miễn phí bản quyền.
