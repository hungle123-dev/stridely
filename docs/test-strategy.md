# Chiến lược kiểm thử: Stridely

| | |
|---|---|
| Trạng thái | Bản nháp |
| Ngày | 2026-12-10 |
| Liên quan | [PRD](prd.md) · [API](api.md) mục 3 · G5.01–G5.06 |

## 1. Mục tiêu

Mỗi yêu cầu trong PRD (US-xx, NFR-xx) có ít nhất một test chứng minh, chạy tự động trên CI. Test không nhằm đạt một con số coverage đẹp; test nhằm **bắt được lỗi trước khi người dùng thấy** và **cho phép sửa code mà không sợ**.

## 2. Test theo rủi ro (G5.06 mục 3)

Không thể test hết, nên ưu tiên theo **khả năng xảy ra × mức ảnh hưởng**:

| Rủi ro | Khả năng | Ảnh hưởng | Mức | Cách kiểm |
|---|---|---|---|---|
| Bán vượt tồn kho khi đặt đồng thời | Cao | Rất cao | 🔴 | IT đồng thời trên PostgreSQL thật, chạy lặp |
| Tạo hai đơn khi bấm hai lần | Cao | Cao | 🔴 | IT idempotency |
| Khách xem được đơn hoặc gọi được API admin của người khác | Trung bình | Rất cao | 🔴 | Test phân quyền cho mọi endpoint 👤, 🔑 |
| Đổi trạng thái đơn sai luật | Trung bình | Cao | 🟠 | Unit test bảng chuyển trạng thái đầy đủ |
| Giá trong đơn sai khi sản phẩm đổi giá | Thấp | Cao | 🟠 | IT: đặt hàng, đổi giá, đọc lại đơn |
| Lọc sản phẩm trả sai kết quả | Trung bình | Trung bình | 🟡 | `@DataJpaTest` với dữ liệu mẫu |
| Lộ hoặc giả mạo phiên đăng nhập (XSS, CSRF, session fixation) | Thấp | Rất cao | 🟠 | IT: cookie `HttpOnly; SameSite=Lax; Secure`, đổi session ID khi đăng nhập, `POST` thiếu token CSRF → `403`; kiểm header CSP ([ADR-0003](adr/0003-server-side-session.md)) |
| Dò mật khẩu, hoặc lợi dụng khóa đăng nhập để khóa người khác | Trung bình | Cao | 🟠 | Unit test ranh giới 4, 5 lần sai và hết khung; IT `429` + `Retry-After` qua HTTP; IP khác vẫn đăng nhập được ([ADR-0004](adr/0004-login-throttling.md)) |
| Frontend và backend lệch hợp đồng API | Trung bình | Cao | 🟠 | CI sinh lại `types/api.d.ts` từ OpenAPI rồi `tsc --noEmit` |
| Giao diện vỡ trên mobile | Trung bình | Trung bình | 🟡 | E2E với viewport mobile |

## 3. Các tầng test

| Tầng | Công cụ | Test gì | Chạy khi | Tỉ lệ |
|---|---|---|---|---|
| **Domain** | JUnit 5, AssertJ, **không mock** | Aggregate, value object, domain service: bất biến, bảng chuyển trạng thái, phí ship | `./mvnw test`, mỗi lần lưu | **Nhiều nhất** |
| **Application** | JUnit 5 + **fake in-memory** cho port out (`InMemoryOrderRepository`), `Clock.fixed`; không Spring | Use case điều phối đúng: gọi đúng port, idempotency, lỗi đi ra đúng loại | `./mvnw test` | Mỗi use case vài test |
| **Web slice** | `@WebMvcTest`, `@MockitoBean` | URL, status code, JSON, validation, Problem Details, phân quyền | `./mvnw test` | Vài test mỗi controller |
| **Persistence adapter** | `@DataJpaTest` + Testcontainers | Round-trip aggregate (`save` → `findById` bằng nhau), query phía đọc, ràng buộc DB (`CHECK`, `UNIQUE`) | `./mvnw verify` | Vài test mỗi adapter |
| **Integration (IT)** | `@SpringBootTest` + Testcontainers | Luồng đầu-cuối qua HTTP: đặt hàng, đồng thời, idempotency | `./mvnw verify` | Ít, chỉ luồng quan trọng |
| **Kiến trúc** | Spring Modulith (`ModularityTests`), ArchUnit `onionArchitecture` (`HexagonalArchitectureTests`) | Ranh giới module; domain thuần; hướng phụ thuộc hexagonal (ADR-0001) | `./mvnw test` | Hai file |
| **Module** | `@ApplicationModuleTest` (Spring Modulith) | Khởi động riêng một module (ví dụ chỉ `catalog`) để test nhanh hơn `@SpringBootTest` toàn app | `./mvnw verify` | Vài test mỗi module |
| **Frontend: hàm thuần** | Vitest | `variant-selection`, `product-search`, `money`, schema Zod, `guest-cart.store` | `npm test` | Nhiều |
| **Frontend: component** | Vitest + Testing Library + **MSW** (mock API ở tầng mạng) | Chọn size, thêm vào giỏ, lỗi `409`/`422` hiện đúng chỗ, `RequireAuth` chuyển hướng | `npm test` | Vừa phải |
| **Frontend: kiến trúc, hợp đồng** | `eslint-plugin-boundaries`; `gen:api` + `tsc --noEmit` | Luật phụ thuộc giữa feature; kiểu khớp OpenAPI | `npm run lint`, `npm run typecheck` | Cấu hình, không viết tay |
| **E2E** | Playwright | 3–5 hành trình chính: xem → giỏ → đặt hàng; admin đổi trạng thái | Trên CI, trước khi merge | Rất ít |
| **Tải** (bản 2) | k6 | NFR-02, Limited Drop | Thủ công, ghi kết quả vào README | — |

