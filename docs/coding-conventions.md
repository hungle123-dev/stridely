# Coding conventions

| | |
|---|---|
| Trạng thái | Bản nháp |
| Ngày | 2026-12-10 |
| Liên quan | [architecture.md](architecture.md) mục 4, 6 · [ADR-0001](adr/0001-modular-monolith-hexagonal-ddd.md) · [ADR-0003](adr/0003-server-side-session.md) · [glossary.md](glossary.md) · G3.07, G3.09, G0.03, G1.08, G8.01 |

Tài liệu này trả lời: **mỗi loại file được viết thế nào**.

- **Phần A: Backend** (mục 1–8): ví dụ lấy từ module `orders`; các module khác làm giống hệt.
- **Phần B: Frontend** (mục 9–16): ví dụ lấy từ feature `cart`.

---

# Phần A: Backend

## 1. Quy ước chung

| Chủ đề | Quy ước | Vì sao |
|---|---|---|
| Ngôn ngữ chung | Tên class, method, biến khớp [glossary.md](glossary.md). Thuật ngữ mới → thêm vào glossary **trước** khi code | G3.09 mục 2 |
| Phạm vi truy cập | Mặc định **package-private**; chỉ `public` khi tầng khác cần | Trình biên dịch giữ ranh giới thay cho trí nhớ |
| Bất biến | Field `final` khi có thể; `record` cho value object, command, view, request, response, event | Ít trạng thái đổi = ít bug |
| Null | Domain không nhận, không trả `null`; `Objects.requireNonNull` ở constructor; `Optional` chỉ làm kiểu trả về | Lỗi lộ ra ở chỗ sinh ra, không ở chỗ dùng |
| Inject | Chỉ constructor | G4.03 mục 15 |
| Lombok | **Không dùng**. Constructor viết tay (các ví dụ dưới đây lược bỏ constructor cho gọn) | Code đọc được đúng như nó chạy; không có phép thuật sinh code |
| Thời gian | `Clock` ở application; `Instant now` truyền vào domain | Test điều khiển được thời gian |
| Collection trả ra | `List.copyOf(...)`, không trả collection nội bộ | G3.09 mục 4.5 |
| Validation | 3 lớp: **Request** (hình dạng, Bean Validation) → **Command** (bắt buộc, độ dài) → **Domain** (luật nghiệp vụ) | Mỗi lớp kiểm đúng loại lỗi của mình |
| Exception | Unchecked; nghiệp vụ dùng cây `sealed` của module; không `catch (Exception e)` để nuốt lỗi | Rollback đúng; `switch` không cần `default` |

### Hậu tố tên

| Hậu tố | Tầng | Ví dụ |
|---|---|---|
| (không hậu tố) | domain model | `Order`, `OrderItem`, `OrderId`, `Money` |
| (thì quá khứ) | domain event | `OrderPlaced`, `OrderCancelled` |
| `*Exception` | domain exception | `InvalidOrderTransitionException` |
| `*Policy`, `*Calculator` | domain service | `ShippingFeePolicy` |
| `*UseCase` | port in (ghi) | `PlaceOrderUseCase` |
| `*Query` | port in (đọc) | `FindOrdersQuery` |
| `*Repository` | port out (aggregate) | `OrderRepository` |
| `*Port` | port out (khác) | `StockReservationPort`, `OrderViewPort`, `PasswordHashingPort` |
| `*Command` | dữ liệu vào use case | `PlaceOrderCommand` |
| `*View` | dữ liệu ra của phía đọc | `OrderView` |
| `*Service` | cài đặt use case/query | `PlaceOrderService` |
| `*Controller`, `*Request`, `*Response` | adapter web | `OrderController` |
| `*JpaEntity`, `*JpaRepository` | adapter persistence | `OrderJpaEntity` |
| `*Adapter` | cài đặt port out | `OrderPersistenceAdapter`, `UserViewAdapter`, `CatalogStockAdapter`, `Argon2PasswordHashingAdapter` |
| `*Listener` | adapter sự kiện | `PaymentEventListener` |
| `*Api` | API công khai của module | `CatalogApi` |
| `*IntegrationEvent` | sự kiện ra khỏi context | `OrderPlacedIntegrationEvent` |

---

## 2. Domain (`domain/`)

### 2.1. Aggregate root

| Quy tắc | Vì sao |
|---|---|
| `public final class`, constructor `private` | Chỉ tạo qua factory; không ai `new` ra trạng thái sai |
| Hai factory: một cho đối tượng **mới**, tên theo nghiệp vụ (`Order.place`, `User.register`) hoặc `create` khi không có động từ nghiệp vụ (kiểm luật, ghi sự kiện); và `restore(...)` để **dựng lại từ lưu trữ** (không kiểm lại, không ghi sự kiện) | Tách "tạo mới" khỏi "đọc lên" |
| Không setter; method mang tên nghiệp vụ: `cancel()`, `changeStatus()` | Rich model (G3.09 mục 10.4) |
| Mỗi method công khai tự kiểm bất biến, để aggregate ở trạng thái đúng | Root không biết ai gọi (G3.09 mục 4.5) |
| Tham chiếu aggregate khác **bằng ID** | G3.09 mục 7.2 |
| Thời gian nhận qua tham số `Instant now` | Domain không gọi `Instant.now()` |
| Getter trả bản sao hoặc giá trị bất biến | Bên ngoài không sửa được trạng thái bên trong |
| `equals`/`hashCode` theo ID | Hai biến cùng ID là cùng một đối tượng nghiệp vụ |
| Có `Long version`: `null` khi chưa lưu lần nào | Adapter map sang `@Version` cho optimistic locking; `null` là cách Spring Data biết đối tượng mới (gọi `persist` chứ không `merge`) |

