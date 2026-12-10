# Kiến trúc: Stridely

| | |
|---|---|
| Trạng thái | Bản nháp |
| Ngày | 2026-12-10 |
| Liên quan | [PRD](prd.md) · [ERD](erd.md) · [API](api.md) · [ADR](adr/README.md) · [Lộ trình hạ tầng](evolution.md) |

Tài liệu này trả lời ba câu hỏi: hệ thống gồm những phần nào, source code được tổ chức ra sao, và các quy ước xuyên suốt (lỗi, cấu hình, transaction, log) được implement thế nào. Lý do của từng lựa chọn lớn nằm trong [ADR](adr/README.md).

---

## 1. C4 mức 1: Context

```mermaid
flowchart LR
    customer["Khách hàng<br/>(trình duyệt, mobile web)"]
    admin["Admin<br/>(người vận hành shop)"]
    stridely["Stridely<br/>Website bán giày"]
    images["Dịch vụ lưu ảnh<br/>(Cloudinary, bản 1)"]
    payment["Cổng thanh toán sandbox<br/>(bản 2)"]

    customer -- "xem, mua hàng" --> stridely
    admin -- "quản lý sản phẩm, đơn" --> stridely
    stridely -- "tải ảnh lên, lấy URL" --> images
    stridely -. "tạo giao dịch, nhận webhook" .-> payment
```

## 2. C4 mức 2: Container

```mermaid
flowchart LR
    browser["Trình duyệt"]
    subgraph stridely["Stridely"]
        web["Frontend<br/>Next.js, TypeScript<br/>SSR trang sản phẩm"]
        api["Backend API<br/>Spring Boot, Java 25<br/>REST /api/v1"]
        db[("PostgreSQL<br/>dữ liệu chính")]
        redis[("Redis<br/>bản 2: giữ hàng, rate limit")]
    end
    browser -- "① tải trang (HTML)" --> web
    web -- "① dữ liệu công khai: sản phẩm, danh mục<br/>fetch phía server, không token" --> api
    browser -- "② dữ liệu riêng: giỏ, đơn, địa chỉ, admin, đăng nhập<br/>JSON, cookie session + header X-XSRF-TOKEN" --> api
    api -- "JDBC: JPA (ghi), JdbcClient (đọc)" --> db
    api -. "bản 2" .-> redis
```

**Vì sao có hai đường tới backend?**

| Đường | Ai gọi API | Chở gì | Xác thực | Vì sao |
|---|---|---|---|---|
| ① Trình duyệt → Next.js → API | Server Next.js, lúc render | Dữ liệu **công khai**: sản phẩm, danh mục | Không | Trang có sẵn HTML: tải nhanh, tốt cho SEO |
| ② Trình duyệt → API | Code React trong trình duyệt (TanStack Query) | Dữ liệu **riêng của người dùng** | Cookie session `HttpOnly` + header `X-XSRF-TOKEN` khi ghi | Không cần SEO; trình duyệt tự gửi cookie, backend kiểm quyền cho từng request ([ADR-0003](adr/0003-server-side-session.md)) |

- Một loại dữ liệu chỉ đi **một** đường (mục 6.4).
- Với backend, cả hai chỉ là HTTP client gọi cùng một REST API.
- Cả lúc dev lẫn khi deploy, trình duyệt chỉ thấy **một origin**: Nginx chuyển `/api/` tới Spring Boot, còn lại tới Next.js. Vì vậy không có CORS, và cookie, CSRF, CSP đều tính trên cùng origin ([ADR-0005](adr/0005-nginx-single-origin-in-dev.md)). Đường ① là server Next.js gọi thẳng backend, không qua Nginx.
- Nếu chuyển sang BFF (điều kiện ở ADR-0003), đường ② biến mất: mọi request đi qua Next.js.

| Container | Trách nhiệm | Không làm |
|---|---|---|
| Frontend | Hiển thị, điều hướng, giữ giỏ hàng tạm khi chưa đăng nhập, gọi API | Không chứa luật nghiệp vụ (giá, tồn kho, trạng thái đơn) |
| Backend API | **Nguồn sự thật duy nhất** cho mọi luật nghiệp vụ, xác thực, phân quyền | Không render HTML |
| PostgreSQL | Lưu dữ liệu; ràng buộc cuối cùng (`CHECK on_hand >= 0`, `UNIQUE sku`) | — |

Quy tắc quan trọng: **frontend có thể kiểm tra để báo lỗi sớm, nhưng backend luôn kiểm tra lại.** Ai cũng gọi được API bằng curl, bỏ qua giao diện.

---

## 3. Cấu trúc repo (monorepo)

Một repo chứa cả frontend, backend và tài liệu. Với một người làm, cách này giúp một PR đổi API được cả hai phía cùng lúc, và CI chạy cả hai.

```
stridely/
├── backend/                     Spring Boot (Maven)
├── frontend/                    Next.js
├── docs/
│   ├── prd.md, erd.md, architecture.md, api.md, test-strategy.md
│   ├── coding-conventions.md, glossary.md, evolution.md, knowledge-map.md
│   ├── adr/                     0001-..., 0002-..., 0003-..., template.md
│   └── design/                  design doc cho tính năng lớn (bản 2)
├── .github/
│   ├── workflows/               backend-ci.yml, frontend-ci.yml
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── ISSUE_TEMPLATE/story.yml
├── .githooks/                   commit-msg, pre-push
├── compose.yaml                 PostgreSQL (+ Redis ở bản 2) cho dev
├── .env.example                 mọi biến môi trường, giá trị giả
├── README.md, CONTRIBUTING.md, CHANGELOG.md
```

---

## 4. Backend: kiến trúc và cấu trúc source code

