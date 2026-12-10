# Bản đồ kiến thức → Stridely

| | |
|---|---|
| Trạng thái | Sống: cập nhật cột "Trạng thái" khi làm xong |
| Ngày | 2026-12-10 |
| Nguồn | Bộ bài học cá nhân G0–G10 (không nằm trong repo) |

Mỗi bài học gắn với **một chỗ cụ thể** trong Stridely và **một bằng chứng** người khác kiểm tra được (file, test, số liệu). Học xong một bài mà chưa có bằng chứng thì chưa tính là đã áp dụng.

Ký hiệu bản: **0** walking skeleton · **1** cửa hàng cơ bản · **2** Limited Drop + thanh toán · **3** vận hành · **D** tùy chọn để học.
Ký hiệu trạng thái: ⚪ chưa · 🟡 đang làm · ✅ xong.

---

## G0: Nền tảng khoa học máy tính

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G0.01 Java hiện đại | DTO bằng `record`, `enum` có hành vi (`OrderStatus`), `sealed` cho cây exception, `Optional` ở repository | 0–1 | Code | ⚪ |
| G0.02 OOP | Aggregate giữ luật của chính nó (`Order.cancel()`), đóng gói bằng package-private, composition thay kế thừa | 1 | `orders/domain/model/Order.java` | ⚪ |
| G0.03 Value object, entity | `Money`, `Sku`, `OrderId`, `OrderCode`, `Quantity` là value object (`record`, tự kiểm hợp lệ); `Order`, `Product`, `Cart` là aggregate root; `OrderItem` là entity con | 1 | Test Java thuần của value object | ⚪ |
| G0.04 Big-O | Ghi độ phức tạp của gộp giỏ hàng, lọc sản phẩm; giải thích vì sao cần index | 1 | Mô tả PR | ⚪ |
| G0.05 Mảng, danh sách | Danh sách biến thể, ma trận size × màu ở trang chi tiết | 1 | `VariantPicker`, `variant-selection.ts`, `size-order.ts` + test | ✅ |
| G0.06 Stack, queue | Hàng đợi waiting room cho drop (FIFO) | 2 | Design doc drop | ⚪ |
| G0.07 Hash map, set | Gộp giỏ khách vãng lai vào giỏ tài khoản theo `variantId` trong O(n) | 1 | `Cart.merge` (`cart/domain/model`) + test | ⚪ |
| G0.08 Cây, BST | Cây danh mục (giày → chạy bộ → trail); B-tree là nền của index PostgreSQL | 1 | `categories.parent_id` | ⚪ |
| G0.09 Heap | Hiểu cách Redis xóa key hết hạn; giải phóng hàng giữ quá hạn theo thứ tự hết hạn | 2 | Design doc drop | ⚪ |
| G0.10 Trie | Gợi ý tên sản phẩm khi gõ ô tìm kiếm (autocomplete), so sánh với `LIKE 'abc%'` + index | 1–2 | `GET /products/suggestions` + benchmark | ⚪ |
| G0.11 Graph | Lấy mọi danh mục con bằng BFS hoặc `WITH RECURSIVE`; sản phẩm liên quan | 1 | Query + test | 🟡 |
| G0.12 Sắp xếp, tìm kiếm | Sắp theo giá, mới nhất; sắp xếp ổn định có cột phụ `id` | 1 | `GET /products?sort=` | ✅ |
| G0.13 Kỹ thuật giải thuật | Sliding window cho rate limit; tham lam/DP nếu làm "combo khuyến mãi tốt nhất" (tùy chọn) | 2 | Rate limiter | ⚪ |
| G0.14 Hệ điều hành | Thread pool của Tomcat, virtual thread; process và container | 2–3 | ADR nếu bật virtual thread | ⚪ |
| G0.15 Concurrency | **Race condition khi trừ tồn kho**: tái hiện bán vượt, rồi sửa | 1 | IT 50 luồng (NFR-01) | ⚪ |
| G0.16 Mạng | HTTPS, DNS, reverse proxy, "gõ URL thì chuyện gì xảy ra" với stridely | 3 | Cấu hình Nginx + TLS | ⚪ |
| G0.17 Lý thuyết CSDL | Chuẩn hóa schema (3NF), lý do **cố ý phi chuẩn hóa** ở `order_items` (chép giá) | 0–1 | [erd.md](erd.md) | 🟡 |