## 4. Quyết định

| # | Quyết định | Lý do | Đã loại |
|---|---|---|---|
| 1 | **Testcontainers, không H2** | NFR-01 dựa vào hành vi của PostgreSQL (`@Version`/optimistic locking trên `stock_items`, `UPDATE ... WHERE on_hand >= q`, `CHECK`, khóa dòng). Test trên database khác không chứng minh được (G5.03 mục 12.1, G6.03 mục 7.2) | H2: nhanh hơn nhưng khác hành vi |
| 2 | Một container PostgreSQL dùng chung cho mọi IT; mỗi test tự tạo dữ liệu riêng | Khởi động container một lần; test không phụ thuộc nhau (G5.03 mục 6) | Container mới mỗi class: chậm |
| 3 | Image PostgreSQL cùng major với môi trường thật, khai báo ở một chỗ (`PostgresIT`) | Tránh "xanh ở test, đỏ ở production" | |
| 4 | Không `@Transactional` trên test đồng thời | Transaction của test che mất hành vi thật | |
| 5 | Unit test: `*Test.java` (Surefire); IT: `*IT.java` (Failsafe) | `./mvnw test` nhanh khi code; `./mvnw verify` đầy đủ trên CI (G5.03 mục 5.4) | |
| 6 | Thời gian qua `Clock` inject, test dùng `Clock.fixed` | Không `Thread.sleep`, không test chập chờn (G5.01 mục 11) | |
| 7 | Không dùng `@SpringBootTest` cho mọi thứ | Chậm, lỗi khó khoanh vùng (G4.03 mục 10) | |
| 8 | Coverage: báo cáo JaCoCo, chưa đặt ngưỡng cứng ở bản 1 | Đặt ngưỡng sớm dễ dẫn tới test vô dụng để đủ số. Bản 2 thêm `jacoco:check` chống tụt coverage | Ngưỡng 80% ngay |
| 9 | Frontend mock API bằng **MSW**, không mock client API hay hook | Test đi qua đúng code thật gồm cả parse Problem Details; đổi thư viện fetch không phải sửa test | |
| 10 | E2E chạy với backend thật (Docker Compose), không mock | E2E là chỗ duy nhất kiểm cả hai phía cùng nhau (G5.04) | |

## 5. Mỗi story cần test gì (G5.01 mục 13.4)

| Nhóm | Câu hỏi | Ví dụ US-05 |
|---|---|---|
| Đường chính | Trường hợp bình thường chạy đúng? | Giỏ 2 sản phẩm → đơn `PENDING`, tồn kho giảm, giỏ trống |
| Biên | Ngay trong và ngay ngoài giới hạn? | Đặt đúng số tồn kho còn lại; đặt hơn 1 |
| Lỗi | Đúng loại lỗi **và** trạng thái không đổi? | Một biến thể hết hàng → `409`, không tạo đơn, tồn kho các biến thể khác **không** bị trừ |
| Bất biến | Điều gì không bao giờ được xảy ra? | Tồn kho không bao giờ âm; số đơn thành công ≤ tồn kho ban đầu |

Kỹ thuật thiết kế test case (G5.06):
- **Chuyển trạng thái** cho `OrderStatus`: test mọi cặp (trạng thái × hành động), không chỉ đường hợp lệ.
- **Giá trị biên** cho số lượng, độ dài mật khẩu, `limit`.
- **Bảng quyết định** cho phí ship (đơn ≥ 1.000.000đ thì miễn phí).

## 6. Test đồng thời cho NFR-01 (mẫu)

```java
@RepeatedTest(5)  // chạy lặp: test đồng thời không chứng minh được "không bao giờ", chỉ tăng độ tin cậy
void fifty_customers_ordering_last_ten_pairs_never_oversell() throws Exception {
  var variant = givenVariantWithStock(10);
  var customers = givenCustomersWithItemInCart(50, variant);
  var start = new CountDownLatch(1);

  try (var pool = Executors.newFixedThreadPool(50)) {
    var results = customers.stream()
        .map(c -> pool.submit(() -> { start.await(); return placeOrder(c); }))
        .toList();
    start.countDown();  // cho 50 luồng xuất phát cùng lúc

    var statuses = results.stream().map(this::getStatus).toList();
    assertThat(statuses).filteredOn(s -> s == 201).hasSize(10);
    assertThat(statuses).filteredOn(s -> s == 409).hasSize(40);
  }
  assertThat(stockOf(variant)).isZero();
}
```

## 7. Definition of Done về test

Xem [CONTRIBUTING.md](../CONTRIBUTING.md) mục Definition of Done. Tóm tắt phần liên quan:
- Có test cho đủ 4 nhóm ở mục 5 với hành vi mới.
- Chạm database → có `@DataJpaTest` hoặc IT.
- Đổi API → cập nhật test ở [api.md](api.md) mục 3.
- Đã thử làm hỏng code một chỗ và thấy test mới viết chuyển đỏ.

## 8. Truy vết yêu cầu → test (G2.04 mục 6)

Tên test hoặc `@DisplayName` ghi ID yêu cầu, ví dụ `@DisplayName("US-05: hết hàng thì không tạo đơn")`. Bản 1 kết thúc khi một script liệt kê mọi ID trong PRD và báo những ID chưa xuất hiện trong thư mục test trả về danh sách rỗng.