Ba lớp ý tưởng chồng lên nhau. Lý do chọn và phương án đã loại: [ADR-0001](adr/0001-modular-monolith-hexagonal-ddd.md).

| Lớp | Trả lời câu hỏi | Kiến thức |
|---|---|---|
| **DDD chiến lược**: bounded context, context map | Chia hệ thống thành những phần nào, phần nào nói chuyện với phần nào | G3.09 mục 11, G3.08 |
| **Hexagonal / Clean**: ports and adapters | Bên trong mỗi phần, mũi tên phụ thuộc đi hướng nào | G3.07 mục 3–5 |
| **DDD chiến thuật**: aggregate, value object, domain event | Luật nghiệp vụ được viết thế nào | G3.09 mục 3–10, G0.03 |

Quy ước viết code cho từng loại file: [coding-conventions.md](coding-conventions.md). Thuật ngữ: [glossary.md](glossary.md).

### 4.1. DDD chiến lược: bounded context và context map

Mỗi bounded context là **một module** (một package gốc), có ngôn ngữ, dữ liệu và luật riêng.

```mermaid
flowchart LR
    users["users<br/>Tài khoản, địa chỉ"]
    catalog["catalog<br/>Sản phẩm, biến thể, tồn kho"]
    cart["cart<br/>Giỏ hàng"]
    orders["orders<br/>Đơn hàng"]

    cart -- "Customer/Supplier<br/>qua ACL" --> catalog
    orders -- "qua ACL" --> catalog
    orders -- "qua ACL" --> cart
    orders -- "qua ACL" --> users
```

| Quan hệ | Kiểu (context map) | Cách làm |
|---|---|---|
| `orders` → `catalog`, `cart`, `users` | Customer/Supplier | `orders` định nghĩa **port** bằng ngôn ngữ của mình (`StockReservationPort`); adapter trong `orders` gọi **API công khai** của module kia và dịch dữ liệu: đó là **anti-corruption layer** (ACL) |
| `cart` → `catalog` | Customer/Supplier | Tương tự: `cart` hỏi giá và tình trạng còn hàng qua `VariantCatalogPort` |
| Mọi module → `shared` | Shared kernel | Chỉ vài kiểu ổn định: `Money`, `Quantity`, `AggregateRoot`, `DomainEvent`, `DomainException`, `@UseCase`, `Page`, và helper web `Problems`, `AuthenticatedUser` |

Cùng một từ có thể mang nghĩa khác nhau ở mỗi context. Ví dụ "sản phẩm":
- Ở `catalog`, đó là `Product`, có mô tả, ảnh, mọi biến thể.
- Ở `orders`, đó là một `OrderItem`, chỉ giữ tên, SKU và giá **lúc đặt**.

Vì vậy `orders` không dùng class `Product` của `catalog`; nó có mô hình riêng.

### 4.2. DDD chiến thuật: aggregate của từng context

Thiết kế aggregate **nhỏ**: chỉ gom những gì phải nhất quán ngay lập tức (G3.09 mục 4.3 luật 6).

| Context | Aggregate root | Bên trong | Bất biến chính |
|---|---|---|---|
| `users` | `User` | `Address` | Email đúng định dạng; tối đa 10 địa chỉ; đúng một địa chỉ mặc định khi có địa chỉ |
| `users` | `LoginAttempts` (một cho mỗi cặp email, IP) | — | Sai 5 lần trong 15 phút → khóa 15 phút; đang khóa thì không kiểm mật khẩu ([ADR-0004](adr/0004-login-throttling.md)) |
| `catalog` | `Category` | — | Không là cha của chính nó; slug hợp lệ |
| `catalog` | `Product` | `ProductVariant`, `ProductImage` | SKU không trùng trong sản phẩm; chỉ `ACTIVE` khi có ≥ 1 biến thể và ≥ 1 ảnh; giá > 0 |
| `catalog` | `StockItem` (một cho mỗi biến thể) | — | `onHand ≥ 0`; `reserve(q)` chỉ thành công khi đủ hàng |
| `cart` | `Cart` | `CartItem` | Mỗi biến thể một dòng; số lượng 1–10; tối đa 20 dòng |
| `orders` | `Order` | `OrderItem`, `OrderStatusChange` | Không rỗng; chuyển trạng thái đúng luật; tổng tiền = tổng dòng + phí ship; giá đã chốt không đổi |

**Vì sao `StockItem` tách khỏi `Product`?** Nếu tồn kho nằm trong aggregate `Product`, mỗi lần trừ kho size 42 sẽ khóa **cả sản phẩm**: người mua size 41 cùng lúc phải chờ, và admin sửa mô tả cũng tranh chấp với khách đặt hàng. Tách `StockItem` ra thì mỗi biến thể là một đơn vị khóa riêng (G3.09 mục 6.2, G4.07). Cái giá: hai aggregate cần phối hợp khi tạo biến thể mới (tạo `StockItem` với số lượng 0).

**Aggregate tham chiếu nhau bằng ID:** `Cart` giữ `VariantId`, `Order` giữ `UserId` và `VariantId`, không giữ object (G3.09 mục 7.2).

### 4.3. Toàn cảnh source code

