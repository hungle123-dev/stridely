# ERD: Stridely (bản 1)

| | |
|---|---|
| Trạng thái | Bản nháp |
| Ngày | 2026-12-10 |
| Liên quan | [PRD](prd.md) · [architecture.md](architecture.md) mục 4.1–4.2 (bounded context, aggregate) · [glossary.md](glossary.md) |

Bảng được nhóm theo **bounded context** (module) sở hữu nó. Mỗi aggregate root ứng với một bảng gốc, entity con nằm ở bảng con của cùng module.

## Sơ đồ

Nét liền: khóa ngoại thật, **trong cùng module**. Nét đứt: chỉ lưu ID, **không có khóa ngoại** vì khác module (quyết định 2).

```mermaid
erDiagram
    %% ── users ──
    users ||--o{ addresses : "có"

    %% ── catalog ──
    categories ||--o{ categories : "cha của"
    categories ||--o{ products : "chứa"
    products ||--o{ product_images : "có"
    products ||--o{ product_variants : "có"
    product_variants ||--|| stock_items : "tồn kho"

    %% ── cart ──
    carts ||--o{ cart_items : "gồm"

    %% ── orders ──
    orders ||--o{ order_items : "gồm"
    orders ||--o{ order_status_history : "ghi lại"

    %% ── tham chiếu chéo module: chỉ ID ──
    users ||..o| carts : "user_id"
    users ||..o{ orders : "user_id"
    product_variants ||..o{ cart_items : "variant_id"
    product_variants ||..o{ order_items : "variant_id"

    users {
        uuid id PK
        varchar email UK "chữ thường"
        varchar password_hash "Argon2id"
        varchar full_name
        varchar role "CUSTOMER | ADMIN"
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    addresses {
        bigint id PK
        uuid user_id FK
        varchar receiver_name
        varchar phone
        varchar line
        varchar ward
        varchar district
        varchar province
        boolean is_default
    }
    login_attempts {
        varchar email PK "chữ thường, kể cả email chưa có tài khoản"
        varchar client_ip PK
        int failures
        timestamptz window_started_at
        timestamptz locked_until "null = không khóa"
    }
    categories {
        uuid id PK
        uuid parent_id FK "null = danh mục gốc"
        varchar name
        varchar slug UK
        bigint version
    }
    products {
        uuid id PK
        uuid category_id FK
        varchar name
        varchar slug UK
        text description
        varchar gender "MEN | WOMEN | UNISEX | KIDS"
        varchar status "DRAFT | ACTIVE | HIDDEN"
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    product_images {
        bigint id PK
        uuid product_id FK
        varchar url
        varchar color "ảnh theo màu, có thể null"
        int sort_order
    }
    product_variants {
        uuid id PK "VariantId: module khác tham chiếu"
        uuid product_id FK
        varchar sku UK
        varchar size "40..46 hoặc S..XXL"
        varchar color
        bigint price "VND, CHECK > 0"
    }
    stock_items {
        uuid variant_id PK,FK "aggregate StockItem"
        int on_hand "CHECK on_hand >= 0"
        bigint version "optimistic locking"
        timestamptz updated_at
    }
    carts {
        uuid user_id PK "không FK: khác module"
        timestamptz updated_at
    }
    cart_items {
        uuid user_id PK,FK
        uuid variant_id PK "không FK: khác module"
        int quantity "CHECK 1..10"
        timestamptz added_at
    }
    orders {
        uuid id PK
        varchar code UK "STR-20261210-0001"
        uuid user_id "không FK: khác module"
        uuid idempotency_key "UNIQUE (user_id, idempotency_key)"
        varchar status "PENDING | CONFIRMED | SHIPPING | DELIVERED | CANCELLED"
        bigint subtotal
        bigint shipping_fee
        bigint total
        varchar ship_receiver_name "bản chụp lúc đặt"
        varchar ship_phone
        varchar ship_address
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    order_items {
        bigint id PK
        uuid order_id FK
        uuid variant_id "không FK: khác module"
        varchar product_name "bản chụp lúc đặt"
        varchar sku
        varchar size
        varchar color
        bigint unit_price "giá lúc đặt"
        int quantity
    }
    order_status_history {
        bigint id PK
        uuid order_id FK
        varchar from_status
        varchar to_status
        uuid changed_by "không FK: khác module"
        timestamptz changed_at
    }
```

## Bảng theo module và aggregate

| Module | Aggregate root → bảng gốc | Entity con → bảng con |
|---|---|---|
| `users` | `User` → `users` | `Address` → `addresses` |
| `users` | `LoginAttempts` → `login_attempts` (một dòng cho mỗi cặp email, IP) | — |
| `catalog` | `Category` → `categories` | — |
| `catalog` | `Product` → `products` | `ProductVariant` → `product_variants`, `ProductImage` → `product_images` |
| `catalog` | `StockItem` → `stock_items` | — |
| `cart` | `Cart` → `carts` | `CartItem` → `cart_items` |
| `orders` | `Order` → `orders` | `OrderItem` → `order_items`, `OrderStatusChange` → `order_status_history` |