```java
public final class Order extends AggregateRoot<OrderEvent> {

  private final OrderId id;
  private final OrderCode code;
  private final UserId buyerId;
  private final List<OrderItem> items;
  private final ShippingAddress address;
  private final Money shippingFee;
  private final List<OrderStatusChange> history;
  private OrderStatus status;
  private final Long version;

  private Order(/* mọi field */) { /* gán, requireNonNull */ }

  public static Order place(OrderId id, OrderCode code, UserId buyerId, List<OrderItem> items,
                            ShippingAddress address, Money shippingFee, Instant now) {
    if (items.isEmpty()) throw new EmptyOrderException(buyerId);
    var order = new Order(id, code, buyerId, List.copyOf(items), address, shippingFee,
                          new ArrayList<>(), OrderStatus.PENDING, null);
    order.record(new OrderPlaced(id, buyerId, order.total(), now));
    return order;
  }

  public static Order restore(OrderId id, OrderCode code, UserId buyerId, List<OrderItem> items,
                              ShippingAddress address, Money shippingFee,
                              List<OrderStatusChange> history, OrderStatus status, long version) {
    return new Order(id, code, buyerId, items, address, shippingFee, new ArrayList<>(history), status, version);
  }

  public void changeStatus(OrderStatus target, UserId by, Instant now) {
    status.ensureCanTransitionTo(target);                     // ném InvalidOrderTransitionException
    history.add(new OrderStatusChange(status, target, by, now));
    var from = status;
    status = target;
    record(new OrderStatusChanged(id, from, target, now));
  }

  public void cancel(UserId by, Instant now) { changeStatus(OrderStatus.CANCELLED, by, now); }

  public Money total() {
    return items.stream().map(OrderItem::subtotal).reduce(Money.zeroVnd(), Money::plus).plus(shippingFee);
  }

  public OrderId id() { return id; }
  public OrderStatus status() { return status; }
  public List<OrderItem> items() { return List.copyOf(items); }
  public Long version() { return version; }

  @Override public boolean equals(Object o) { return o instanceof Order other && id.equals(other.id); }
  @Override public int hashCode() { return id.hashCode(); }
}
```

### 2.2. Entity con

- `public final class`, constructor **package-private**: chỉ aggregate root (cùng package) tạo được.
- Method thay đổi trạng thái là **package-private**; getter `public`.
- **Không** có repository riêng (G3.09 mục 10.1).

### 2.3. Value object

| Quy tắc | Ví dụ |
|---|---|
| `record`, bất biến | `public record Quantity(int value)` |
| Kiểm hợp lệ trong compact constructor | `if (value < 1) throw new InvalidQuantityException(value);` (giới hạn 1–10 của giỏ là luật của `Cart`, không phải của `Quantity`) |
| Có hành vi | `Money.plus`, `Money.times(Quantity)`, `OrderStatus.ensureCanTransitionTo` |
| ID là kiểu riêng, bọc `UUID` | `public record OrderId(UUID value)` |
| Factory tên rõ nghĩa | `Money.vnd(1_890_000)`, `OrderCode.of(LocalDate, int seq)` |

```java
public record Money(long amount, Currency currency) {
  private static final Currency VND = Currency.getInstance("VND");

  public Money {
    Objects.requireNonNull(currency);
    if (amount < 0) throw new NegativeMoneyException(amount);
  }

  public static Money vnd(long amount) { return new Money(amount, VND); }
  public static Money zeroVnd() { return vnd(0); }

  public Money plus(Money other) {
    requireSameCurrency(other);
    return new Money(Math.addExact(amount, other.amount), currency);
  }

  public Money times(Quantity quantity) {
    return new Money(Math.multiplyExact(amount, quantity.value()), currency);
  }
}
```

### 2.4. Enum có hành vi

```java
public enum OrderStatus {
  PENDING, CONFIRMED, SHIPPING, DELIVERED, CANCELLED;

  private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
      PENDING,   Set.of(CONFIRMED, CANCELLED),
      CONFIRMED, Set.of(SHIPPING, CANCELLED),
      SHIPPING,  Set.of(DELIVERED),
      DELIVERED, Set.of(),
      CANCELLED, Set.of());

  public boolean canTransitionTo(OrderStatus target) { return ALLOWED.get(this).contains(target); }

  public void ensureCanTransitionTo(OrderStatus target) {
    if (!canTransitionTo(target)) throw new InvalidOrderTransitionException(this, target);
  }
}
```

### 2.5. Domain event

- `record`, implements `sealed interface OrderEvent extends DomainEvent`.
- Tên là động từ thì quá khứ. Chỉ chứa ID, dữ liệu bên nghe cần, và `occurredAt`.
- Aggregate **ghi** (`record(...)`); adapter persistence **phát** sau khi lưu (G3.09 mục 9.3).
- Domain event dùng **bên trong** context. Muốn cho module khác nghe, application chuyển sang `*IntegrationEvent` ở gốc module: định dạng ổn định như một API.