```
backend/src/main/java/com/stridely/
├── StridelyApplication.java
├── shared/                             SHARED KERNEL: nhỏ, ổn định, ít thay đổi
│   ├── domain/                         AggregateRoot, DomainEvent, DomainException, Money, Quantity
│   ├── application/                    @UseCase, @ReadOnlyUseCase (annotation riêng), Page, PageRequest
│   └── adapter/in/web/                 PageResponse, MoneyResponse, InvalidRequestException, AuthenticatedUser
├── config/                             SecurityConfig, SessionConfig, ClockConfig, GlobalExceptionHandler, CorrelationIdFilter
├── users/                              ┐
├── catalog/                            │ mỗi module cùng một khuôn (mục 4.4)
├── cart/                               │
└── orders/                             ┘
    (bản 2: drops/, payments/, notifications/)

backend/src/test/java/com/stridely/
├── ModularityTests.java                Spring Modulith: ranh giới giữa module
├── HexagonalArchitectureTests.java     ArchUnit: luật bên trong module
├── TestcontainersConfiguration.java
└── orders/
    ├── domain/model/OrderTest.java                     Java thuần
    ├── application/service/PlaceOrderServiceTest.java  fake in-memory
    ├── application/InMemoryOrderRepository.java        fake dùng chung cho test
    ├── adapter/in/web/OrderControllerTest.java         @WebMvcTest
    ├── adapter/out/persistence/OrderPersistenceAdapterIT.java  Testcontainers
    └── OrdersModuleIT.java                             @ApplicationModuleTest
```

### 4.4. Bên trong một module: `orders/`

```
orders/
├── OrdersApi.java                       CÔNG KHAI: interface cho module khác gọi (chỉ khi cần)
├── OrderPlacedIntegrationEvent.java     CÔNG KHAI: sự kiện ra khỏi context (bản 2)
│
├── domain/                              ═══ LÕI: Java thuần, không Spring, không JPA ═══
│   ├── model/
│   │   ├── Order.java                   aggregate root
│   │   ├── OrderItem.java               entity con, chỉ sửa qua Order
│   │   ├── OrderStatusChange.java       entity con, lịch sử trạng thái
│   │   ├── OrderId.java, OrderCode.java, IdempotencyKey.java    value object
│   │   ├── OrderStatus.java             enum có hành vi
│   │   ├── ShippingAddress.java                                 value object
│   ├── event/
│   │   ├── OrderEvent.java              sealed interface
│   │   ├── OrderPlaced.java, OrderCancelled.java, OrderStatusChanged.java
│   ├── exception/
│   │   ├── OrdersException.java         sealed, extends DomainException
│   │   ├── EmptyOrderException.java, OutOfStockException.java,
│   │   │   InvalidOrderTransitionException.java, OrderNotFoundException.java
│   └── service/
│       └── ShippingFeePolicy.java       domain service
│
├── application/                         ═══ ĐIỀU PHỐI: không chứa luật nghiệp vụ ═══
│   ├── port/
│   │   ├── in/                          driving port: adapter vào gọi
│   │   │   ├── PlaceOrderUseCase.java, CancelOrderUseCase.java, ChangeOrderStatusUseCase.java
│   │   │   └── FindOrdersQuery.java
│   │   └── out/                         driven port: application gọi ra
│   │       ├── OrderRepository.java     một repository cho mỗi aggregate root
│   │       ├── OrderViewPort.java       phía đọc, trả thẳng View
│   │       ├── StockReservationPort.java, CartPort.java, AddressPort.java
│   ├── command/                         dữ liệu vào use case ghi: PlaceOrderCommand, CancelOrderCommand...
│   ├── query/                           dữ liệu vào phía đọc: bộ lọc, kiểu sắp xếp (OrderFilter, OrderSort)
│   ├── view/                            OrderView.java, OrderSummaryView.java, CartLine.java
│   └── service/                         PlaceOrderService.java implements PlaceOrderUseCase...
│
└── adapter/
    ├── in/
    │   ├── web/                         OrderController, AdminOrderController,
    │   │                                PlaceOrderRequest, OrderResponse, OrdersExceptionHandler
    │   └── event/                       (bản 2) PaymentEventListener
    └── out/
        ├── persistence/                 OrderJpaEntity, OrderItemJpaEntity, OrderJpaRepository,
        │                                OrderPersistenceMapper, OrderPersistenceAdapter, OrderViewAdapter
        ├── catalog/                     CatalogStockAdapter     (ACL tới catalog)
        ├── cart/                        CartAdapter             (ACL tới cart)
        └── users/                       UsersAddressAdapter     (ACL tới users)
```

**Repository đặt ở `application/port/out`, không ở `domain`:** theo G3.07 mục 3.4, interface thuộc về bên dùng nó, mà chỉ application gọi repository. Domain vì vậy **thuần tính toán**, không có cả interface I/O. Nếu sau này một domain service bắt buộc phải đọc dữ liệu, chuyển repository của **riêng aggregate đó** vào `domain` và ghi lý do.

**Mỗi module dùng đúng khuôn này**, kể cả module gần như CRUD (`users`, `cart`): nhất quán quan trọng hơn tiết kiệm vài file. Cái giá được ghi trong ADR-0001.

**Domain model chỉ ra đời cùng use case ghi đầu tiên cần nó.** Phía đọc không dựng aggregate (CQRS mức nhẹ, coding-conventions mục 3.6), nên một module mới chỉ có use case đọc sẽ có `domain/model/` gần như trống. Ví dụ: sau US-01, `catalog` mới có `Gender` (kiểu domain mà `ProductFilter` dùng). Aggregate tồn tại để giữ bất biến khi ghi; dựng trước khi có lệnh ghi là đoán thiết kế mà không có luật nào để test. Lộ trình của `catalog`: `StockItem` ở US-05 (không trừ quá tồn kho, NFR-01); `Product`, `ProductVariant`, `Sku`, `Category` ở US-07 (SKU không trùng, giá > 0, ẩn hay hiện sản phẩm).

### 4.5. Luật phụ thuộc

