# ADR-0001: Modular monolith, hexagonal bên trong mỗi module, mô hình hóa theo DDD

| | |
|---|---|
| Trạng thái | Accepted |
| Ngày | 2026-12-10 |
| Liên quan | [architecture.md](../architecture.md) mục 4 · [coding-conventions.md](../coding-conventions.md) · G3.07, G3.08, G3.09 |

## Bối cảnh

- Project portfolio cho vị trí Software Engineer backend Java; một người làm, 10–15 giờ mỗi tuần ([PRD](../prd.md) mục 8).
- Bản 1 có 4 nhóm nghiệp vụ (`users`, `catalog`, `cart`, `orders`); bản 2 thêm `drops`, `payments`, `notifications`. `orders` cần dữ liệu của 3 nhóm còn lại.
- Có luật nghiệp vụ đáng bảo vệ: chuyển trạng thái đơn, không bán vượt tồn kho (NFR-01), giá chốt lúc đặt, idempotency; bản 2 có giữ hàng có hạn và mỗi người một đôi.
- Người viết đã học hexagonal và DDD (G3.07, G3.09) và muốn áp dụng trọn vẹn vào project để luyện và để thể hiện.
- Đã khảo sát cấu trúc 4 repo Spring Boot tiêu biểu (2026-12-10):

