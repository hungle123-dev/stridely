# PRD: Stridely, cửa hàng giày và đồ thể thao trực tuyến

| | |
|---|---|
| Trạng thái | Bản nháp |
| Người viết | (tên bạn) |
| Ngày | 2026-12-10 |
| Phiên bản | 0.2 |

> "Stridely" là tên tạm, đổi tùy ý. Giao diện lấy cảm hứng từ các trang thể thao lớn (ảnh lớn, nền trắng, chữ đậm), nhưng dùng tên, logo và ảnh của riêng project. Không dùng thương hiệu, logo hay ảnh sản phẩm có bản quyền của hãng khác.

## 0. Tóm tắt

Website bán giày và đồ thể thao, có điểm nhấn là **Limited Drop**: một mẫu giày số lượng ít mở bán đúng giờ, rất nhiều người bấm mua cùng lúc. Bản 1 làm phần lõi của một cửa hàng (xem, lọc, giỏ hàng, đặt hàng, quản trị). Bản 2 làm Limited Drop và thanh toán online, nơi thể hiện các kỹ thuật khó: chống bán vượt tồn kho, idempotency, rate limiting, load test.

## 1. Bối cảnh và vấn đề

- Cửa hàng giày có bài toán dữ liệu thú vị hơn shop thông thường: một mẫu có nhiều **biến thể** (size × màu), mỗi biến thể có **tồn kho riêng**.
- Các đợt mở bán giới hạn tạo ra **lưu lượng đột biến**: hàng nghìn người tranh vài trăm đôi trong vài giây. Hệ thống làm sai sẽ bán vượt số lượng, trừ tiền hai lần hoặc sập.
- Project này nhằm xây một hệ thống chạy đúng trong tình huống đó và **chứng minh bằng test và số liệu đo được**.

## 2. Mục tiêu và chỉ số

| ID | Mục tiêu | Cách đo |
|---|---|---|
| G-01 | Khách tìm và mua được một đôi giày đúng size trong dưới 2 phút | Chạy thử luồng E2E (Playwright) |
| G-02 | Không bao giờ bán vượt tồn kho | Test đồng thời + load test, số đơn ≤ tồn kho |
| G-03 | Chịu được đợt drop với 1.000 người dùng đồng thời | k6, tỉ lệ lỗi 5xx < 1% |
| G-04 | Repo đủ rõ để người lạ chạy được trong 10 phút | Clone sạch, `docker compose up` |

## 3. Ngoài phạm vi

**Bản 1 không làm:** thanh toán online, Limited Drop, voucher, đánh giá sản phẩm, wishlist, tích hợp đơn vị vận chuyển, đa ngôn ngữ, app mobile.

**Không bao giờ làm trong project này:** bán hàng thật, marketplace nhiều người bán, gợi ý sản phẩm bằng ML.

## 4. Người dùng

| Vai trò | Mô tả | Cần gì |
|---|---|---|
| Khách (chưa đăng nhập) | Xem hàng | Duyệt, lọc, xem chi tiết |
| Khách hàng | Đã có tài khoản | Giỏ hàng, đặt hàng, xem đơn |
| Admin | Người vận hành shop | Quản lý sản phẩm, tồn kho, đơn hàng |

## 5. Hành trình chính (bản 1)

```
Trang chủ → Danh mục (lọc size, màu, giá) → Chi tiết sản phẩm (chọn size, màu)
→ Thêm vào giỏ → Giỏ hàng → Đăng nhập → Nhập địa chỉ → Đặt hàng (COD)
→ Trang xác nhận → Lịch sử đơn hàng
```

## 6. Yêu cầu chức năng (bản 1)

### US-01: Xem danh sách sản phẩm
Là khách, tôi muốn xem sản phẩm theo danh mục và lọc theo size, màu, khoảng giá để nhanh chóng tìm được đôi mình cần.