```
adapter.in ──► application.port.in ◄── application.service ──► domain
                                              │                  ▲
                                              ▼                  │
                                    application.port.out ◄── adapter.out
```

| Package | Được import | Cấm import |
|---|---|---|
| `domain` | JDK, `shared.domain` | Spring, Jakarta (JPA, Validation), Jackson, Lombok, `application`, `adapter` |
| `application` | `domain`, `shared`, `@UseCase`/`@ReadOnlyUseCase` | JPA, Spring MVC, `adapter` |
| `adapter.in` | `application.port.in`, `command`, `view`, exception của `domain` (để ánh xạ lỗi), Spring MVC | `domain.model`, `application.service`, `adapter.out` |
| `adapter.out` | `domain`, `application.port.out`, `view`, JPA, API công khai của module khác | `adapter.in`, `application.service`, package con của module khác |
| Module khác | `orders.OrdersApi`, `orders.*IntegrationEvent` | Mọi package con của `orders` |

**Kiểm bằng máy** (G3.07 mục 9):

```java
@AnalyzeClasses(packages = "com.stridely")
class HexagonalArchitectureTests {

  @ArchTest
  static final ArchRule hexagonal = onionArchitecture()
      .domainModels("..domain.model..", "..domain.event..", "..domain.exception..")
      .domainServices("..domain.service..")
      .applicationServices("..application..")
      .adapter("web", "..adapter.in.web..")
      .adapter("events", "..adapter.in.event..")
      .adapter("persistence", "..adapter.out.persistence..")
      .adapter("acl", "..adapter.out.catalog..", "..adapter.out.cart..", "..adapter.out.users..");

  @ArchTest
  static final ArchRule domain_is_pure = noClasses().that().resideInAPackage("..domain..")
      .should().dependOnClassesThat().resideInAnyPackage(
          "org.springframework..", "jakarta..", "com.fasterxml..", "lombok..");

  @ArchTest
  static final ArchRule services_are_hidden = classes().that().resideInAPackage("..application.service..")
      .should().notBePublic();
}

class ModularityTests {
  @Test void modules_respect_boundaries() {
    ApplicationModules.of(StridelyApplication.class).verify();
  }
}
```

### 4.6. Đi theo một request: `POST /api/v1/orders`

```
adapter.in.web.OrderController
  │  @Valid PlaceOrderRequest (hình dạng) → toCommand() → PlaceOrderCommand (bắt buộc, độ dài)
  ▼
application.port.in.PlaceOrderUseCase  ←implements─  application.service.PlaceOrderService   @UseCase → transaction mở
  1. orderRepository.findByIdempotencyKey(...)   có rồi → trả id cũ
  2. cartPort.itemsOf(buyer)                     → adapter.out.cart.CartAdapter → cart.CartApi
  3. stockReservationPort.reserve(lines)         → adapter.out.catalog.CatalogStockAdapter → catalog.CatalogApi
                                                    → StockItem.reserve(q) trong catalog (OutOfStock nếu thiếu)
  4. addressPort.get(buyer, addressId)           → adapter.out.users.UsersAddressAdapter → users.UsersApi
  5. Order.place(...)                            ← DOMAIN: kiểm bất biến, ghi sự kiện OrderPlaced
  6. orderRepository.save(order)                 → adapter.out.persistence: map sang JPA, lưu, phát sự kiện
  7. cartPort.clear(buyer)
  ▼                                               transaction commit (hoặc rollback toàn bộ)
OrderController → findOrdersQuery.byId(...) → OrderResponse.from(view) → 201 + Location
Exception → OrdersExceptionHandler (switch trên sealed OrdersException) → ProblemDetail
```

**Một transaction sửa ba aggregate** (`Order`, các `StockItem`, `Cart`) là **ngoại lệ có chủ đích** với luật "một transaction một aggregate" (G3.09 mục 4.3 luật 4, mục 7.3). Chấp nhận ở bản 1 vì cả ba nằm trong cùng một PostgreSQL, và khách cần thấy "đặt xong là đã trừ kho". Phương án nhất quán sau (Saga, G9.05) được ghi trong ADR-0001 để xem lại ở bản 2.

---

## 5. Quy ước xuyên suốt (cross-cutting)

### 5.1. Xử lý lỗi (G4.01 mục 5–6, G4.03 mục 8)

- **Domain không biết HTTP.** Mỗi module có cây lỗi `sealed`, gốc là `shared.domain.DomainException` (unchecked, để transaction rollback):

```java
public abstract sealed class OrdersException extends DomainException
    permits EmptyOrderException, OutOfStockException, InvalidOrderTransitionException, OrderNotFoundException { ... }
```

- **Mỗi module tự ánh xạ lỗi của mình** trong `adapter/in/web/<Module>ExceptionHandler`. `switch` trên kiểu `sealed` nên không cần `default`: thêm lỗi mới mà quên ánh xạ là lỗi biên dịch.

```java
@RestControllerAdvice(basePackageClasses = OrdersExceptionHandler.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class OrdersExceptionHandler {
  @ExceptionHandler(OrdersException.class)
  ProblemDetail handle(OrdersException e) {
    return switch (e) {
      case EmptyOrderException _ -> Problems.of(CONFLICT, "cart-empty", "Giỏ hàng trống", "Giỏ hàng chưa có sản phẩm.");
      case OutOfStockException x -> Problems.of(CONFLICT, "out-of-stock", "Không đủ hàng", x.describe());
      case InvalidOrderTransitionException _ -> Problems.of(CONFLICT, "invalid-order-transition", ...);
      case OrderNotFoundException _ -> Problems.of(NOT_FOUND, "not-found", "Không tìm thấy", "Không tìm thấy đơn hàng.");
    };
  }
}
```