### 2.6. Domain exception

- Mỗi module một cây: `public abstract sealed class <Module>Exception extends DomainException permits ...`, đặt tên theo **module** như handler của nó: `CatalogException` ↔ `CatalogExceptionHandler`, `UsersException` ↔ `UsersExceptionHandler`, `OrdersException` ↔ `OrdersExceptionHandler`.
- Lớp con `final`, tên mô tả điều sai, mang dữ liệu để báo lỗi rõ (`from`, `to`, `sku`).
- `message` viết cho **người đọc log**; câu hiển thị cho người dùng do adapter web quyết định.
- Không có HTTP status, không có mã lỗi giao diện.

### 2.7. Domain service

- Chỉ dùng khi luật **không thuộc tự nhiên về entity nào** (G3.09 mục 10.3).
- `public final class`, không trạng thái, không I/O, không Spring. Application tạo nó bằng `new` hoặc nhận qua `@Bean` trong `config`.

```java
public final class ShippingFeePolicy {
  private static final Money FLAT_FEE = Money.vnd(30_000);
  private static final Money FREE_THRESHOLD = Money.vnd(1_000_000);

  public Money feeFor(Money subtotal) {
    return subtotal.isAtLeast(FREE_THRESHOLD) ? Money.zeroVnd() : FLAT_FEE;
  }
}
```

---

## 3. Application (`application/`)

### 3.1. Port in

- **Một interface cho mỗi use case.** Ghi: `<Động từ><Danh từ>UseCase`; đọc: `Find<Danh từ số nhiều>Query` (`FindProductsQuery`, `FindUsersQuery`), mỗi cách tìm một method (`byId`, `bySlug`, `search`).
- Ghi: một method, nhận **command**, trả ID hoặc `void`. Cần dữ liệu vừa ghi thì controller đọc lại qua `*Query` bằng ID đó. Không trả domain model ra ngoài.
- Đọc: trả **view**. Tìm một đối tượng không có thì ném `*NotFoundException` của module (`ProductNotFoundException`, `UserNotFoundException`), không trả `Optional`.
- **Ngoại lệ có chủ đích:** use case mà kết quả thất bại vẫn phải được commit trả một `sealed interface` kết quả thay vì ném exception, vì exception làm rollback. Ví dụ duy nhất hiện có: `LogInUseCase` trả `Success`, `InvalidCredentials` hoặc `Locked`, để lần đăng nhập sai được ghi lại (ADR-0004). Controller `switch` trên kết quả rồi mới ném exception.

```java
public interface PlaceOrderUseCase {
  OrderId placeOrder(PlaceOrderCommand command);
}

public interface FindOrdersQuery {
  OrderView byId(UserId requester, OrderId id);
  Page<OrderSummaryView> mine(UserId requester, PageRequest page);   // Page, PageRequest: record trong shared.application
}
```

### 3.2. Command

- `record`, **tự kiểm hợp lệ** (self-validating): bắt buộc, độ dài, định dạng. Không kiểm luật nghiệp vụ (đó là việc của domain).
- Dùng kiểu domain (`UserId`, `AddressId`) thay vì kiểu nguyên thủy.

```java
public record PlaceOrderCommand(UserId buyerId, AddressId addressId, IdempotencyKey idempotencyKey, String note) {
  public PlaceOrderCommand {
    Objects.requireNonNull(buyerId);
    Objects.requireNonNull(addressId);
    Objects.requireNonNull(idempotencyKey);
    if (note != null && note.length() > 500) throw new IllegalArgumentException("note dài hơn 500 ký tự");
  }
}
```

### 3.3. Dữ liệu vào phía đọc (`application/query/`)

- Bộ lọc là `record` riêng (`ProductFilter`), sắp xếp là `enum` riêng (`ProductSort`), mỗi kiểu một file. Phân trang dùng `PageRequest` chung của `shared.application`, không nhét vào bộ lọc.
- Trường `null` nghĩa là không lọc. Bộ lọc tự kiểm điều kiện mâu thuẫn (`minPrice > maxPrice`) như command.
- Port in đọc nhận ba thứ tách bạch: `search(ProductFilter filter, ProductSort sort, PageRequest page)`.

### 3.4. Port out

- Interface, đặt tên theo **khả năng cần có**, bằng ngôn ngữ của module này: `StockReservationPort.reserve(List<CartLine>)`, không phải `CatalogPort.decreaseVariantStock(...)`.
- Kiểu dữ liệu là của module này, không dùng DTO của module khác.
- `*Repository`: một cho mỗi aggregate root, hình dung như một collection.

```java
public interface OrderRepository {
  OrderId nextIdentity();
  OrderCode nextCode(LocalDate date);
  Optional<Order> findById(OrderId id);
  Optional<Order> findByIdempotencyKey(UserId buyerId, IdempotencyKey key);
  void save(Order order);
}
```

### 3.5. Service (cài đặt use case)

Mỗi service theo đúng khuôn **tải → gọi domain → lưu**. Không có `if` nghiệp vụ; nếu thấy mình viết `if (order.status() == ...)`, luật đó thuộc về aggregate.