- Given có 50 sản phẩm thuộc "Giày chạy bộ", When tôi mở danh mục đó, Then thấy 20 sản phẩm đầu và có phân trang.
- Given tôi lọc size 42, When kết quả hiển thị, Then chỉ có sản phẩm còn ít nhất một biến thể size 42 còn hàng.
- Given tôi sắp xếp theo giá tăng dần, Then sản phẩm rẻ nhất đứng đầu.

### US-02: Xem chi tiết sản phẩm
Là khách, tôi muốn xem ảnh, mô tả, giá và size còn hàng.

- Given biến thể size 40 hết hàng, Then nút size 40 bị mờ và không chọn được.
- Given tôi chưa chọn size, When bấm "Thêm vào giỏ", Then hiện thông báo yêu cầu chọn size.

### US-03: Đăng ký và đăng nhập
- Given email chưa tồn tại, When đăng ký với mật khẩu từ 8 đến 128 ký tự, Then tạo tài khoản và đăng nhập luôn.
- Given email đã tồn tại (không phân biệt hoa thường), When đăng ký, Then báo lỗi và không tạo tài khoản mới.
- Given sai mật khẩu 5 lần trong 15 phút từ cùng một IP, Then tạm khóa đăng nhập của email đó từ IP đó trong 15 phút; đăng nhập từ IP khác vẫn được ([ADR-0004](adr/0004-login-throttling.md)).
- Given đã đăng nhập, When đăng xuất, Then phiên hết hiệu lực ngay.

### US-04: Giỏ hàng
- Given tôi thêm cùng một biến thể hai lần, Then giỏ có một dòng với số lượng 2.
- Given tồn kho còn 3, When tôi đặt số lượng 5, Then báo lỗi và giữ số lượng cũ.
- Given tôi thêm hàng khi chưa đăng nhập, When đăng nhập, Then giỏ hàng được gộp vào tài khoản.

### US-05: Đặt hàng (COD)
- Given giỏ hợp lệ và có địa chỉ, When đặt hàng, Then tạo đơn trạng thái `PENDING`, trừ tồn kho, xóa giỏ.
- Given một biến thể trong giỏ vừa hết hàng, When đặt hàng, Then không tạo đơn và báo rõ biến thể nào hết.
- Given giá sản phẩm thay đổi sau khi đặt, Then đơn cũ vẫn giữ giá lúc đặt.

### US-06: Lịch sử đơn hàng
- Given tôi có 3 đơn, Then thấy đủ 3 đơn, mới nhất ở trên, kèm trạng thái.
- Given đơn đang `PENDING`, When tôi hủy, Then đơn chuyển `CANCELLED` và tồn kho được hoàn lại.

### US-07: Admin quản lý sản phẩm
- Admin tạo, sửa, ẩn sản phẩm; thêm biến thể (size, màu, SKU, giá, tồn kho); tải ảnh lên.
- Given SKU đã tồn tại, When tạo biến thể mới với SKU đó, Then báo lỗi.
- Người không phải admin gọi API admin nhận `403`.

### US-08: Admin xử lý đơn hàng
- Trạng thái đơn chỉ đi theo: `PENDING → CONFIRMED → SHIPPING → DELIVERED`; `PENDING` hoặc `CONFIRMED` có thể chuyển `CANCELLED`.
- Given đơn `DELIVERED`, When admin chuyển sang `PENDING`, Then báo lỗi.
- Mỗi lần đổi trạng thái được ghi lại (ai, lúc nào, từ đâu sang đâu).

## 7. Yêu cầu phi chức năng