- `config/GlobalExceptionHandler extends ResponseEntityExceptionHandler` lo phần còn lại: tham số query sai (`400 invalid-input`), body JSON sai (`422 validation-error`), chưa đăng nhập (`401`), không đủ quyền hoặc thiếu token CSRF (`403`), sai kiểu, `500`.
- `400` sai hình dạng, `422` giá trị không hợp lệ, `409` xung đột trạng thái, `404` không thấy, `401` chưa đăng nhập, `403` không đủ quyền.
- `500` chỉ có câu chung chung kèm `requestId`; stack trace chỉ nằm trong log. Client rẽ nhánh theo `type`, không theo `detail`.

### 5.2. Transaction (G4.06, G4.03 mục 4)

- Ranh giới transaction là **một use case**. Hai annotation riêng trong `shared.application`, là **chỗ duy nhất** tầng application chạm tới Spring:

```java
@Target(TYPE) @Retention(RUNTIME) @Documented
@Component
@Transactional
public @interface UseCase {}

@Target(TYPE) @Retention(RUNTIME) @Documented
@Component
@Transactional(readOnly = true)
public @interface ReadOnlyUseCase {}
```

- Không gọi dịch vụ ngoài (upload ảnh, cổng thanh toán) bên trong transaction.
- Domain event được phát **sau khi lưu**, trong cùng transaction; Spring Modulith lưu chúng vào event publication registry (outbox) để listener chạy sau commit.
- `spring.jpa.open-in-view=false`.

### 5.3. Cấu hình và secret (G6.03, G4.03 mục 9)

- Cấu hình riêng của app gom vào `@ConfigurationProperties("stridely.*")` + `@Validated`: sai cấu hình thì app **không khởi động** (fail fast).
- Profile: `dev` (máy cá nhân), `test` (Testcontainers tự cấp kết nối). Production chỉ khác ở biến môi trường.
- Secret (mật khẩu DB, khóa Cloudinary) **chỉ** đến từ biến môi trường. `.env.example` liệt kê đủ biến với giá trị giả; `.env` nằm trong `.gitignore`. Session phía server không cần khóa ký nào (ADR-0003).
- Biến riêng của app dùng tiền tố `STRIDELY_` (ví dụ `STRIDELY_DB_URL`).

### 5.4. Database (G4.08)

- Schema chỉ đổi qua Flyway: `db/migration/V<số>__<mô_tả>.sql`, một file một thay đổi logic.
- **Không bao giờ sửa migration đã merge vào `main`**; sửa bằng migration mới.
- `spring.jpa.hibernate.ddl-auto=validate`: entity lệch schema thì app không khởi động.
- Tiền lưu `BIGINT` (đơn vị đồng, VND không có phần lẻ).

### 5.5. Log (G7.01)

- Log có cấu trúc (JSON ở staging/production, dạng đọc được ở dev), qua SLF4J.
- Mỗi request có `requestId` trong MDC, trả về qua header `X-Request-Id` và có trong body lỗi `500` để tra log.
- Không bao giờ log: mật khẩu, hash mật khẩu, cookie session, token CSRF, số điện thoại/địa chỉ đầy đủ. Request, command có mật khẩu ghi đè `toString()` để che mật khẩu.
- `WARN` cho lỗi nghiệp vụ bất thường, `ERROR` cho lỗi cần người xử lý; lỗi `4xx` thông thường không log `ERROR`.

### 5.6. Thời gian

- Application inject `Clock` và truyền `Instant now` xuống domain; domain không bao giờ gọi `Instant.now()` (G5.01 mục 11, G3.09 mục 8.1).
- Lưu `TIMESTAMPTZ`, API trả ISO-8601 UTC có `Z`.

### 5.7. Spring

- Chỉ constructor injection (viết tay, không Lombok), field `final`.
- Actuator chỉ lộ `health` (thêm `prometheus` ở bản 3).

---

## 6. Frontend: kiến trúc và cấu trúc source code

