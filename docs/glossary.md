# Glossary: ngôn ngữ chung (ubiquitous language)

| | |
|---|---|
| Trạng thái | Sống: thêm thuật ngữ **trước** khi dùng trong code |
| Ngày | 2026-12-10 |
| Liên quan | [architecture.md](architecture.md) mục 4.1–4.2 · G3.09 mục 2 |

Mỗi thuật ngữ có **một** tên tiếng Anh dùng trong code. Một từ chỉ mang một nghĩa trong một context; nếu hai context dùng cùng từ với nghĩa khác, ghi rõ ở cột Context.

## users

| Thuật ngữ (code) | Tiếng Việt | Định nghĩa | Loại |
|---|---|---|---|
| `User` | Tài khoản | Người đã đăng ký, có email duy nhất và vai trò | Aggregate root |
| `Role` | Vai trò | `CUSTOMER` hoặc `ADMIN` | Enum |
| `Address` | Địa chỉ giao hàng | Địa chỉ người dùng lưu sẵn; tối đa 10, đúng một cái mặc định | Entity con của `User` |
| `Email` | Email | Chuỗi email đã bỏ khoảng trắng hai đầu và chuẩn hóa chữ thường: `An@Example.com` và `an@example.com` là một tài khoản | Value object |
| `PasswordHash` | Hash mật khẩu | Kết quả Argon2id của mật khẩu; không bao giờ in ra log | Value object |
| `LoginAttempts` | Lượt đăng nhập sai | Số lần sai của **một cặp** (email, IP) trong khung 15 phút, và khóa tới lúc nào | Aggregate root |
| `recordFailure` | Ghi lần sai | Tăng bộ đếm; lần thứ 5 trong khung thì khóa 15 phút | Hành vi của `LoginAttempts` |
| `AuthenticatedUser` | Người đang đăng nhập | ID và vai trò lưu trong session; controller nhận qua `@AuthenticationPrincipal` | (shared, adapter web) |
| Session | Phiên đăng nhập | Dòng trong `spring_session`, trình duyệt chỉ giữ ID trong cookie `HttpOnly` | (hạ tầng, Spring Session) |

## catalog

| Thuật ngữ (code) | Tiếng Việt | Định nghĩa | Loại |
|---|---|---|---|
| `Category` | Danh mục | Nhóm sản phẩm, có thể có danh mục cha (Giày → Chạy bộ) | Aggregate root |
| `Product` | Sản phẩm (mẫu) | Một mẫu giày hoặc quần áo, gồm nhiều biến thể | Aggregate root |
| `ProductVariant` | Biến thể | Một tổ hợp size × màu của sản phẩm, có SKU và giá riêng. **Thứ khách thật sự mua** | Entity con của `Product` |
| `priceFrom` | Giá từ | Giá thấp nhất trong các biến thể của một sản phẩm. Danh sách hiện "Từ 1.290.000 ₫", lọc và sắp xếp theo giá đều dùng giá này | Thuộc tính của view danh sách |
| `Sku` | Mã SKU | Mã định danh biến thể, duy nhất toàn hệ thống (`AR-BLK-42`) | Value object |
| `Size` | Cỡ | Cỡ giày (`40`–`46`) hoặc cỡ áo (`S`–`XXL`) | Value object |
| `Color` | Màu | Tên màu đã chuẩn hóa (`black`) | Value object |
| `ProductStatus` | Trạng thái sản phẩm | `DRAFT` (đang soạn), `ACTIVE` (đang bán), `HIDDEN` (ẩn) | Enum |
| `StockItem` | Tồn kho của biến thể | Số lượng **có thể bán** của một biến thể | Aggregate root |
| `reserve` | Trừ kho | Giảm `onHand` khi đặt hàng; thất bại nếu không đủ | Hành vi của `StockItem` |
| `release` | Hoàn kho | Tăng lại `onHand` khi đơn bị hủy | Hành vi của `StockItem` |
| `restock` | Nhập kho | Admin tăng số lượng | Hành vi của `StockItem` |
| `inStock` | Còn hàng | `onHand > 0`. Khách chỉ thấy còn/hết, không thấy số chính xác | Thuộc tính đọc |