| Quy tắc | Vì sao |
|---|---|
| Class **package-private**, `implements` port in | Adapter chỉ thấy interface; không gọi vòng được |
| `@UseCase` (ghi) hoặc `@ReadOnlyUseCase` (đọc) | Ranh giới transaction là một use case; Spring chỉ chạm application qua hai annotation này |
| Chỉ phụ thuộc port out, domain service, `Clock` | Test bằng fake, không cần Spring |
| Một use case sửa một aggregate; ngoại lệ phải ghi trong ADR | G3.09 mục 4.3 luật 4 |

```java
@UseCase
class PlaceOrderService implements PlaceOrderUseCase {

  private final OrderRepository orders;
  private final CartPort cart;
  private final StockReservationPort stock;
  private final AddressPort addresses;
  private final ShippingFeePolicy shippingFeePolicy;
  private final Clock clock;

  private static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");

  @Override
  public OrderId placeOrder(PlaceOrderCommand cmd) {
    var existing = orders.findByIdempotencyKey(cmd.buyerId(), cmd.idempotencyKey());
    if (existing.isPresent()) return existing.get().id();

    var now = clock.instant();
    var lines = cart.itemsOf(cmd.buyerId());
    stock.reserve(lines);

    var items = lines.stream().map(PlaceOrderService::toOrderItem).toList();   // domain không biết CartLine
    var subtotal = items.stream().map(OrderItem::subtotal).reduce(Money.zeroVnd(), Money::plus);
    var order = Order.place(orders.nextIdentity(), orders.nextCode(LocalDate.ofInstant(now, VN)),
        cmd.buyerId(), items, addresses.get(cmd.buyerId(), cmd.addressId()),
        shippingFeePolicy.feeFor(subtotal), now);

    orders.save(order);
    cart.clear(cmd.buyerId());
    return order.id();
  }

  private static OrderItem toOrderItem(CartLine line) {
    return OrderItem.of(line.variantId(), line.sku(), line.productName(), line.size(), line.color(),
                        Money.vnd(line.unitPriceVnd()), new Quantity(line.quantity()));
  }
}
```

### 3.6. View

- `record` phẳng, chỉ dữ liệu, dùng kiểu đơn giản (`String`, `long`, `Instant`).
- Phía đọc **không** dựng aggregate: `OrderViewPort` query thẳng ra view (CQRS mức nhẹ, G9.05 mục 5).

---

## 4. Adapter vào (`adapter/in/`)

### 4.1. Controller

| Quy tắc | Vì sao |
|---|---|
| Package-private | Không ai ngoài Spring gọi |
| Chỉ inject **port in** | Không biết service, repository |
| Mỗi method: `request.toCommand()` → gọi use case → `Response.from(view)` | Mỏng, chỉ dịch HTTP ↔ application |
| Không `try/catch` | Lỗi đi tới `*ExceptionHandler` |
| URL, status code theo [api.md](api.md) | Hợp đồng |

```java
@RestController
@RequestMapping("/api/v1/orders")
class OrderController {

  private final PlaceOrderUseCase placeOrder;
  private final FindOrdersQuery findOrders;

  @PostMapping
  ResponseEntity<OrderResponse> place(@Valid @RequestBody PlaceOrderRequest request,
                                      @RequestHeader("Idempotency-Key") UUID idempotencyKey,
                                      @AuthenticationPrincipal AuthenticatedUser user) {
    var orderId = placeOrder.placeOrder(request.toCommand(user.id(), idempotencyKey));
    var view = findOrders.byId(user.id(), orderId);
    return ResponseEntity.created(URI.create("/api/v1/orders/" + view.code()))
                         .body(OrderResponse.from(view));
  }
}
```

### 4.2. Request và Response

- `record`. Request có Bean Validation (`@NotNull`, `@Size`, `@Positive`) và `toCommand(...)`.
- Response có `static from(View)`; tiền dạng `{amount: "1890000", currency: "VND"}`, thời gian ISO-8601 UTC (G4.01 mục 7.2).
- Không bao giờ chứa domain model hay JPA entity.

### 4.3. Exception handler của module

Xem [architecture.md](architecture.md) mục 5.1. `@RestControllerAdvice(basePackageClasses = ...)`, `switch` trên cây `sealed`.

### 4.4. Listener sự kiện (bản 2)

- `@ApplicationModuleListener`: chạy sau commit, trong transaction riêng, được Spring Modulith thử lại khi lỗi.
- Chỉ dịch sự kiện thành command rồi gọi **port in**.
- **Idempotent**: cùng một sự kiện có thể tới hai lần (G4.11 mục 6).

---

## 5. Adapter ra (`adapter/out/`)

### 5.1. Persistence

| File | Quy tắc |
|---|---|
| `OrderJpaEntity` | Package-private; `@Entity`, `@Table`; có `@Version`; **không có logic**; quan hệ chỉ trong ranh giới aggregate; getter/setter (Lombok được phép) |
| `OrderJpaRepository` | Package-private `interface extends JpaRepository<OrderJpaEntity, UUID>` |
| `OrderPersistenceMapper` | Package-private; `toDomain` dùng `Order.restore(...)`; `toEntity` ngược lại. Viết tay (dễ đọc, dễ debug) hoặc MapStruct |
| `OrderPersistenceAdapter` | `implements OrderRepository`; sau `save` thì lấy sự kiện ra và phát |
| `OrderViewAdapter` | `implements OrderViewPort`; JPQL projection hoặc `JdbcClient`, trả thẳng view |