## G1: Công cụ và thói quen làm nghề

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G1.01 Git cơ bản | Repo, `.gitignore`, nhánh, remote GitHub | 0 | Lịch sử repo | ✅ |
| G1.02 Git nâng cao | Rebase trước PR, squash merge, giải conflict | 0+ | Lịch sử `main` thẳng | ⚪ |
| G1.03 Branching, commit | GitHub Flow, Conventional Commits, SemVer, tag `v0.1.0` | 0 | [CONTRIBUTING.md](../CONTRIBUTING.md), hook `commit-msg` | 🟡 |
| G1.04 Maven | `pom.xml`, Maven Wrapper, tách Surefire/Failsafe | 0 | `backend/pom.xml` | ✅ |
| G1.05 CI | GitHub Actions cho backend và frontend | 0 | `.github/workflows/` | ✅ |
| G1.06 Linux, CLI | Script tiện ích, thao tác trên VM khi deploy | 3 | `scripts/` | ⚪ |
| G1.07 IDE, debugger | Debug luồng đặt hàng, breakpoint có điều kiện | 1 | — | ⚪ |
| G1.08 Clean code | Tên rõ, method ngắn, không comment thừa | 0+ | Spotless, review | ⚪ |
| G1.09 Refactoring | Tách Service dài, xóa trùng lặp sau khi có test | 1–2 | PR `refactor:` | ⚪ |
| G1.10 Code review | Tự review mọi PR theo checklist | 0+ | PR template | 🟡 |
| G1.11 Đọc codebase lớn | Đọc mã nguồn Spring Boot, Spring Security để biết cấu hình nào áp vào đâu (ví dụ cookie của Spring Session chỉ nhận `server.servlet.session.cookie.*` khi chạy server nhúng) | 1 | `SessionConfig`, ghi chú trong PR | 🟡 |

## G2: Yêu cầu và quy trình

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G2.01 SDLC | Phát triển tăng dần theo bản 0 → 3 | 0 | [PRD](prd.md) mục 12 | ✅ |
| G2.02 Scrum, Kanban | GitHub Project board: Backlog → Ready → In Progress → Done | 0 | Board | ⚪ |
| G2.03 Yêu cầu | User story, acceptance criteria Given/When/Then, NFR có số | 0 | [PRD](prd.md) mục 6–7 | 🟡 |
| G2.04 PRD, SRS | PRD; ma trận truy vết US/NFR → test | 0–1 | PRD + script truy vết | 🟡 |
| G2.05 Ước lượng | Story point cho từng story, so với thời gian thật | 0+ | Issue có ước lượng | ⚪ |

