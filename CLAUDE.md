# CLAUDE.md

Hướng dẫn cho Claude Code khi làm việc trong repo này. Đọc hết trước khi sửa bất cứ thứ gì.

## Dự án

**Stridely**: cửa hàng giày và đồ thể thao, project portfolio để thể hiện năng lực **kỹ sư phần mềm**, không chỉ "code chạy được". Mỗi thay đổi phải truy được về yêu cầu (PRD), có lý do (ADR khi có đánh đổi) và có bằng chứng (test, số đo).

- Monorepo: `backend/` (Java 25, Spring Boot 4, Spring Modulith, JPA + JdbcClient, Flyway), `frontend/` (Next.js 16, TypeScript, TanStack Query, Tailwind), `docs/`.
- Kiến trúc: modular monolith; trong mỗi module là hexagonal + DDD ([ADR-0001](docs/adr/0001-modular-monolith-hexagonal-ddd.md)).
- Phạm vi hiện tại: **MVP = bản 1 (US-01..US-08)**. Kỹ thuật "thêm cho đủ kiến thức" không chen vào story MVP; ghi vào mục "Backlog sau MVP" của [docs/prd.md](docs/prd.md).

## Nguồn sự thật

Code phải khớp tài liệu. Khi hai bên lệch nhau, sửa cho khớp trong **cùng PR**, không để lại.

| Câu hỏi | Xem |
|---|---|
| Làm gì, tiêu chí chấp nhận | [docs/prd.md](docs/prd.md) |
| Viết code thế nào (tên, tầng, test) | [docs/coding-conventions.md](docs/coding-conventions.md) |
| Cấu trúc, luồng request, lỗi, log | [docs/architecture.md](docs/architecture.md) |
| Hợp đồng API, mã lỗi | [docs/api.md](docs/api.md) |
| Bảng, ràng buộc, index | [docs/erd.md](docs/erd.md) |
| Tên thuật ngữ trong code | [docs/glossary.md](docs/glossary.md) |
| Quyết định đã chốt | [docs/adr/](docs/adr/) |
| Nhánh, commit, PR, Definition of Done | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Chiến lược test | [docs/test-strategy.md](docs/test-strategy.md) |

Kiến thức nền lấy từ bộ bài học `D:\LearningSE\Lessons`; trích dẫn theo mã bài và mục (ví dụ "G8.02 mục 3.4"), kết hợp cách các dự án thực tế làm.

## Chuẩn code: bắt buộc mỗi lần

1. **Làm giống code đã có trước khi sáng tạo.** Trước khi viết file mới, mở file cùng loại ở module đã xong (`catalog`, `users`) và theo đúng khuôn đó: tên, vị trí, cách viết constructor, Javadoc, test. Muốn làm khác thì sửa `coding-conventions.md` kèm lý do trong cùng PR, rồi sửa luôn code cũ cho đồng bộ.
2. **Tên theo bảng hậu tố** (coding-conventions mục 1): `*UseCase` (ghi), `Find<Số nhiều>Query` (đọc), `*Repository` (một cho mỗi aggregate), `*Port` (port out khác), `*Adapter` (cài đặt port out), `*PersistenceAdapter`, `*PersistenceMapper`, `*ViewAdapter`, `*Controller`, `*Request`, `*Response`, `*View`, `*Command`, `<Module>Exception` ↔ `<Module>ExceptionHandler`. Thuật ngữ mới vào glossary trước.
3. **Tầng và phụ thuộc:**
   - `domain`: Java thuần, không Spring, Jakarta, Jackson; aggregate `public final`, constructor `private`, factory tạo mới theo nghiệp vụ + `restore`, `equals`/`hashCode` theo định danh, `Long version`.
   - `application`: service package-private, `@UseCase`/`@ReadOnlyUseCase`, chỉ phụ thuộc port out và `Clock`; khuôn tải → gọi domain → lưu.
   - Ghi trả ID; đọc trả view; không thấy thì ném `*NotFoundException`. Phía đọc đi `*ViewPort` → `*ViewAdapter` (JdbcClient), không dựng aggregate.
   - `adapter`: package-private; controller chỉ inject port in, mỏng, không `try/catch`.