```java
@Component
class OrderPersistenceAdapter implements OrderRepository {

  private final OrderJpaRepository jpa;
  private final OrderPersistenceMapper mapper;
  private final ApplicationEventPublisher events;

  @Override public OrderId nextIdentity() { return new OrderId(UUID.randomUUID()); }

  @Override public Optional<Order> findById(OrderId id) {
    return jpa.findById(id.value()).map(mapper::toDomain);
  }

  @Override public void save(Order order) {
    jpa.save(mapper.toEntity(order));
    order.pullEvents().forEach(events::publishEvent);
  }
}
```

### 5.2. Anti-corruption layer tới module khác

- Gọi **API công khai** của module kia (`catalog.CatalogApi`), không bao giờ gọi package con của nó.
- Dịch kiểu dữ liệu và lỗi của module kia sang kiểu và lỗi của module này.
- Ngày tách module kia thành service riêng, chỉ phải sửa file này.

```java
@Component
class CatalogStockAdapter implements StockReservationPort {

  private final CatalogApi catalog;

  @Override
  public void reserve(List<CartLine> lines) {
    var result = catalog.reserveStock(lines.stream()
        .map(l -> new CatalogApi.StockRequest(l.variantId().value(), l.quantity().value()))
        .toList());
    if (!result.success()) {
      throw new OutOfStockException(result.shortages().stream().map(CatalogApi.Shortage::sku).toList());
    }
  }
}
```

---

## 6. API công khai của module (`<module>/*Api.java`)

- Interface ở **gốc module**; cài đặt là một class package-private trong `application/service` (implements cả `*Api`).
- Chỉ nhận và trả **record riêng của API** (lồng trong interface), không lộ domain model.
- Chỉ tạo khi có module khác cần gọi (YAGNI).

```java
public interface CatalogApi {
  ReservationResult reserveStock(List<StockRequest> requests);
  void releaseStock(List<StockRequest> requests);
  List<VariantSnapshot> findVariants(Collection<UUID> variantIds);

  record StockRequest(UUID variantId, int quantity) {}
  record ReservationResult(boolean success, List<Shortage> shortages) {}
  record Shortage(String sku, int available, int requested) {}
  record VariantSnapshot(UUID id, String sku, String productName, String size, String color, long priceVnd) {}
}
```

---

## 7. Test theo tầng

| Tầng | Cách test | Quy ước |
|---|---|---|
| `domain` | JUnit thuần, **không mock**; `@ParameterizedTest` cho bảng chuyển trạng thái | `OrderTest`, đặt cùng package |
| `application.service` | **Fake** in-memory cho port out (`InMemoryOrderRepository`), `Clock.fixed`; không Spring | Fake nhiều test dùng đặt ở `src/test/.../<module>/application/`; fake chỉ một test dùng thì lồng trong test đó |
| `adapter.in.web` | `@WebMvcTest(OrderController.class)`, port in là `@MockitoBean` | Kiểm status, JSON, Problem Details |
| `adapter.out.persistence` | `@DataJpaTest` + Testcontainers, mỗi adapter một IT | Round-trip: `save` rồi `findById` ra aggregate bằng nhau; view adapter thì chèn dữ liệu bằng SQL rồi đọc |
| Module | `@ApplicationModuleTest` | Khởi động riêng một module |
| Bảo mật | `@SpringBootTest` + MockMvc qua **chuỗi filter thật**, session trong PostgreSQL thật | Cookie, CSRF, session fixation, ma trận quyền: `@WebMvcTest` không kiểm được (`AuthApiIT`, `AuthorizationMatrixIT`) |
| Toàn app | `@SpringBootTest` + Testcontainers, rất ít | NFR-01 (đồng thời), idempotency |
| Kiến trúc | `HexagonalArchitectureTests`, `ModularityTests` | Chạy trong `./mvnw test` |

Tên test là một câu mô tả hành vi, có ID yêu cầu khi liên quan:

```java
@Test
@DisplayName("US-08: đơn DELIVERED không chuyển về PENDING")
void delivered_order_cannot_go_back_to_pending() {
  var order = anOrder().withStatus(DELIVERED).build();

  assertThatThrownBy(() -> order.changeStatus(PENDING, ADMIN, NOW))
      .isInstanceOf(InvalidOrderTransitionException.class);
  assertThat(order.status()).isEqualTo(DELIVERED);
}
```

---

## 8. Checklist khi thêm một use case

1. Thuật ngữ mới đã có trong [glossary.md](glossary.md).
2. Luật mới nằm trong aggregate, value object hoặc domain service; có test Java thuần.
3. Port in (`*UseCase` hoặc `*Query`) + command hoặc view.
4. Service package-private, `@UseCase`, theo khuôn tải → gọi domain → lưu; test với fake.
5. Port out mới (nếu có) + adapter + integration test.
6. Controller + request/response + `@WebMvcTest`; cập nhật [api.md](api.md).
7. Lỗi mới được thêm vào cây `sealed` và ánh xạ trong `*ExceptionHandler` (trình biên dịch sẽ nhắc).
8. `./mvnw verify` xanh, gồm `HexagonalArchitectureTests` và `ModularityTests`.

---

# Phần B: Frontend

## 9. Quy ước chung