Chỉ module sở hữu mới được đọc ghi bảng của mình. Module khác lấy dữ liệu qua API công khai (`CatalogApi`...).

## Các quyết định thiết kế đáng chú ý

1. **ID của aggregate root và của biến thể là UUID v7; entity con nội bộ dùng `bigint` tự tăng.**
   - **Ai sinh:** tầng application, trước khi lưu, qua `repository.nextIdentity()`. Nhờ vậy aggregate có ID ngay từ lúc được tạo và ghi được domain event mang ID. Port là của application; cách sinh (thuật toán v7) nằm ở adapter persistence, dùng một bộ sinh v7 trong `shared` vì JDK chưa có sẵn. Bộ sinh này viết khi có use case ghi đầu tiên (US-03), không viết trước.
   - **Vì sao v7, không phải v4:** v4 hoàn toàn ngẫu nhiên, nên mỗi lần insert rơi vào một chỗ bất kỳ trong B-tree của khóa chính. Hệ quả là page split liên tục, index phình (các page chỉ đầy một nửa), và page cần ghi hiếm khi còn trong bộ nhớ đệm. v7 có 48 bit đầu là thời gian (mili giây), nên ID mới luôn nằm cuối index giống `bigint` tự tăng.
   - **Vẫn giữ ưu điểm của UUID:** sinh được ở ứng dụng mà không cần hỏi database, và không lộ số lượng bản ghi như ID tăng dần.
   - **Giá phải trả:** v7 lộ thời điểm tạo, chính xác tới mili giây. Chấp nhận được, vì ID công khai của sản phẩm là `slug` và của đơn hàng là `code`; chỉ `variantId` xuất hiện trong API, và thời điểm tạo biến thể không phải thông tin nhạy cảm.
   - **`DEFAULT uuidv7()`** (có sẵn từ PostgreSQL 18) đặt trên các cột ID. Nó chỉ dành cho SQL viết tay (dữ liệu mẫu, script vận hành) để cũng ra v7; ứng dụng luôn tự truyền ID.
   - `product_variants.id` cũng là UUID vì module khác (`cart`, `orders`) tham chiếu tới nó qua `VariantId`.
   - Entity con chỉ được truy cập qua root, nên ID nội bộ tự tăng là đủ.

2. **Không có khóa ngoại giữa các module.** `cart_items.variant_id`, `orders.user_id`, `order_items.variant_id` chỉ lưu ID.
   - Lý do: mỗi module sở hữu dữ liệu của mình, và sẵn đường tách thành service riêng (một khóa ngoại không đi qua được hai database).
   - Giá phải trả: database không còn chặn "biến thể không tồn tại". Thay vào đó, ứng dụng kiểm qua `CatalogApi` lúc thêm vào giỏ và lúc đặt hàng.
   - Biến thể không bao giờ bị xóa cứng, chỉ ẩn sản phẩm (`HIDDEN`). Nhờ vậy ID cũ trong giỏ và đơn vẫn tra được.

3. **Tồn kho tách thành bảng `stock_items` (aggregate `StockItem`), không nằm trong `product_variants`.**
   - Trừ kho size 42 chỉ khóa một dòng `stock_items`, không đụng tới `products` hay các biến thể khác.
   - Admin sửa mô tả sản phẩm không tranh chấp với khách đang đặt hàng.
   - Cả hai bảng cùng thuộc module `catalog`, nên truy vấn lọc "size 42 còn hàng" (US-01) vẫn được phép `JOIN` hai bảng ở phía đọc.

4. **Chống bán vượt tồn kho (NFR-01)** có nhiều lớp:
   - Aggregate `StockItem.reserve(q)` kiểm `onHand >= q`.
   - Lưu với `@Version` (optimistic locking): hai giao dịch cùng đọc `on_hand = 1`, chỉ một giao dịch lưu được.
   - `CHECK (on_hand >= 0)` ở database làm lưới an toàn cuối cùng.
   - Cách xử lý xung đột (thử lại, hay chuyển sang `UPDATE ... WHERE on_hand >= :q` trong adapter) sẽ được quyết trong ADR ở US-05, kèm test đồng thời đo thật.

5. **`orders` và `order_items` chép dữ liệu tại thời điểm đặt** (tên, giá, size, địa chỉ). Đây là `OrderItem` và `ShippingAddress` của context `orders`, khác với `Product` của `catalog` ([glossary.md](glossary.md)). Admin sửa giá hay khách đổi địa chỉ sau đó thì đơn cũ vẫn đúng (US-05). Đây là phi chuẩn hóa có chủ đích (G0.17).