| Repo | Cách tổ chức |
|---|---|
| [jhipster/jhipster-sample-app](https://github.com/jhipster/jhipster-sample-app) | Theo tầng |
| [spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic) | Theo tính năng, phẳng |
| [sivaprasadreddy/spring-modular-monolith](https://github.com/sivaprasadreddy/spring-modular-monolith) | Modular monolith, phân tầng trong module |
| [gothinkster/spring-boot-realworld-example-app](https://github.com/gothinkster/spring-boot-realworld-example-app) | DDD + tách `core`/`application`/`infrastructure` |

## Tiêu chí

| Tiêu chí | Trọng số |
|---|---|
| Luật nghiệp vụ được bảo vệ, không đi vòng được, test nhanh | 3 |
| Ranh giới giữa các module được giữ khi project lớn dần | 3 |
| Luyện và thể hiện được kiến thức G3.07, G3.09 | 2 |
| Ít file, dễ hiểu với người mới | 2 |

So với lần cân nhắc trước, trọng số đã đổi: "luyện và thể hiện kiến thức" là mục tiêu người viết chủ động đặt ra, và "ít file" hạ từ 3 xuống 2.

## Các lựa chọn đã cân nhắc

### 1. Modular monolith, phân tầng bên trong module (kiểu sivalabs)
- Ưu: ít file (~12 cho `orders`); dễ hiểu; Spring Modulith giữ ranh giới.
- Nhược: luật rải giữa service và entity JPA; test luật cần mock repository hoặc database; entity JPA kiêm luôn mô hình nghiệp vụ.

### 2. Modular monolith + hexagonal + DDD đầy đủ cho mọi module
- Ưu:
  - Luật gom trong aggregate, test bằng Java thuần trong vài mili giây.
  - Domain độc lập framework.
  - Ranh giới giữa module có cả Spring Modulith lẫn anti-corruption layer.
  - Áp dụng trọn G3.07, G3.09; một khuôn cho mọi module.
- Nhược:
  - Nhiều file (~35 cho `orders`).
  - Thêm một trường phải sửa domain, JPA entity, mapper, view, response.
  - Module gần như CRUD (`users`, `cart`) có tỉ lệ code chuyển dữ liệu cao.

### 3. Kết hợp: hexagonal + DDD cho `orders`, `drops`; phân tầng cho module còn lại
- Ưu: đặt độ phức tạp đúng chỗ có luật.
- Nhược: hai khuôn trong một repo; người đọc phải biết module nào theo khuôn nào; khó thống nhất convention.

### 4. Hexagonal không chia module (theo tầng toàn app: `domain/`, `application/`, `adapter/`)
- Ưu: đúng sách hexagonal.
- Nhược: không có ranh giới nghiệp vụ; `domain/` của cả app thành một đống khi có 7 context.

### Chấm điểm (1–5)

| Tiêu chí (trọng số) | 1. Modular + tầng | 2. Modular + hexagonal + DDD | 3. Kết hợp | 4. Hexagonal không module |
|---|---|---|---|---|
| Bảo vệ luật, test nhanh (3) | 3 | 5 | 4 | 5 |
| Ranh giới module (3) | 5 | 5 | 4 | 2 |
| Luyện, thể hiện kiến thức (2) | 2 | 5 | 4 | 4 |
| Ít file, dễ hiểu (2) | 5 | 2 | 3 | 3 |
| **Tổng** | **38** | **44** | **38** | **35** |

Kiểm tra độ nhạy: nếu "luyện, thể hiện kiến thức" về 0 (chỉ xét kỹ thuật), lựa chọn 1 và 2 hòa nhau (34 – 34); nếu đồng thời nâng "ít file" lên 3, lựa chọn 1 thắng (39 so với 36). Nghĩa là: **quyết định này dựa một phần vào mục tiêu học và thể hiện**, không chỉ vào nhu cầu kỹ thuật của Stridely. Ghi rõ điều đó ở đây để người đọc (và chính người viết sau này) hiểu đúng lý do.

## Quyết định

Dùng **lựa chọn 2** cho **mọi module**, chi tiết trong [architecture.md](../architecture.md) mục 4 và [coding-conventions.md](../coding-conventions.md):

1. **Bounded context = module**: `users`, `catalog`, `cart`, `orders` (bản 2: `drops`, `payments`, `notifications`). Shared kernel `shared` chỉ chứa `Money`, `AggregateRoot`, `DomainEvent`, `DomainException`, `@UseCase`, `@ReadOnlyUseCase`.
2. **Mỗi module**: `domain/` (model, event, exception, service) → `application/` (port/in, port/out, command, view, service) → `adapter/in` (web, event), `adapter/out` (persistence, ACL tới module khác).
3. **Domain thuần Java**: không Spring, Jakarta, Jackson, Lombok.
4. **Repository là port out ở `application/port/out`** (G3.07 mục 3.4: interface thuộc về bên dùng nó); một repository cho mỗi aggregate root.
5. **Driving port là interface** (`*UseCase`, `*Query`); service cài đặt là package-private.
6. **Application chỉ chạm Spring qua `@UseCase`/`@ReadOnlyUseCase`** (annotation riêng gắn `@Component` + `@Transactional`).
7. **Phía đọc tách khỏi phía ghi** (CQRS mức nhẹ): query trả thẳng view, không dựng aggregate.
8. **Giao tiếp giữa module**: port của module gọi → adapter ACL → `*Api` công khai của module được gọi. Bản 2 thêm integration event qua Spring Modulith.
9. **Aggregate nhỏ**: `User`, `Category`, `Product`, `StockItem` (tách khỏi `Product`), `Cart`, `Order`; tham chiếu nhau bằng ID.
10. **Lỗi**: cây `sealed` cho mỗi module, gốc `DomainException`; mỗi module tự ánh xạ sang Problem Details trong `adapter/in/web`.
11. **Ngoại lệ có chủ đích**: `PlaceOrder` sửa `Order`, `StockItem`, `Cart` trong **một** transaction database (G3.09 mục 7.3, mốc "một PostgreSQL").

## Hệ quả

- (+) Toàn bộ luật nghiệp vụ test bằng Java thuần, không Spring, không database.
- (+) Domain không phụ thuộc framework: nâng cấp Spring, đổi JPA sang JDBC không chạm vào luật.
- (+) Tách một module thành service riêng chỉ cần thay adapter ACL bằng HTTP client.
- (+) Kiến trúc được kiểm bằng máy: `HexagonalArchitectureTests` (ArchUnit `onionArchitecture`) và `ModularityTests` (Spring Modulith).
- (−) Nhiều file: ước tính ~35 cho `orders`, ~20 cho `users` và `cart`. Bản 1 sẽ chậm hơn lựa chọn 1 khoảng 30–40% thời gian code.
- (−) Thêm một trường phải sửa nhiều chỗ (domain, JPA entity, mapper, view, response). Giảm bằng checklist trong coding-conventions mục 8.
- (−) `users` và `cart` gần như CRUD nên lợi ích thấp so với chi phí. Chấp nhận để có một khuôn thống nhất.
- (−) Aggregate tách khỏi JPA entity: phải viết mapper và factory `restore(...)`; dễ sai khi quên map một field. Giảm bằng test round-trip cho mỗi persistence adapter.
- (−) Chống bán vượt tồn kho qua aggregate `StockItem` (đọc → `reserve` → lưu với `@Version`) sẽ có xung đột optimistic khi nhiều người tranh cùng biến thể. Cách xử lý (retry, hay `UPDATE` có điều kiện trong adapter) sẽ quyết trong ADR riêng ở US-05, có đo đạc.
- Kiểm chứng: hai test kiến trúc chạy trong `./mvnw verify` trên CI; mỗi aggregate có test Java thuần; mỗi persistence adapter có test round-trip.

## Khi nào xem lại

- Sau bản 1, đo thời gian thực tế: nếu chi phí kiến trúc chiếm > 50% thời gian của một story CRUD, cân nhắc chuyển `users`, `cart` sang lựa chọn 3 (phân tầng).
- Bản 2: nếu tranh chấp trên `StockItem` lúc Limited Drop vượt mức chấp nhận, xem lại ngoại lệ ở quyết định 11 (chuyển sang giữ hàng bằng Redis + nhất quán sau qua Saga, G9.05).
- Một module cần scale hoặc deploy độc lập thật sự: tách thành service theo [evolution.md](../evolution.md) mục 3.