| Chủ đề | Quy ước | Vì sao |
|---|---|---|
| TypeScript | `strict: true`, `noUncheckedIndexedAccess: true`; cấm `any` (ESLint), dùng `unknown` rồi thu hẹp | Lỗi bắt lúc build |
| Tên file | `kebab-case.ts(x)`: `cart-line.tsx`, `get-cart.ts` | Không lỗi hoa thường giữa Windows và Linux CI |
| Tên trong code | Component `PascalCase`; hook `useXxx`; hằng `UPPER_SNAKE`; kiểu `PascalCase`, không tiền tố `I` | Quy ước phổ biến của React |
| Export | **Named export**; `default export` chỉ cho file Next.js bắt buộc (`page`, `layout`, `error`...) | Đổi tên an toàn, tìm kiếm dễ |
| Import | Alias `@/` từ `src/`; không `../../..` qua ranh giới feature | Luật phụ thuộc đọc được |
| Server/Client | Mặc định Server Component; chỉ thêm `'use client'` ở **lá** cần tương tác | Ít JavaScript gửi xuống trình duyệt |
| Ngôn ngữ chung | Tên trong code khớp [glossary.md](glossary.md): `variant`, `sku`, `orderCode`, không `item`/`product` mơ hồ | Một ngôn ngữ cho cả hai phía |
| Tiền | Nhận `{amount: string, currency}`, **không** đổi sang `number` để tính; chỉ format để hiển thị | Frontend không tính tiền, tránh sai số |
| Thời gian | Nhận ISO-8601 UTC, hiển thị theo `Asia/Ho_Chi_Minh` qua `format.ts` | Một chỗ định dạng |
| Văn bản hiển thị | Tiếng Việt, gom ở component hoặc `lib/problem-messages.ts`; chưa làm i18n (YAGNI) | |
| Format, lint | Prettier, ESLint (`next/core-web-vitals`, `typescript-eslint`, `boundaries`) | CI chặn |

### Hậu tố và tên file

| Loại | Tên file | Ví dụ export |
|---|---|---|
| Gọi API + query | `get-<thing>.ts` | `getCart()`, `cartQueryOptions()`, `useCart()` |
| Gọi API ghi | `<verb>-<thing>.ts` | `setItemQuantity()`, `useSetItemQuantity()` |
| Query key | `api/keys.ts` | `cartKeys.all`, `cartKeys.detail()` |
| Schema Zod | `<thing>.schema.ts` | `quantitySchema`, `type QuantityInput` |
| Store Zustand | `<thing>.store.ts` | `useGuestCartStore` |
| Hàm thuần | `lib/<verb>-<thing>.ts` | `mergeGuestCart()` |
| Component | `<thing>.tsx` | `CartLine` |
| Test | cạnh file: `<file>.test.ts(x)` | `merge-guest-cart.test.ts` |

## 10. Trang (`app/`)

- `page.tsx` **mỏng**: đọc `params`/`searchParams`, gọi hàm fetch của feature (nếu là Server Component), trả về component của feature. Không có logic, không gọi `fetch` trực tiếp.
- `layout.tsx` của nhóm route lo khung chung và bảo vệ (`RequireAuth`).
- Mỗi trang có `generateMetadata` khi cần SEO (trang sản phẩm).

```tsx
// app/page.tsx: trang chỉ ghép, feature lo dữ liệu, loading và lỗi
import { CategorySection } from "@/features/catalog";

export default function HomePage() {
  return (
    <main>
      <h1>Stridely</h1>
      <CategorySection />
    </main>
  );
}

// features/catalog/components/category-section.tsx
export function CategorySection() {
  return (
    <CategoryMenuErrorBoundary>          {/* catchError: lỗi báo tại chỗ, có retry() */}
      <Suspense fallback={<p>Đang tải danh mục...</p>}>
        <CategoryMenu />                 {/* async Server Component: await getCategories() */}
      </Suspense>
    </CategoryMenuErrorBoundary>
  );
}
```

- Dữ liệu lấy lúc có request phải nằm trong `<Suspense>` (Next.js 16, Cache Components). Muốn cache thì dùng `'use cache'` + `cacheLife(...)` trong hàm fetch, không dùng `export const revalidate`.
- Không `try/catch` quanh `await` trong Server Component hay quanh JSX: lỗi đi tới error boundary (`catchError` từ `next/error`, hoặc `error.tsx`). `try/catch` sẽ nuốt tín hiệu nội bộ của Next.js lúc prerender.
- `error.tsx` nhận `retry()` (lấy lại dữ liệu rồi render lại); `reset()` chỉ dùng khi có lý do riêng.

## 11. Feature (`features/<x>/`)

### 11.1. `index.ts`: API công khai

Chỉ export những gì nơi khác cần. Không `export *`.

```ts
// features/cart/index.ts
export { AddToCartButton } from './components/add-to-cart-button';
export { CartView } from './components/cart-view';
export { MiniCartBadge } from './components/mini-cart-badge';
export { useMergeGuestCartOnLogin } from './hooks/use-merge-guest-cart-on-login';
```

### 11.2. `api/`: gọi backend

- Mỗi endpoint một file: hàm fetch thuần + `queryOptions` (đọc) hoặc hook mutation (ghi).
- **Chỉ ở đây** được dùng kiểu sinh từ OpenAPI; ánh xạ sang kiểu giao diện trước khi trả ra.
- Query key gom ở `api/keys.ts`.