| ID | Yêu cầu | Cách kiểm chứng |
|---|---|---|
| NFR-01 | Không bán vượt tồn kho khi nhiều người cùng đặt một biến thể | Integration test: 50 luồng đặt cùng lúc, tồn kho 10 → đúng 10 đơn thành công |
| NFR-02 | API danh sách sản phẩm p95 < 200ms với 10.000 sản phẩm, 50.000 biến thể | k6 + dữ liệu seed; ghi kết quả vào README |
| NFR-03 | Mật khẩu hash bằng Argon2id (tham số tối thiểu của OWASP); phiên đăng nhập là session phía server trong cookie `HttpOnly`, hết hạn sau 7 ngày không dùng; mọi request ghi có token CSRF ([ADR-0003](adr/0003-server-side-session.md)) | IT qua HTTP + review |
| NFR-04 | Mọi lỗi API trả về một định dạng thống nhất (`ProblemDetail`) | Test cho từng loại lỗi |
| NFR-05 | Chạy toàn bộ hệ thống bằng một lệnh | `docker compose up` trên máy sạch |
| NFR-06 | CI chạy build và test cho mọi PR | GitHub Actions |
| NFR-07 | Giao diện dùng được trên mobile (từ 375px) | Kiểm tra thủ công + Playwright viewport mobile |

## 8. Ràng buộc kỹ thuật

- Backend: Java 25, Spring Boot 4 (Spring MVC), Spring Data JPA, Spring Security, Flyway (xem ADR-0002)
- Kiến trúc: modular monolith (Spring Modulith), hexagonal bên trong mỗi module, mô hình hóa theo DDD (xem ADR-0001)
- Database: PostgreSQL 18
- Frontend: Next.js (App Router), TypeScript, Tailwind CSS
- Hạ tầng: Docker Compose; bản 2 thêm Redis
- Một người làm, khoảng 10–15 giờ mỗi tuần

## 9. Giả định

- Chỉ bán trong Việt Nam, một loại tiền (VND), không tính thuế.
- Phí ship cố định 30.000đ, miễn phí cho đơn từ 1.000.000đ.
- Dữ liệu sản phẩm là dữ liệu mẫu tự tạo; ảnh lấy từ nguồn miễn phí bản quyền (Unsplash, Pexels) hoặc ảnh tự tạo.

## 10. Câu hỏi mở

- Có cho đặt hàng không cần tài khoản (guest checkout) không? Tạm thời: **không**, để bản 1 đơn giản.
- Giữ hàng trong giỏ bao lâu? Bản 1 không giữ, chỉ trừ kho lúc đặt. Bản 2 xem xét giữ 10 phút cho Limited Drop.

## 11. Rủi ro

| Rủi ro | Ảnh hưởng | Cách giảm |
|---|---|---|
| Ôm quá nhiều tính năng, không xong bản nào | Cao | Giữ đúng mục 3, xong bản 1 mới mở bản 2 |
| Mất nhiều thời gian làm giao diện | Trung bình | Dùng shadcn/ui, ưu tiên luồng mua hàng trước trang trí |
| Bị coi là sao chép thương hiệu | Trung bình | Tên, logo, ảnh tự làm hoặc miễn phí bản quyền |

## 12. Kế hoạch phát hành

| Bản | Nội dung | Kỹ thuật thể hiện |
|---|---|---|
| 0 | Walking skeleton: repo, Docker Compose, health check, CI | Docker, CI, Flyway |
| 1 | US-01 → US-08 (MVP) | REST API, JPA, Spring Security + session, transaction, locking, Testcontainers |
| 2 | **Limited Drop** + thanh toán online (VNPay sandbox hoặc Stripe test mode) | Redis, rate limiting, idempotency, outbox, k6 load test |
| 3 | Vận hành: logging, metrics, deploy, runbook | Observability, deploy, postmortem |

### Phác thảo Limited Drop (bản 2, sẽ viết design doc riêng)

- Admin tạo drop: sản phẩm, số lượng, giờ mở bán.
- Đúng giờ mới mua được; mỗi tài khoản tối đa 1 đôi.
- Giữ hàng 10 phút để thanh toán, hết giờ thì trả lại kho.
- Thanh toán gọi lại webhook nhiều lần vẫn chỉ ghi nhận một lần.
- Load test: 1.000 người dùng ảo tranh 100 đôi → đúng 100 đơn, không sập.

### Backlog sau MVP