## G3: Thiết kế và kiến trúc

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G3.01 SOLID, DRY, KISS, YAGNI | Module theo bounded context (cohesion cao, coupling thấp), dependency inversion qua port, YAGNI cho Redis/queue/k8s | 0+ | [evolution.md](evolution.md) mục 1 | 🟡 |
| G3.02 Dependency injection | **Dependency inversion**: port out thuộc application, adapter implement; constructor injection; inject `Clock` | 0–1 | `application/port/out/` | ⚪ |
| G3.03 Creational pattern | Builder cho dữ liệu test (`OrderTestBuilder`); factory `Order.place(...)` và `Order.restore(...)` | 1 | Code test | ⚪ |
| G3.04 Structural pattern | **Adapter**: mọi `adapter/out` (JPA, ACL tới module khác, cổng thanh toán VNPay/Stripe chung một port); Proxy hiểu qua `@Transactional` của `@UseCase` | 1–2 | `adapter/out/` | ⚪ |
| G3.05 Behavioral pattern | **State** cho `OrderStatus`; **Strategy** cho phí ship/khuyến mãi; **Observer** qua domain event `OrderPlaced` | 1–2 | Code + test | ⚪ |
| G3.06 UML, C4, ERD | C4 Context/Container, ERD, sơ đồ trạng thái đơn, sequence diagram luồng đặt hàng | 0 | [architecture.md](architecture.md), [erd.md](erd.md) | 🟡 |
| G3.07 Hexagonal, Clean | **Hexagonal trong mỗi module**: `domain` thuần, port in/out, adapter in/out; ArchUnit `onionArchitecture` | 0–1 | [ADR-0001](adr/0001-modular-monolith-hexagonal-ddd.md), [coding-conventions.md](coding-conventions.md), `HexagonalArchitectureTests` | 🟡 |
| G3.08 Monolith, microservices | **Modular monolith** với Spring Modulith: bounded context = module, `*Api` công khai, `ModularityTests`, event publication registry (outbox) ở bản 2; ADR "chưa tách service" | 0, 2, 3 | [ADR-0001](adr/0001-modular-monolith-hexagonal-ddd.md), [evolution.md](evolution.md) mục 3 | 🟡 |
| G3.09 DDD | **Đầy đủ**: glossary, bounded context + context map + ACL, aggregate nhỏ (`StockItem` tách khỏi `Product`), tham chiếu bằng ID, value object cho ID, domain event, domain service, repository cho root | 0–1 | [glossary.md](glossary.md), [architecture.md](architecture.md) mục 4.1–4.2 | 🟡 |
| G3.10 ADR, design doc | ADR cho mọi quyết định lớn; design doc Limited Drop | 0+ | [adr/](adr/README.md) | 🟡 |

## G4: Backend, API và dữ liệu

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G4.01 REST API | Quy ước URL, status code, Problem Details, phân trang, versioning | 0–1 | [api.md](api.md) | 🟡 |
| G4.02 OpenAPI | springdoc sinh spec; frontend sinh kiểu TypeScript bằng `openapi-typescript`, CI kiểm lệch hợp đồng; chỉ `features/*/api/` dùng kiểu API (ACL phía frontend) | 0–1 | `types/api.d.ts`, [architecture.md](architecture.md) mục 6.3 | ⚪ |
| G4.03 Spring Boot | Cấu hình có kiểu, profile, `@RestControllerAdvice`, test slice, Actuator | 0–1 | Code | ⚪ |
| G4.04 SQL nâng cao | Lọc sản phẩm (JOIN, `EXISTS`), báo cáo doanh thu admin (window function, CTE) | 1 | Query + test | ⚪ |
| G4.05 Index | Đọc `EXPLAIN ANALYZE` cho lọc size/giá với 10.000 sản phẩm, chọn index | 1 | Before/after trong PR (NFR-02) | ⚪ |
| G4.06 Transaction | Ranh giới transaction = một use case (`@UseCase`); ngoại lệ `PlaceOrder` sửa 3 aggregate; isolation level cho đặt hàng | 1 | ADR chống bán vượt | ⚪ |
| G4.07 Locking | **So sánh 3 cách** trừ tồn kho cho aggregate `StockItem`: optimistic `@Version`, `UPDATE` có điều kiện trong adapter, pessimistic `FOR UPDATE` | 1 | ADR + IT đo thật | ⚪ |
| G4.08 Migration | Flyway, `ddl-auto=validate`, expand–contract khi đổi cột | 0+ | `db/migration/` | ⚪ |
| G4.09 NoSQL | Lý do **không** dùng MongoDB (ghi trong ADR-0002); Redis là key-value | 0, 2 | [ADR-0002](adr/0002-tech-stack.md) | 🟡 |
| G4.10 Caching, Redis | Giữ hàng TTL, cache trang sản phẩm, invalidation khi admin sửa giá | 2 | Design doc drop | ⚪ |
| G4.11 Message queue | Email xác nhận đơn qua queue; consumer idempotent; DLQ | C | `notifications/` | ⚪ |
| G4.12 Idempotency, retry | `Idempotency-Key` cho đặt hàng; webhook thanh toán; retry có backoff | 1–2 | IT gửi trùng | ⚪ |