```ts
// features/cart/api/keys.ts
export const cartKeys = {
  all: ['cart'] as const,
};

// features/cart/api/get-cart.ts
import { queryOptions, useQuery } from '@tanstack/react-query';
import { browserApiClient } from '@/lib/browser-api-client';
import type { components } from '@/types/api';
import type { Cart } from '../types';
import { cartKeys } from './keys';

type CartResponse = components['schemas']['CartResponse'];

export async function getCart(): Promise<Cart> {
  return toCart(await browserApiClient.get<CartResponse>('/cart'));
}

export const cartQueryOptions = () => queryOptions({ queryKey: cartKeys.all, queryFn: getCart });

export const useServerCart = (enabled: boolean) => useQuery({ ...cartQueryOptions(), enabled });

function toCart(r: CartResponse): Cart {
  return {
    lines: r.items.map((i) => ({
      variantId: i.variantId, sku: i.sku, name: i.productName, size: i.size, color: i.color,
      unitPrice: i.unitPrice, quantity: i.quantity, inStock: i.inStock,
    })),
    subtotal: r.subtotal,
  };
}

// features/cart/api/set-item-quantity.ts
export function useSetItemQuantity() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ variantId, quantity }: { variantId: string; quantity: number }) =>
      browserApiClient.put<CartResponse>(`/cart/items/${variantId}`, { quantity }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: cartKeys.all }),
  });
}
```

### 11.3. `components/`

| Quy tắc | Vì sao |
|---|---|
| Nhận dữ liệu qua props có kiểu giao diện, không nhận kiểu API | API đổi tên trường không lan ra giao diện |
| Component trình bày không gọi API; component "nối dây" (`CartView`) gọi hook rồi truyền props | Dễ test, dễ tái dùng |
| Mỗi file một component chính; component phụ nhỏ được để cùng file | Dễ tìm |
| Không tính tiền, không quyết định còn hàng; chỉ hiển thị `inStock`, `subtotal` server trả | Backend là nguồn sự thật |
| Truy cập được: dùng phần tử ngữ nghĩa, `label` cho input, focus nhìn thấy được | Testing Library tìm theo role, cũng là test truy cập |

Component mà trang dùng đặt tên `<Thing>Section` (`ProductListSection`, `ProductDetailSection`) khi nó tự lo `<Suspense>` và error boundary; phần lấy dữ liệu bên trong là `<Thing>Content`. Form là `<Thing>Form`. Nhờ vậy trang chỉ ghép, không biết feature lấy dữ liệu thế nào.

**Giao diện dùng chung** (`components/ui/`, `components/layout/`): mọi trang và feature dùng các component này thay vì tự viết class Tailwind, để cả site cùng màu, cùng cỡ, cùng trạng thái lỗi.

| Cần | Dùng | Không viết |
|---|---|---|
| Khung trang, tiêu đề | `<Page title width>` | `<main>`, `<h1>` tự đặt class |
| Nút | `<Button variant size>` (`primary`, `link`) | `<button className=...>` |
| Ô nhập trong form | `<TextField label hint error>` | `<label>` + `<input>` + `<p>` lỗi tự ghép |
| Ô nhập, ô chọn đơn lẻ | `<Input>`, `<Select>` | `<select className=...>` |
| Lỗi chung của form | `<FormError>` | |
| Đang tải, lỗi một phần trang | `<Loading label>`, `<SectionErrorBoundary message>` | `<p className="text-sm text-neutral-500">Đang tải...` |

ESLint chặn `<button>`, `<select>`, `<main>` ngoài `components/ui` và `components/layout` (`no-restricted-syntax`). Màu chính là `neutral-900`, lỗi là `red-600`; thêm biến thể mới thì thêm vào component, không thêm class lẻ ở nơi dùng.

### 11.4. `schemas/`: Zod

- Một schema cho mỗi form, suy ra kiểu bằng `z.infer`. Luật dùng chung giữa các form (email, độ dài mật khẩu) để ở một file `<thing>.schema.ts` riêng (`credentials.schema.ts`), không import chéo giữa hai schema form.
- Giới hạn **chép từ** luật backend để báo lỗi sớm (số lượng 1–10, mật khẩu ≥ 8 ký tự); backend vẫn kiểm lại.

```ts
export const quantitySchema = z.object({ quantity: z.number().int().min(1).max(10) });
export type QuantityInput = z.infer<typeof quantitySchema>;
```

### 11.5. `stores/`: Zustand

- Chỉ cho trạng thái **không đến từ server**: giỏ tạm của khách, trạng thái giao diện. Người đang đăng nhập là dữ liệu server (`GET /me`), nằm trong TanStack Query.
- `persist` chỉ được dùng cho giỏ tạm. **Không bao giờ** persist token ([ADR-0003](adr/0003-server-side-session.md)).
- Đọc bằng selector (`useGuestCartStore((s) => s.lines)`) để tránh render lại thừa.

### 11.6. `lib/`: hàm thuần

Logic không cần React (gộp giỏ, đọc bộ lọc từ URL) để ở đây, test bằng Vitest không cần render.

## 12. Form

```tsx
export function QuantityForm({ variantId, defaultQuantity }: Props) {
  const form = useForm<QuantityInput>({ resolver: zodResolver(quantitySchema), defaultValues: { quantity: defaultQuantity } });
  const setQuantity = useSetItemQuantity();

  const onSubmit = form.handleSubmit((values) =>
    setQuantity.mutate({ variantId, ...values }, { onError: (e) => applyProblemToForm(e, form.setError) }));

  return (/* <form onSubmit={onSubmit}> ... */);
}
```