## cart

| Thuật ngữ (code) | Tiếng Việt | Định nghĩa | Loại |
|---|---|---|---|
| `Cart` | Giỏ hàng | Giỏ của một người dùng đã đăng nhập; mỗi người một giỏ | Aggregate root |
| `CartItem` | Dòng giỏ | Một biến thể và số lượng (1–10); tối đa 20 dòng | Entity con của `Cart` |
| `merge` | Gộp giỏ | Đưa giỏ tạm (lưu ở trình duyệt khi chưa đăng nhập) vào giỏ tài khoản; không báo lỗi, dòng nào không gộp được thì bỏ qua | Hành vi của `Cart` |
| `CustomerId` | Chủ giỏ | ID người dùng nhìn từ `cart`; cùng giá trị với `UserId` nhưng không dùng class của `users` | Value object |
| `VariantId` | Biến thể | ID biến thể của `catalog` mà dòng giỏ trỏ tới | Value object |
| `GuestCartItem` | Dòng giỏ tạm | Dòng giỏ của khách chưa đăng nhập, lưu ở `localStorage` (frontend) | Kiểu frontend |
| `cart-full` | Giỏ đầy | Lỗi khi thêm dòng thứ 21 | `problem.type` |

Trong `cart`, giỏ **không trừ kho**. Thêm vào giỏ không có nghĩa là giữ hàng.

## orders

| Thuật ngữ (code) | Tiếng Việt | Định nghĩa | Loại |
|---|---|---|---|
| `Order` | Đơn hàng | Cam kết mua, chốt giá và địa chỉ tại thời điểm đặt | Aggregate root |
| `OrderCode` | Mã đơn | Mã hiển thị cho khách: `STR-20261210-0001` | Value object |
| `OrderItem` | Dòng đơn | Bản chụp biến thể lúc đặt: tên, SKU, size, màu, đơn giá, số lượng | Entity con của `Order` |
| `ShippingAddress` | Địa chỉ giao | Bản chụp địa chỉ lúc đặt; không đổi khi người dùng sửa địa chỉ sau đó | Value object |
| `OrderStatus` | Trạng thái đơn | `PENDING` → `CONFIRMED` → `SHIPPING` → `DELIVERED`; `PENDING`/`CONFIRMED` → `CANCELLED` | Enum |
| `place` | Đặt hàng | Tạo đơn từ giỏ: trừ kho, chốt giá, xóa giỏ | Hành vi |
| `cancel` | Hủy đơn | Chuyển sang `CANCELLED`, hoàn kho | Hành vi của `Order` |
| `OrderStatusChange` | Lần đổi trạng thái | Ai đổi, từ đâu sang đâu, lúc nào | Entity con của `Order` |
| `ShippingFee` | Phí ship | 30.000đ; miễn phí khi tạm tính ≥ 1.000.000đ | Do `ShippingFeePolicy` tính |
| `IdempotencyKey` | Khóa chống trùng | UUID frontend gửi kèm mỗi lần bấm "Đặt hàng" | Value object |

## Dùng chung (shared kernel)

| Thuật ngữ (code) | Tiếng Việt | Định nghĩa |
|---|---|---|
| `Money` | Tiền | Số nguyên đồng + loại tiền; không âm |
| `Quantity` | Số lượng | Số nguyên dương |

## Một từ, nhiều nghĩa (cẩn thận)

| Từ | Ở `catalog` | Ở `orders` |
|---|---|---|
| "Sản phẩm" | `Product`: mẫu đang bán, có thể đổi giá, đổi mô tả | `OrderItem`: bản chụp không đổi lúc đặt |
| "Giá" | `ProductVariant.price`: giá hiện tại | `OrderItem.unitPrice`: giá đã chốt |
| "Hủy" | (không có) | `cancel`: hủy đơn. Khác với `release` (hoàn kho) ở `catalog` |

## Bản 2 (sẽ bổ sung)

`Drop` (đợt mở bán giới hạn), `Reservation` (giữ hàng có hạn 10 phút), `Payment`, `PaymentAttempt`.