## G5: Kiểm thử và chất lượng

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G5.01 Unit test | JUnit + AssertJ, AAA, test tham số hóa cho bảng chuyển trạng thái đơn | 1 | `*Test.java` | ⚪ |
| G5.02 TDD | Viết test trước cho `OrderStatus`, tính phí ship | 1 | Lịch sử commit `test:` trước `feat:` | ⚪ |
| G5.03 Integration test | Testcontainers PostgreSQL, test đồng thời | 1 | `*IT.java` | ⚪ |
| G5.04 E2E, contract, load | Playwright cho hành trình mua (backend thật); contract qua kiểu sinh từ OpenAPI; MSW cho test component; k6 cho drop | 1–2 | `frontend/e2e/`, báo cáo k6 trong README | ⚪ |
| G5.05 Chất lượng code | Spotless, Checkstyle/ESLint, JaCoCo; PIT mutation testing cho `orders/domain` (tùy chọn) | 0–2 | CI | ⚪ |
| G5.06 Test plan | Test theo rủi ro, DoD kiểm chứng được, kỹ thuật biên/chuyển trạng thái/bảng quyết định | 0–1 | [test-strategy.md](test-strategy.md) | 🟡 |

## G6: DevOps và triển khai

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G6.01 Docker | `compose.yaml` cho dev; Dockerfile multi-stage cho backend và frontend | 0, 3 | `compose.yaml`, `Dockerfile` | ⚪ |
| G6.02 CI/CD | build → test → quét → image → deploy | 3 | Workflow deploy | ⚪ |
| G6.03 12-Factor | Cấu hình qua env, `.env.example`, profile, fail fast | 0 | `.env.example` | ⚪ |
| G6.04 Cloud | Chọn nơi deploy có lý do (chi phí, học được gì) | 3 | ADR nơi deploy | ⚪ |
| G6.05 Kubernetes, Terraform | Chuyển sang k8s và Terraform để học | D | `infra/` | ⚪ |
| G6.06 Chiến lược deploy | Rolling/blue-green; feature flag bật tắt Limited Drop | 2–3 | Cờ `stridely.drop.enabled` | ⚪ |

## G7: Giám sát và độ tin cậy

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G7.01 Logging | Log có cấu trúc, `requestId` trong MDC và body lỗi 500, không log dữ liệu nhạy cảm | 0–1 | `CorrelationIdFilter` + test | ⚪ |
| G7.02 Metrics, tracing | Micrometer + Prometheus; metric nghiệp vụ: số đơn, số lần hết hàng | 3 | Dashboard | ⚪ |
| G7.03 Health, alerting | Liveness/readiness, cảnh báo khi app chết hoặc lỗi 5xx tăng | 3 | Cấu hình cảnh báo | ⚪ |
| G7.04 SLO | SLO cho đặt hàng (ví dụ 99,5% thành công, p95 < 500ms) và error budget | 3 | `docs/ops/slo.md` | ⚪ |
| G7.05 Sự cố, postmortem | Runbook; tự gây sự cố (tắt DB, đầy đĩa) rồi viết postmortem | 3 | `docs/ops/` | ⚪ |

## G8: Bảo mật

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G8.01 OWASP Top 10 | Kiểm từng mục: IDOR (xem đơn người khác → 404), injection, cấu hình sai; XSS phía frontend: CSP, cấm `dangerouslySetInnerHTML` | 1 | Test phân quyền, header CSP | ⚪ |
| G8.02 Authentication | Argon2id; session phía server (Spring Session JDBC) thay vì JWT, có so sánh; cookie `HttpOnly; SameSite=Lax; Secure`; đổi session ID khi đăng nhập; CSRF token kiểu SPA; lỗi đăng nhập chung một câu, cùng thời gian; khóa theo (email, IP) | 1 | [ADR-0003](adr/0003-server-side-session.md), [ADR-0004](adr/0004-login-throttling.md), `AuthApiIT` | 🟡 |
| G8.03 Authorization | RBAC `CUSTOMER`/`ADMIN`; mặc định từ chối; kiểm quyền sở hữu tài nguyên (ABAC đơn giản) | 1 | `SecurityConfig`, `AuthorizationMatrixIT` | 🟡 |
| G8.04 Mã hóa, secret | Secret chỉ qua env; không commit `.env`; quét secret trên CI | 0 | `.gitignore`, gitleaks | ⚪ |
| G8.05 Bảo mật API, supply chain | Giới hạn body, một origin qua Nginx nên không mở CORS (ADR-0005), Dependabot, quét dependency (OWASP DC/Trivy) | 1–3 | CI | ⚪ |
| G8.06 Threat modeling | STRIDE cho luồng đăng nhập và thanh toán | 2 | `docs/security/threat-model.md` | ⚪ |