4. **Không Lombok.** Constructor viết tay, field `final`, mặc định package-private.
5. **Lỗi:** cây `sealed` mỗi module, ánh xạ bằng `switch` (dùng `_` cho biến không dùng) qua `Problems.of(...)` → Problem Details. Không nuốt exception.
6. **Validation 3 lớp:** Request (Bean Validation) → Command (tự kiểm) → Domain (luật nghiệp vụ). Giới hạn dùng chung một hằng, không lặp số.
7. **Bảo mật:** mặc định từ chối trong `SecurityConfig`; endpoint mới phải có dòng trong `AuthorizationMatrixIT`. Không log mật khẩu, hash, cookie, token; request/command có mật khẩu ghi đè `toString()`.
8. **Thời gian:** inject `Clock`; domain nhận `Instant now`, không gọi `Instant.now()`.
9. **Database:** chỉ đổi schema bằng migration Flyway mới; không sửa migration đã có trên `main`; đủ ràng buộc (`NOT NULL`, `CHECK`, `UNIQUE`, khóa ngoại) và index (checklist migration trong CONTRIBUTING).
10. **Frontend:** theo phần B của coding-conventions: feature folder, `kebab-case`, named export, Server Component mặc định, dữ liệu server chỉ trong TanStack Query, mọi request qua `lib/server-api-client.ts` hoặc `lib/browser-api-client.ts`, giao diện dùng `components/ui` và `components/layout` (`Button`, `TextField`, `Page`...) thay vì tự viết class, kiểu API sinh bằng `npm run gen:api` (không sửa tay `types/api.d.ts`).
11. **Gọn:** không code chết, không comment thừa kể lại code; comment chỉ giải thích **vì sao**, kèm mã bài học hoặc ADR khi có. Không làm trước cho tương lai (YAGNI).

## Test

Theo coding-conventions mục 7:
- domain: JUnit thuần;
- application: fake in-memory + `Clock.fixed` (fake dùng chung ở `<module>/application/`, fake một test dùng thì lồng trong test);
- web: `@WebMvcTest`;
- bảo mật: `@SpringBootTest` + MockMvc;
- persistence: `@DataJpaTest` + Testcontainers, mỗi adapter một IT.

Test gắn với tiêu chí chấp nhận có `@DisplayName("US-xx: ...")`. Test đặt tên là câu mô tả hành vi.

## Lệnh

```bash
docker compose up -d                       # PostgreSQL dev (cổng 15432) + Nginx: mở web ở http://localhost:8000 (ADR-0005)

cd backend
./mvnw spotless:apply                      # format, chạy trước mỗi commit
./mvnw verify                              # unit + IT + test kiến trúc (cần Docker)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # cổng 8080 bận thì đặt SERVER_PORT=8081

cd frontend
npm run lint && npm run typecheck && npm test && npm run build
npm run gen:api                            # sinh kiểu từ OpenAPI khi API đổi (backend phải đang chạy)
```

## Quy trình

- GitHub Flow theo [CONTRIBUTING.md](CONTRIBUTING.md): nhánh `<type>/<ID>-<mô-tả>` từ `main` mới nhất, commit nhỏ theo Conventional Commits, rebase lên `main`, PR theo mẫu, squash merge.
- **Không** thêm dòng ghi công Claude vào commit hay PR (`Co-Authored-By`, "Generated with Claude Code").
- Không commit `.env` hay secret. Không push thẳng `main`. Không tự merge PR: để người dùng merge.
- Thay đổi hành vi hoặc API thì cập nhật trong cùng PR: api.md, architecture.md, erd.md, glossary, CHANGELOG, knowledge-map, README (trạng thái), ADR nếu có đánh đổi.

## Trước khi báo "xong"

1. `./mvnw spotless:apply` và `./mvnw verify` xanh; frontend lint, typecheck, test, build xanh nếu có chạm.
2. Tự review diff theo mục "Chuẩn code" ở trên: tên, vị trí, khuôn có khớp file cùng loại không; có tên cũ hay tài liệu nào còn nói khác không (`grep`).
3. Báo đúng sự thật: test nào chạy, số lượng, cái gì **chưa** kiểm (ví dụ chưa xem bằng trình duyệt).

## Giao tiếp

Trả lời người dùng bằng tiếng Việt, câu ngắn, giải thích đơn giản và nêu **vì sao**, kèm đánh đổi. Tài liệu trong `docs/` viết bằng tiếng Việt; tên trong code bằng tiếng Anh theo glossary.