6. **Mỗi aggregate root có cột `version`** để optimistic locking: hai admin sửa cùng sản phẩm thì người lưu sau nhận `409` thay vì ghi đè im lặng.
   - Ngoại lệ là `carts` (US-04) và `login_attempts` (ADR-0004): mọi lần ghi khóa dòng bằng `INSERT ... ON CONFLICT DO NOTHING` rồi `SELECT ... FOR UPDATE`. Hai tab cùng sửa giỏ thì xếp hàng thay vì báo `409`: khách không phải thử lại, và lần ghi đầu tiên tạo giỏ không bị trùng. Giá phải trả: lần ghi sau phải chờ lần trước xong; chấp nhận được vì mỗi người chỉ khóa giỏ của mình (G0.15 mục 4, 5).
   - Mỗi người một giỏ nên `carts` dùng `user_id` làm khóa chính, `cart_items` dùng `(user_id, variant_id)`: không cần ID riêng.

7. **Tiền lưu bằng `bigint` theo đơn vị đồng** (khớp value object `Money`), không dùng số thực.

8. **`orders.idempotency_key`** (unique theo user) giúp bấm "Đặt hàng" hai lần không tạo hai đơn; xem [api.md](api.md) mục 1.4.

9. **`order_status_history`** là entity con `OrderStatusChange` của aggregate `Order` (US-08).

10. **Đăng nhập không có bảng token.**
    - Session nằm trong `spring_session` và `spring_session_attributes`. Đây là schema gốc của Spring Session JDBC, tạo bằng Flyway (V3), không phải aggregate của domain nên không vẽ trong sơ đồ. Spring Session tự xóa session hết hạn ([ADR-0003](adr/0003-server-side-session.md)).
    - `login_attempts` không có khóa ngoại tới `users`: đếm cả email chưa có tài khoản, nếu không phản hồi sẽ lộ email nào đã đăng ký ([ADR-0004](adr/0004-login-throttling.md)).
    - `users.email` có `CHECK (email = lower(email))`: ứng dụng chuẩn hóa chữ thường, ràng buộc chặn SQL viết tay lách quy ước đó.

11. **Cây danh mục lưu bằng `parent_id` (adjacency list); lấy cả cây con bằng CTE đệ quy (`WITH RECURSIVE`).** US-01 cần "lọc theo `running` gồm cả danh mục con".
    - Đã cân nhắc **materialized path** (cột `path` như `/shoes/running/`, hoặc kiểu `ltree`): lấy cây con chỉ bằng `path LIKE '/shoes/%'`, breadcrumb rẻ. Loại cho bản 1 vì:
      - Không nhanh hơn ở đây. Phần đệ quy chỉ chạy trên `categories` (khoảng 10–30 dòng, sâu 2 tầng). Phần tốn thời gian là lọc `products`, và cách nào cũng dẫn về cùng điều kiện `category_id IN (...)` dùng index `(category_id, status)`.
      - Tốn khi ghi. Đổi slug hay chuyển danh mục sang cha khác thì phải sửa `path` của cả cây con trong cùng transaction.
      - Hai nguồn sự thật. `path` và `parent_id` cùng mô tả cây và có thể lệch nhau. Đây là phi chuẩn hóa chưa có số đo nào đòi hỏi (G0.17).
    - Cũng đã cân nhắc tính danh sách id con trong ứng dụng (cây đã được tải cho menu) rồi truyền `category_id = ANY(:ids)`. Loại vì luật "danh mục gồm cả con" sẽ nằm rải ở hai nơi.
    - **Xem lại khi:** bảng danh mục lên hàng nghìn dòng, cây sâu hơn 3–4 tầng, cần breadcrumb hay đếm theo cây con ở nhiều nơi, hoặc `EXPLAIN ANALYZE` (NFR-02) cho thấy CTE chiếm phần đáng kể thời gian truy vấn. Khi đổi, path nên làm bằng `id` (không bằng slug) và dùng `ltree`.

## Index dự kiến

| Bảng | Index | Phục vụ |
|---|---|---|
| products | `(category_id, status)` | Danh sách theo danh mục |
| products | `slug` (unique) | URL chi tiết sản phẩm |
| product_variants | `(product_id)` | Lấy biến thể của sản phẩm |
| product_variants | `(size)` + `stock_items` partial index `WHERE on_hand > 0` | Lọc theo size còn hàng |
| orders | `(user_id, created_at DESC)` | Lịch sử đơn hàng |
| cart_items | `(user_id, variant_id)` (khóa chính) | Một biến thể một dòng; lấy các dòng của một giỏ |
| users | `email` (unique) | Đăng nhập; chặn trùng email kể cả khi hai người đăng ký cùng lúc |
| spring_session | `session_id` (unique), `expiry_time`, `principal_name` | Tra session mỗi request; dọn session hết hạn; tìm mọi session của một người |

Index cho lọc size sẽ được chốt sau khi đo bằng `EXPLAIN ANALYZE` với dữ liệu seed (NFR-02).

## Bản 2 sẽ thêm

- `drops`, `drop_reservations`: Limited Drop, giữ hàng 10 phút
- `payments`: giao dịch với cổng thanh toán
- `processed_webhooks`: chống xử lý trùng webhook thanh toán
- `event_publication`: bảng của Spring Modulith lưu domain/integration event (transactional outbox)