## G9: System design và khả năng mở rộng

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G9.01 Scale, LB, proxy, CDN | Nginx reverse proxy gộp một origin từ lúc dev, ghi đè `X-Forwarded-For`; backend stateless, Nginx `least_conn`, chính sách `Cache-Control` | 1–3 | [ADR-0005](adr/0005-nginx-single-origin-in-dev.md), [evolution.md](evolution.md) giai đoạn A–B | 🟡 |
| G9.02 Replication, sharding | ADR "chưa replica, chưa shard" có trigger; replica ở giai đoạn C | 2+ | ADR | ⚪ |
| G9.03 CAP, nhất quán | Ma trận nhất quán: tồn kho cần mạnh, danh sách sản phẩm chấp nhận cũ vài giây | 2 | Design doc drop | ⚪ |
| G9.04 Rate limiting, resilience | Token bucket trên Redis; timeout, retry, circuit breaker cho cổng thanh toán | 2 | Code + test | ⚪ |
| G9.05 Saga, Outbox, CQRS | Outbox cho `OrderPlaced`; saga đặt hàng → thanh toán → hủy khi thanh toán thất bại | 2, C | Design doc | ⚪ |
| G9.06 Ước lượng | Ước lượng tải đêm drop trước khi load test | 2 | Design doc mục ước lượng | ⚪ |

## G10: Kỹ năng mềm và tư duy kỹ sư

| Bài | Áp dụng ở Stridely | Bản | Bằng chứng | |
|---|---|---|---|---|
| G10.01 Viết tài liệu | README trả lời đúng câu hỏi người đọc; mô tả PR; runbook | 0+ | [README](../README.md) | 🟡 |
| G10.02 Giao tiếp, phạm vi | Mục "Ngoài phạm vi" của PRD; nói "chưa" có lý do | 0 | [PRD](prd.md) mục 3 | ✅ |
| G10.03 Trade-off, nợ kỹ thuật | Mọi ADR có mục hệ quả (−); file `docs/tech-debt.md` ghi nợ có chủ đích | 0+ | ADR | 🟡 |
| G10.04 AI coding tool | Dùng AI có kiểm soát: tự review, tự viết test, hiểu từng dòng trước khi merge | 0+ | Ghi chú trong PR | 🟡 |
| G10.05 Mentoring, open source | Viết blog/bài chia sẻ về một bài toán (ví dụ chống bán vượt); đóng góp issue cho thư viện dùng | 3 | Link bài viết | ⚪ |

---

## Thứ tự gợi ý: đọc lại bài nào trước story nào

| Story / việc | Đọc lại trước |
|---|---|
| Bản 0: walking skeleton | G1.03, G1.04, G1.05, G4.03, G4.08, G6.01, G6.03 |
| US-03 Đăng ký, đăng nhập | G8.02, G8.03, G8.04 |
| US-01, US-02 Catalog | G4.01, G4.04, G4.05, G0.11, G0.12 |
| US-04 Giỏ hàng | G0.07, G4.01 mục 4 (idempotent PUT), G0.15 mục 4 (read-modify-write: hai tab ghi đè giỏ của nhau) và mục 5 (khóa), khóa dòng `SELECT ... FOR UPDATE` |
| US-05 Đặt hàng | **G0.15, G4.06, G4.07, G4.12, G5.03** |
| US-07, US-08 Admin | G3.05 (State), G5.06 mục 7 (chuyển trạng thái), G8.03 |
| Bản 2 Limited Drop | G9.06 → G4.10 → G9.04 → G9.05 → G5.04 |
| Bản 3 Vận hành | G6.02, G6.04, G7.01–G7.05 |