- `applyProblemToForm` (trong `lib/`) đọc `ApiError`: `422` → `form.setError(field, message)` theo `errors[]`; lỗi khác → `form.setError('root', ...)`.
- Nút submit bị vô hiệu khi đang gửi. Nút "Đặt hàng" sinh `Idempotency-Key` **một lần** khi mở trang checkout và giữ nguyên khi gửi lại ([api.md](api.md) mục 1.4).

## 13. Gọi API và lỗi (`lib/server-api-client.ts`, `lib/browser-api-client.ts`)

Hai client theo hai đường gọi API ([architecture.md](architecture.md) mục 2):

| Client | Chạy ở | Dùng cho | Khác biệt |
|---|---|---|---|
| `serverApiClient` (`server-api-client.ts`, `server-only`) | Server Next.js | Dữ liệu công khai (catalog) | URL nội bộ `STRIDELY_API_URL`, không cookie |
| `browserApiClient` (`browser-api-client.ts`) | Trình duyệt | Dữ liệu riêng, đăng nhập | Đường dẫn tương đối `/api/...` qua Nginx (cùng origin, ADR-0005), cookie session, CSRF |

- Không gọi `fetch` thẳng ngoài `lib/` (ESLint `no-restricted-globals`).
- `browserApiClient`:
  - gọi đường dẫn tương đối, cùng origin nên trình duyệt tự kèm cookie session;
  - request ghi đọc cookie `XSRF-TOKEN` rồi gửi lại qua header `X-XSRF-TOKEN`;
  - gặp `403 csrf-token-invalid` thì gửi lại **một** lần (response đó đã kèm cookie token mới);
  - response lỗi → ném `ApiError` mang Problem Details đã parse và `retryAfterSeconds` từ header `Retry-After`.
- `401` ở `GET /me` nghĩa là khách (`useMe()` trả `null`). Xử lý `401` chung (xóa `me`, chuyển tới `/login?next=`) thêm khi có trang cần đăng nhập (US-04).
- Code xử lý lỗi rẽ nhánh theo slug của `problem.type`, **không** theo `title` hay `detail`. Câu hiển thị cho từng slug nằm ở `lib/problem-messages.ts`.

```ts
export class ApiError extends Error {
  get slug() { /* https://stridely.dev/problems/out-of-stock → out-of-stock */ }
  is(type: string) { return this.slug === type; }
}

// dùng
if (error instanceof ApiError && error.is('out-of-stock')) { /* ... */ }
```

## 14. Bảo mật phía trình duyệt

| Quy tắc | Lesson |
|---|---|
| Không lưu thông tin đăng nhập ở `localStorage`; cookie session là `HttpOnly`, JavaScript chỉ đọc cookie `XSRF-TOKEN` | G8.02 mục 4.2, 5.6, ADR-0003 |
| Không `dangerouslySetInnerHTML` với dữ liệu người dùng hoặc từ API | G8.01 mục 6.4 |
| CSP, `X-Content-Type-Options`, `Referrer-Policy` đặt trong `next.config.ts` | G8.01 mục 6.4, 13 |
| Biến `NEXT_PUBLIC_*` là **công khai**; không đặt secret vào đó; `lib/server-env.ts` kiểm bằng Zod | G8.04 |
| Ẩn nút admin chỉ là giao diện; quyền do backend kiểm | G8.03 |
| Ảnh sản phẩm qua `next/image` với `remotePatterns` giới hạn domain | G8.01 |

## 15. Test

| Loại | Quy ước |
|---|---|
| Hàm thuần, schema | Vitest, file `.test.ts` cạnh code |
| Component | Testing Library: tìm theo **role** và text người dùng thấy (`getByRole('button', { name: 'Thêm vào giỏ' })`), không theo class hay test id trừ khi bắt buộc |
| Mock API | **MSW** ở `test/msw/handlers.ts`; không mock client API hay hook |
| E2E | Playwright ở `e2e/`, chạy với backend thật; mỗi test tự tạo dữ liệu qua API |

Tên test mô tả hành vi, có ID yêu cầu khi liên quan:

```ts
it('US-04: báo hết hàng và giữ số lượng cũ khi server trả 409 out-of-stock', async () => {
  server.use(http.put('*/cart/items/:id', () => problem(409, 'out-of-stock')));
  render(<CartView />);

  await user.click(await screen.findByRole('button', { name: 'Tăng số lượng' }));

  expect(await screen.findByText('Size này vừa hết hàng')).toBeVisible();
  expect(screen.getByRole('spinbutton', { name: 'Số lượng' })).toHaveValue(1);
});
```

## 16. Checklist khi thêm một màn hình

1. Endpoint đã có trong [api.md](api.md); chạy `npm run gen:api`.
2. Hàm fetch/hook trong `features/<x>/api/`, ánh xạ sang kiểu giao diện.
3. Component trình bày + component nối dây; trang trong `app/` chỉ ghép.
4. Form có schema Zod; lỗi `422` hiện đúng ô; các `problem.type` có thể xảy ra đều có thông báo.
5. Trạng thái loading, rỗng, lỗi đều có giao diện.
6. Test component với MSW; hành trình chính có E2E.
7. `npm run lint && npm run typecheck && npm test` xanh (gồm luật `boundaries`).