Bộ Lessons không có phần frontend riêng; mục này dựa vào cách dự án Next.js thực tế làm (khuôn "feature folder" của [bulletproof-react](https://github.com/alan2207/bulletproof-react), quy ước App Router của Next.js) và nối với lesson ở chỗ có: G4.02 (kiểu sinh từ OpenAPI), G8.01, G8.02 (XSS, CSRF, token), G5.04 (E2E). Quy ước chi tiết từng file: [coding-conventions.md](coding-conventions.md) phần B (mục 9–16).

### 6.1. Nguyên tắc

| Nguyên tắc | Cụ thể | Tương ứng ở backend |
|---|---|---|
| Frontend **không giữ luật nghiệp vụ** | Giá, tồn kho, trạng thái đơn luôn lấy từ API; frontend chỉ kiểm để báo lỗi sớm | Backend là nguồn sự thật |
| **`app/` chỉ định tuyến** | `page.tsx`, `layout.tsx` mỏng: lấy tham số, ghép component từ `features/` | Controller mỏng |
| **Feature ≈ bounded context** | `features/catalog`, `cart`, `orders`, `auth`, `account`, `admin` | Module |
| **Feature chỉ lộ `index.ts`** | Feature khác và `app/` chỉ import từ `@/features/cart`, không import file con | `*Api.java` công khai |
| **Phụ thuộc một chiều, kiểm bằng máy** | `app → features → components, lib, types`; `eslint-plugin-boundaries` chạy trên CI | ArchUnit + Spring Modulith |
| **Kiểu API sinh từ OpenAPI** | `types/api.d.ts` sinh bằng `openapi-typescript`; backend đổi API thì frontend lỗi lúc build | G4.02 |

### 6.2. Cấu trúc thư mục

```
frontend/
├── package.json, next.config.ts, tsconfig.json, eslint.config.mjs, vitest.config.ts
├── playwright.config.ts
├── e2e/                                    Playwright: hành trình chính, chạy với backend thật
│   ├── checkout.spec.ts                    xem → giỏ → đặt hàng
│   └── admin-order-status.spec.ts
└── src/
    ├── app/                                CHỈ định tuyến và ghép trang
    │   ├── layout.tsx                      <Providers> (QueryClient), SiteHeader + UserMenu
    │   ├── providers.tsx                   'use client'
    │   ├── page.tsx                        trang chủ (Server Component)
    │   ├── error.tsx, not-found.tsx
    │   ├── products/page.tsx               /products?size=42 (US-01), Server Component
    │   ├── products/[slug]/page.tsx        /products/air-runner (US-02), Server Component, lấy lúc có request (mục 6.4)
    │   ├── login/page.tsx, register/page.tsx   dựng sẵn hoàn toàn; form là Client Component (US-03)
    │   ├── cart/page.tsx                   client (US-04)
    │   ├── checkout/page.tsx               client, cần đăng nhập (US-05)
    │   ├── (account)/
    │   │   ├── layout.tsx                  <RequireAuth>: chưa đăng nhập → /login?next=...
    │   │   ├── orders/page.tsx, orders/[code]/page.tsx   (US-06)
    │   │   └── addresses/page.tsx
    │   └── admin/
    │       ├── layout.tsx                  <RequireAuth role="ADMIN">
    │       ├── products/..., orders/...    (US-07, US-08)
    │
    ├── features/
    │   ├── catalog/
    │   │   ├── index.ts                    API công khai của feature
    │   │   ├── api/                        get-categories.ts, get-products.ts, get-product.ts (server-only)
    │   │   ├── components/                 CategorySection, ProductListSection, ProductDetailSection (trang dùng);
    │   │   │                               ProductFilters, ProductGrid, ProductCard, VariantPicker...
    │   │   ├── lib/                        product-search.ts: đọc/ghi bộ lọc trên URL; variant-selection.ts (hàm thuần)
    │   │   └── types.ts                    kiểu riêng của giao diện (nếu khác kiểu API)
    │   ├── cart/
    │   │   ├── index.ts
    │   │   ├── api/                        get-cart.ts, set-item-quantity.ts, remove-item.ts, merge-cart.ts
    │   │   ├── components/                 CartSection (trang /cart), CartLine, CartLink (header), AddToCartButton
    │   │   ├── stores/guest-cart.store.ts  giỏ tạm ở localStorage, đọc bằng useSyncExternalStore (chỉ khi chưa đăng nhập)
    │   │   ├── lib/limits.ts               giới hạn 10 cái một dòng, 20 dòng (chép từ backend)
    │   │   └── hooks/                      use-cart.ts: một hook che hai nguồn (giỏ server hoặc giỏ tạm);
    │   │                                   use-merge-guest-cart.ts: gộp giỏ tạm khi đã đăng nhập
    │   ├── auth/
    │   │   ├── index.ts
    │   │   ├── api/                        get-me.ts (getMe, useMe: GET /me), log-in.ts, register.ts, log-out.ts, keys.ts
    │   │   ├── components/                 LogInForm, RegisterForm, UserMenu (RequireAuth thêm ở US-04)
    │   │   ├── schemas/                    credentials.schema.ts (luật chung email, mật khẩu), log-in.schema.ts, register.schema.ts
    │   │   └── lib/next-path.ts            trang quay về sau khi đăng nhập, chặn open redirect
    │   ├── orders/                         api/ (place-order, get-orders, get-order, cancel-order), components/, schemas/
    │   ├── account/                        địa chỉ giao hàng
    │   └── admin/                          products/, orders/ (cùng khuôn api/components/schemas)
    │
    ├── components/
    │   ├── ui/                             Button, Input, Select, TextField, FormError, Loading, SectionErrorBoundary
    │   └── layout/                         Page (khung mọi trang), SiteHeader (nhận UserMenu qua prop)
    ├── lib/
    │   ├── server-api-client.ts            server Next.js → API: dữ liệu công khai, ném ApiError
    │   ├── browser-api-client.ts           trình duyệt → /api qua Nginx (cùng origin): header X-XSRF-TOKEN, ném ApiError
    │   ├── api-error.ts                    class ApiError(problem, retryAfterSeconds): đọc Problem Details
    │   ├── problem-messages.ts             câu báo lỗi cho từng problem.type
    │   ├── apply-problem-to-form.ts        422 → lỗi dưới đúng ô, lỗi khác → đầu form
    │   ├── query-client.ts                 cấu hình TanStack Query (retry, staleTime)
    │   ├── server-env.ts, public-env.ts    kiểm biến môi trường (server, NEXT_PUBLIC_) bằng Zod
    │   └── format.ts                       formatVnd, formatDateTime
    ├── types/
    │   └── api.d.ts                        SINH TỰ ĐỘNG từ OpenAPI, không sửa tay
    └── test/
        ├── msw/handlers.ts, server.ts      mock API cho test component
        └── render.tsx                      render kèm providers
```

Đồng bộ kiểu với backend:

```bash
npm run gen:api     # openapi-typescript http://localhost:8080/v3/api-docs -o src/types/api.d.ts
```

CI chạy `gen:api` từ spec do backend xuất ra, rồi `git diff --exit-code`: nếu kiểu thay đổi mà chưa commit thì CI đỏ.

### 6.3. Luật phụ thuộc

| Từ | Được import | Không được import |
|---|---|---|
| `app/` | `features/*` (qua `index.ts`), `components/`, `lib/` | file con trong `features/x/...` |
| `features/x` | chính nó, `features/y` qua `index.ts`, `components/`, `lib/`, `types/` | file con của `features/y`; `app/` |
| `components/`, `lib/` | `lib/`, `types/` | `features/`, `app/` |
| `types/api.d.ts` | — | (chỉ được dùng trong `features/*/api/` và `lib/`) |

Kiểu API (`components['schemas']['OrderResponse']`) chỉ xuất hiện trong `api/`. Component nhận props có kiểu riêng của giao diện; nếu API đổi tên trường, chỉ sửa ở `api/`. Đây là phiên bản nhẹ của anti-corruption layer.

### 6.4. Lấy dữ liệu và state

| Loại dữ liệu | Ở đâu | Công cụ | Ví dụ |
|---|---|---|---|
| Công khai, cần SEO | **Server Component** | `'use cache'` + `cacheLife` (Next.js 16, Cache Components), hoặc lấy lúc có request trong `<Suspense>` | Danh sách, chi tiết sản phẩm, danh mục |
| Riêng của người dùng | **Client Component** | TanStack Query | Giỏ, đơn hàng, địa chỉ, admin |
| Trạng thái trên URL | URL search params | `searchParams` của trang, đọc bằng `features/catalog/lib/product-search.ts`; bộ lọc là form GET | Bộ lọc size, màu, trang |
| Giỏ của khách chưa đăng nhập | Client | `localStorage` + `useSyncExternalStore` của React | `guest-cart.store.ts` |
| Người đang đăng nhập | Client | TanStack Query trên `GET /me`; phiên thật nằm ở cookie `HttpOnly` | `use-me.ts` |
| Trạng thái form | Client | React Hook Form + Zod | Checkout, đăng nhập |

Ba luật:
- Dữ liệu từ server **chỉ** nằm trong TanStack Query (hoặc Server Component), không chép sang store ở trình duyệt.
- Không lấy cùng một dữ liệu bằng hai cách.
- Sau khi ghi (mutation): response trả cả tài nguyên thì `setQueryData` (giỏ, `me`); không thì `invalidateQueries`. Query key đặt tên tập trung trong `api/keys.ts` (`cartKeys.cart`, `authKeys.me`).

Trạng thái tồn kho không được cache lâu; nút "Thêm vào giỏ" luôn để backend quyết định (`409 out-of-stock`).

Next.js 16 bật **Cache Components**: dữ liệu mặc định lấy lúc có request, chỉ những gì gắn `'use cache'` mới được cache và dựng sẵn lúc build. Hệ quả:
- Component lấy dữ liệu không cache phải nằm trong `<Suspense>`; phần còn lại của trang vẫn được dựng sẵn (Partial Prerender).
- `next build` trên CI không cần backend chạy, miễn là không có hàm `'use cache'` nào gọi API lúc build.
- **Quyết định ở US-01: danh sách sản phẩm không cache ở Next.js.**
  - Trang phụ thuộc `searchParams`, nên số tổ hợp bộ lọc gần như vô hạn: cache theo từng URL hầu như không trúng lại.
  - Danh sách có cờ còn hàng; cache thì khách thấy "còn hàng" cho sản phẩm vừa hết.
  - Backend đã đủ nhanh ở quy mô này (đo ở NFR-02).
  - Xem lại khi NFR-02 không đạt, hoặc cho trang danh mục không lọc (URL ít, đáng cache bằng `'use cache'` + `cacheLife` ngắn).
- Menu danh mục vẫn lấy lúc có request. Dữ liệu ít đổi nên là ứng viên đầu tiên cho `'use cache'`; chưa làm vì chưa có số đo cho thấy cần.
- **Quyết định ở US-02: trang chi tiết sản phẩm cũng không cache.**
  - Trang có cờ còn hàng của từng size. Cache thì khách thấy size "còn hàng" trong khi đã hết; khi có giỏ (US-04), backend vẫn chặn bằng `409 out-of-stock`, nhưng trải nghiệm tệ.
  - `generateMetadata` và trang cùng cần sản phẩm: `getProduct` bọc trong `cache` của React, nên một request chỉ gọi API một lần.
  - Đánh đổi: sản phẩm không có hoặc đã ẩn gọi `notFound()` **sau** khi khung trang đã gửi, nên HTTP status là `200` chứ không phải `404`. Next.js thêm `<meta name="robots" content="noindex">`, nên công cụ tìm kiếm không lập chỉ mục URL đó. Muốn status `404` thật thì phải biết sản phẩm không tồn tại trước khi gửi khung trang (prerender bằng `generateStaticParams` + `'use cache'`), tức là quay lại bài toán cache cờ còn hàng ở trên.
  - Xem lại khi: SEO cần status `404` thật, hoặc tách phần thông tin ít đổi (tên, mô tả, ảnh) ra cache riêng và chỉ lấy cờ còn hàng lúc có request.

### 6.5. Đăng nhập trên trình duyệt ([ADR-0003](adr/0003-server-side-session.md))

```mermaid
sequenceDiagram
    participant B as Trình duyệt (React)
    participant A as API
    B->>A: GET /me (lần tải trang đầu)
    A-->>B: 401 + Set-Cookie XSRF-TOKEN (đọc được bằng JS)
    B->>A: POST /auth/login {email, password}, header X-XSRF-TOKEN
    A-->>B: 200 {user} + Set-Cookie stridely_session (HttpOnly), session ID mới
    B->>A: GET /cart (cookie session tự gửi)
    A-->>B: 200
    B->>A: POST /auth/logout, header X-XSRF-TOKEN
    A-->>B: 204, session bị xóa
```

- Tải lại trang: `useMe()` gọi `GET /me`; `200` là đã đăng nhập, `401` là khách. Không có token nào để làm mới.
- Mọi request ghi: `browser-api-client.ts` đọc cookie `XSRF-TOKEN` rồi gửi lại qua header `X-XSRF-TOKEN`.
- Đăng nhập, đăng ký xong: response đã có người dùng nên ghi thẳng vào `me` (`setQueryData`), không gọi lại `GET /me`.
- Đã đăng nhập mà còn giỏ tạm: `CartLink` ở header gộp vào giỏ tài khoản (`POST /cart/merge`) rồi xóa giỏ tạm (US-04). Đặt ở header nên áp dụng cho mọi cách đăng nhập (trang đăng nhập, đăng ký, phiên còn hạn).
- `RequireAuth` ở layout client lo việc chuyển hướng tới `/login?next=`; quyền thật luôn do backend kiểm (`401`, `403`, đơn người khác → `404`). Cookie session cũng tới được Next.js server (cùng site), nên sau này có thể thêm chuyển hướng phía server nếu cần.
- Next.js đặt header `Content-Security-Policy`, `X-Content-Type-Options`, `Referrer-Policy` trong `next.config.ts` (G8.01 mục 6.4); không dùng `dangerouslySetInnerHTML` với dữ liệu người dùng.
  - `connect-src` chỉ cho `'self'` và origin của API: script lạ (nếu lọt vào) không gửi dữ liệu đi nơi khác được.
  - Đánh đổi: `script-src` còn `'unsafe-inline'` vì Next.js chèn script inline để nạp trang. Bỏ được bằng nonce, nhưng nonce bắt mọi trang render lúc có request, mất phần dựng sẵn (Cache Components). Ta chọn giữ dựng sẵn vì không chèn HTML từ người dùng; xem lại nếu có nội dung do người dùng soạn (đánh giá sản phẩm).
- Sau đăng nhập, `?next=` chỉ nhận đường dẫn trong site (`/...`, không `//`): chặn open redirect, khi link đăng nhập thật đưa người dùng sang trang giả.
- Đăng xuất: đặt `me` là khách rồi xóa mọi query khác, để dữ liệu riêng không còn lại cho người dùng sau trên cùng máy.

### 6.6. Xử lý lỗi

| Lỗi | Xử lý ở đâu | Người dùng thấy gì |
|---|---|---|
| `422 validation-error` | Form: `errors[].field` → `setError(field)` | Lỗi đỏ dưới đúng ô |
| `409 out-of-stock`, `409 cart-empty` | Component gọi mutation, theo `problem.type` | Thông báo cụ thể, giỏ được tải lại |
| `401` | `GET /me`: là khách, `useMe()` trả `null`. Request khác (từ US-04): xóa dữ liệu `me`, chuyển tới `/login?next=` | Link "Đăng nhập" / trang đăng nhập |
| `403 csrf-token-invalid` | `browser-api-client.ts`: đọc lại cookie `XSRF-TOKEN`, gửi lại một lần | Thường không thấy gì |
| `429 login-locked` | Form đăng nhập, đọc `Retry-After` | "Bạn đã nhập sai quá nhiều lần, thử lại sau N phút" |
| `403` | `RequireAuth` / trang | Trang "Không có quyền" |
| `404` | Server Component gọi `notFound()` | `not-found.tsx`; với trang lấy dữ liệu lúc có request, HTTP status vẫn `200` kèm `noindex` (mục 6.4) |
| Lỗi khi render một phần trang | Error boundary tạo bằng `catchError` (`next/error`), có nút `retry()`; **không** `try/catch` quanh JSX hay quanh `fetch` (nuốt tín hiệu nội bộ của Next.js) | Báo lỗi tại chỗ, phần còn lại của trang vẫn chạy |
| `500`, mất mạng | `error.tsx`, toast | "Có lỗi xảy ra", kèm `requestId` để báo lỗi (G7.01) |

Văn bản hiển thị cho từng `problem.type` nằm ở một chỗ: `lib/problem-messages.ts`. Frontend không hiển thị nguyên `detail` của server cho lỗi `500`.

### 6.7. Test frontend

| Tầng | Công cụ | Test gì |
|---|---|---|
| Hàm thuần | Vitest | `variant-selection`, `product-search`, `money`, schema Zod, `guest-cart.store` |
| Component | Vitest + Testing Library + **MSW** | Chọn size, thêm vào giỏ, form checkout hiện lỗi 422 đúng ô |
| Kiến trúc | `eslint-plugin-boundaries` | Luật phụ thuộc mục 6.3 |
| Hợp đồng | `gen:api` + `tsc --noEmit` trên CI | Kiểu frontend khớp OpenAPI của backend |
| E2E | Playwright, backend thật (Docker Compose) | 3–5 hành trình chính, có viewport mobile |

Chi tiết: [test-strategy.md](test-strategy.md).

---

## 7. Các quyết định sẽ cần ADR (chưa viết, viết khi tới lúc)

| Khi nào | Quyết định | Phương án sẽ so sánh |
|---|---|---|
| US-05 | Cách chống bán vượt tồn kho | `UPDATE` có điều kiện vs optimistic (`@Version`) vs pessimistic (`SELECT ... FOR UPDATE`), có test đồng thời đo thật |
| US-07 | Lưu ảnh | Cloudinary vs MinIO vs đĩa cục bộ |
| Bản 3 | Deploy ở đâu | Render/Railway vs VPS + Docker vs cloud lớn |

Các thành phần như Nginx, Redis, message queue, read replica chưa có ở đây là **cố ý**; khi nào thêm và vì sao: [evolution.md](evolution.md).