Bản 1 là MVP: một website chạy được từ đầu tới cuối (xem hàng → đăng nhập → giỏ → đặt hàng → admin xử lý đơn). Các mục dưới đây **chỉ làm sau khi bản 1 xong**, để không lặp lại rủi ro số 1 ở mục 11. Mỗi mục phải trả lời một vấn đề thật của Stridely; mục nào không còn vấn đề thật thì ghi ADR "đã cân nhắc và loại".

**Cốt lõi**, làm ngay sau MVP, gắn vào story tương ứng:

| Mục | Vấn đề thật | Gắn với |
|---|---|---|
| Tìm không dấu (`unaccent` + `pg_trgm`, index GIN) | Khách gõ "giay chay bo" không ra "Giày chạy bộ" | US-01 |
| Đo NFR-02 với 10.000 sản phẩm: `EXPLAIN ANALYZE`, index tổng hợp, partial, covering, k6 | Chưa có số đo cho mục tiêu p95 < 200ms | US-01 |
| So sánh khóa giỏ: pessimistic (MVP đang dùng, erd.md quyết định 6) với optimistic `version` | Đo khi nhiều tab cùng sửa một giỏ; chọn cách hợp hơn | US-04 |
| So sánh 3 cách chống bán vượt (pessimistic, optimistic, `UPDATE` có điều kiện) + ADR | MVP chỉ làm một cách | US-05 |
| Chống deadlock: khóa biến thể theo thứ tự `variant_id` | Đơn nhiều biến thể đặt cùng lúc có thể deadlock | US-05 |
| Sổ cái tồn kho `stock_movements` + test đối soát; ADR so với event sourcing | Không trả lời được "vì sao tồn kho còn 3" | US-05, US-07 |
| Voucher giới hạn lượt dùng; phí ship và giảm giá bằng Strategy | "100 mã giảm 20%" bị dùng quá 100 lần khi đặt đồng thời | US-05 |
| Tái hiện và sửa N+1 của JPA (đếm số câu query trong test) | Lịch sử đơn kèm sản phẩm chậm dần theo số đơn | US-06 |
| Cursor pagination cho danh sách đơn của admin, benchmark so với offset | Đơn đổ vào liên tục làm trang offset trùng hoặc sót dòng | US-08 |
| Rate limit đăng nhập theo IP ở Nginx; kiểm mật khẩu đã lộ | Botnet và credential stuffing lọt qua khóa theo (email, IP) | US-03, [ADR-0004](adr/0004-login-throttling.md) |

**Mở rộng**, chỉ làm khi bản 2 đã xong:
- Gợi ý tên sản phẩm khi gõ bằng Trie, so với `LIKE 'abc%'` + `text_pattern_ops` (độ trễ và RAM).
- Báo cáo doanh thu bằng window function (`RANK() OVER`, doanh thu theo ngày, tỷ lệ hủy).
- Kiểm loại file ảnh bằng magic bytes; dọn ảnh mồ côi trên Cloudinary.
- Slug từ tên tiếng Việt, xử lý trùng slug.
- Email xác nhận đơn qua domain event + retry, ngoài transaction đặt hàng.
- Job định kỳ dọn dữ liệu hết hạn (`login_attempts` cũ) với ShedLock khi chạy nhiều instance.

Bản 2 đã có kế hoạch riêng ở trên (webhook nhiều lần, sai thứ tự, chữ ký HMAC, job đối soát, circuit breaker, outbox, saga, Redis). Mục "cố ý không làm" nằm ở [evolution.md](evolution.md) mục 3.

## 13. Lịch sử thay đổi

| Ngày | Phiên bản | Thay đổi |
|---|---|---|
| 2026-12-10 | 0.1 | Bản nháp đầu tiên |
| 2026-12-10 | 0.2 | US-03: khóa đăng nhập theo (email, IP), thêm tiêu chí đăng xuất; NFR-03 đổi sang Argon2id và session phía server ([ADR-0003](adr/0003-server-side-session.md)); thêm "Backlog sau MVP" |
