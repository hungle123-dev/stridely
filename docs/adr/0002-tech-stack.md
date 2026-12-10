# ADR-0002: Tech stack: Spring Boot, Next.js, PostgreSQL trong một monorepo

| | |
|---|---|
| Trạng thái | Accepted |
| Ngày | 2026-12-10 |
| Liên quan | [PRD](../prd.md) mục 8, [architecture.md](../architecture.md) mục 2–3 |

## Bối cảnh

- Mục tiêu project: portfolio xin việc vị trí Software Engineer, ưu tiên backend Java.
- Người viết đã học Java, Spring, SQL, React (bộ bài G0–G10 dùng Java 25, Maven, Spring Boot, PostgreSQL, Testcontainers).
- NFR-01 (không bán vượt tồn kho) cần database có transaction và khóa dòng tin cậy.
- Trang sản phẩm cần tải nhanh và thân thiện SEO.
- Một người làm: càng ít công cụ phải học thêm càng tốt.

## Các lựa chọn đã cân nhắc

### Backend
| Lựa chọn | Đánh giá |
|---|---|
| **Spring Boot (Java)** | Phổ biến nhất trong tuyển dụng backend Java ở Việt Nam; đã học; hệ sinh thái đầy đủ (Security, Data JPA, Actuator, Testcontainers) |
| NestJS / Express | Một ngôn ngữ cho cả hai phía, nhưng lệch với mục tiêu backend Java và bộ kiến thức đã học |
| ASP.NET Core | Tốt, nhưng chưa học |

### Frontend
| Lựa chọn | Đánh giá |
|---|---|
| **Next.js (App Router)** | Render phía server cho trang sản phẩm (tốc độ, SEO); React là kỹ năng phổ biến |
| React + Vite (SPA) | Đơn giản hơn, nhưng trang sản phẩm render phía client, SEO kém |
| Thymeleaf trong Spring | Một ứng dụng duy nhất, nhưng không thể hiện kỹ năng frontend hiện đại và không tách được API |

### Database
| Lựa chọn | Đánh giá |
|---|---|
| **PostgreSQL** | Transaction và khóa dòng mạnh, `CHECK`, partial index; đã học (G4.04–G4.08) |
| MySQL | Cũng được, nhưng bài học dùng PostgreSQL; partial index và một số ràng buộc kém hơn |
| MongoDB | Mô hình đơn hàng, tồn kho cần quan hệ và transaction nhiều bảng; không hợp |

### Tổ chức repo
| Lựa chọn | Đánh giá |
|---|---|
| **Monorepo** (`backend/`, `frontend/`, `docs/`) | Một PR đổi API được cả hai phía; một chỗ cho docs và issue; người xem portfolio chỉ mở một link |
| Hai repo riêng | Tách quyền và CI rõ hơn; với một người thì chỉ thêm việc đồng bộ |

## Quyết định

| Phần | Chọn |
|---|---|
| Ngôn ngữ backend | Java 25 (LTS) |
| Framework backend | Spring Boot 4.x (bản mới nhất lúc tạo project): Web MVC, Data JPA, Security, Validation, Actuator |
| Truy cập dữ liệu | Spring Data JPA cho **phía ghi** (aggregate, `@Version`, khóa); `JdbcClient` với SQL viết tay cho **phía đọc** (danh sách, chi tiết), trả thẳng view ([coding-conventions.md](../coding-conventions.md), adapter persistence) |
| Build | Maven (dùng Maven Wrapper `./mvnw`) |
| Migration | Flyway |
| API docs | springdoc-openapi (Swagger UI) |
| Kiến trúc module | Spring Modulith (bản tương thích Spring Boot 4), xem ADR-0001 |
| Test backend | JUnit 5, AssertJ, Mockito (chỉ ở web slice), Testcontainers, ArchUnit, Spring Modulith Test |
| Test frontend | Vitest, Testing Library, MSW, Playwright; `eslint-plugin-boundaries` cho luật phụ thuộc |
| Frontend | Next.js (App Router), TypeScript, Tailwind CSS, shadcn/ui, TanStack Query, ~~Zustand~~, React Hook Form + Zod |
| Kiểu dữ liệu API ở frontend | Sinh từ OpenAPI bằng `openapi-typescript` |
| Database | PostgreSQL 18 (bản major mới nhất; Testcontainers dùng cùng major) |
| Chạy local | Docker Compose (`compose.yaml`) cho PostgreSQL; backend và frontend chạy trực tiếp để hot reload |
| CI | GitHub Actions |
| Repo | Monorepo |

*(US-04: bỏ Zustand. Store duy nhất là giỏ tạm của khách; `localStorage` + `useSyncExternalStore` của React đủ dùng, React lo luôn việc server render ra giỏ rỗng rồi trình duyệt mới đọc `localStorage`. Thêm thư viện khi có store thứ hai cần đến nó.)*

Các lựa chọn để sau (sẽ có ADR riêng khi tới lúc): Redis (bản 2), nơi lưu ảnh (US-07), nơi deploy (bản 3), cách lưu token ([ADR-0003](0003-server-side-session.md)).

## Hệ quả

- (+) Khớp với bộ kiến thức đã học, không phải học thêm công nghệ lớn nào cho bản 1.
- (+) Đúng với stack nhiều công ty đang tuyển.
- (−) Hai ngôn ngữ (Java, TypeScript), hai bộ công cụ build và test.
- (−) Next.js có cơ chế render phức tạp (server component, client component, cache). Giảm rủi ro: chỉ trang sản phẩm dùng render phía server, phần còn lại là client component bình thường.
- (−) Spring Boot 4 mới, một số hướng dẫn trên mạng còn viết cho 3.x. Khi gặp khác biệt, ưu tiên tài liệu chính thức.
- Kiểm chứng: clone sạch, `docker compose up -d`, `./mvnw spring-boot:run`, `npm run dev` chạy được trong 10 phút (G-04 trong PRD).

## Khi nào xem lại

- Nếu Next.js làm chậm tiến độ đáng kể (ví dụ hơn 30% thời gian chỉ để xử lý cơ chế render), chuyển sang React + Vite.
- Nếu bản 2 cần xử lý bất đồng bộ nhiều, cân nhắc thêm message queue (ADR riêng).
