# Lộ trình tiến hóa hạ tầng và khả năng mở rộng

| | |
|---|---|
| Trạng thái | Bản nháp |
| Ngày | 2026-12-10 |
| Liên quan | [architecture.md](architecture.md) · [PRD](prd.md) mục 12 · G6, G7, G9 |

## 0. Nguyên tắc

1. **Thêm thành phần khi có lý do đo được, không thêm vì "hệ thống lớn ai cũng có".** Mỗi thành phần mới là thêm một thứ phải cấu hình, theo dõi, và có thể hỏng.
2. **Mỗi bước có điều kiện kích hoạt (trigger) cụ thể.** Ghi vào ADR như G9.02 mục 13.4 hướng dẫn: "chưa làm X, sẽ làm khi Y vượt Z".
3. **Nói thật về quy mô.** Project portfolio không có 100.000 người dùng thật. Khả năng scale được chứng minh bằng ba thứ: **ước lượng** (G9.06), **design doc** (G3.10) và **load test có số liệu** (G5.04). Nhà tuyển dụng đánh giá cao việc bạn biết *khi nào* cần scale, hơn là dựng sẵn Kubernetes cho một app không ai dùng.

---

## 1. Nginx ở bản 0–1: chỉ để gộp một origin

| Việc Nginx làm (G9.01 mục 6.2) | Ở bản 0–1 (chạy trên máy cá nhân) |
|---|---|
| Kết thúc TLS (HTTPS) | Chạy `http://localhost`, chưa cần chứng chỉ |
| Chia tải cho nhiều instance | Mới có 1 instance backend |
| Đệm client chậm, nén gzip | Không có client chậm trên localhost |
| Rate limit thô theo IP | Chưa có ai tấn công |
| Phát file tĩnh | Next.js dev server tự phát |
| Một domain cho cả web và API (tránh CORS) | **Đã dùng từ lúc dev** ([ADR-0005](adr/0005-nginx-single-origin-in-dev.md)): CORS làm dev khác deploy và đã gây lỗi đăng xuất |

Kết luận: ở bản 0–1, Nginx chỉ làm một việc là gộp web và API về một origin. Các việc còn lại trong bảng **bật ở giai đoạn A** (deploy lên internet), lúc mọi việc trong bảng trên đều trở thành vấn đề thật.

Các thành phần khác cũng hoãn vì lý do tương tự:

| Thành phần | Vì sao chưa | Khi nào thêm |
|---|---|---|
| Redis | Bản 1 không có giữ hàng có hạn, không rate limit phân tán | Giai đoạn B (Limited Drop) |
| Message queue (RabbitMQ/Kafka) | Bản 1 không có việc bất đồng bộ nặng | Giai đoạn C, khi có email/thông báo |
| CDN | Cloudinary đã phát ảnh qua CDN của nó; Vercel/Nginx đủ cho JS, CSS | Khi tự host ảnh hoặc có lưu lượng thật |
| Kubernetes | Một hai container, Docker Compose đủ | Giai đoạn D, mục đích học |
| Microservices | Một người làm, ranh giới chưa ổn định | Có thể không bao giờ (mục 6) |

---

## 2. Các giai đoạn

```
Bản 0–1        Giai đoạn A        Giai đoạn B           Giai đoạn C              Giai đoạn D
localhost  ──► 1 VM, Nginx,   ──► Redis, 2+ backend, ──► Read replica,       ──► Kubernetes,
               HTTPS, CI/CD       rate limit, k6         Outbox + queue,         Terraform,
                                                         waiting room            observability đầy đủ
               (bản 3)            (bản 2)                (khi số đo cần)         (tùy chọn, để học)
```

Giai đoạn B gắn với bản 2 trong PRD, nhưng cần môi trường giống thật để load test có ý nghĩa. Vì vậy thứ tự thực tế có thể là: dựng A gọn trước, rồi làm B.

### Giai đoạn 0–1: chạy trên máy cá nhân

```mermaid
flowchart LR
    b[Trình duyệt] --> fe["Next.js dev<br/>:3000"]
    b --> be["Spring Boot<br/>:8080"]
    fe --> be
    be --> pg[("PostgreSQL<br/>Docker Compose")]
```

Mục tiêu: đúng nghiệp vụ, đủ test, CI xanh.

### Giai đoạn A: đưa lên internet (bản 3, hoặc sớm hơn để có link demo)

```mermaid
flowchart LR
    b[Trình duyệt] -- HTTPS --> nginx["Nginx<br/>TLS, gzip, X-Request-Id,<br/>rate limit thô theo IP"]
    nginx -- "/" --> fe["Next.js<br/>(standalone)"]
    nginx -- "/api/*" --> be["Spring Boot"]
    be --> pg[("PostgreSQL<br/>managed hoặc container + backup")]
```

| Việc | Kiến thức |
|---|---|
| Đóng gói image nhiều tầng (multi-stage), chạy user không phải root | G6.01 |
| Pipeline: build → test → quét bảo mật → build image → deploy | G6.02 |
| Cấu hình qua biến môi trường, `.env` chỉ ở server, secret không vào image | G6.03, G8.04 |
| Chọn nơi chạy: VM + Docker Compose, hoặc PaaS (Render, Railway) | G6.04 mục 12.1 |
| Nginx làm reverse proxy; `server.forward-headers-strategy` để app thấy IP thật, không tin `X-Forwarded-For` do client gửi | G9.01 mục 6.2 |
| Một domain cho web và API → không cần CORS | G0.16 (HTTP), G8.05 |
| Health check `/actuator/health` (liveness, readiness), graceful shutdown | G7.03, G6.05 mục 8–9 |
| Migration chạy trước khi app mới nhận request; viết theo expand–contract | G4.08 mục 7, G6.06 mục 7 |
| Log JSON thu về một chỗ; dashboard cơ bản | G7.01, G7.02 |
| Backup database hằng ngày, **thử khôi phục** ít nhất một lần | G7.05 |

Tài liệu cần có: ADR "Nơi deploy", runbook "App không khởi động", `docs/ops/deploy.md`.

### Giai đoạn B: Limited Drop (bản 2)

```mermaid
flowchart LR
    b[Trình duyệt] --> nginx["Nginx<br/>least_conn"]
    nginx --> be1["Backend #1"]
    nginx --> be2["Backend #2"]
    be1 & be2 --> redis[("Redis<br/>giữ hàng TTL, rate limit")]
    be1 & be2 --> pg[("PostgreSQL<br/>nguồn sự thật")]
    be1 & be2 -. "timeout, retry, circuit breaker" .-> pay["Cổng thanh toán<br/>sandbox"]
```

| Việc | Vì sao | Kiến thức |
|---|---|---|
| **Backend stateless**: không giữ trạng thái trong RAM; chạy 2 instance để chứng minh | Tắt instance nào cũng được; scale ngang | G9.01 mục 4, 10.1 |
| Session đăng nhập đã nằm ở kho chung (PostgreSQL) từ bản 1, nên 2 instance chạy được ngay; chỉ chuyển sang Redis nếu đo thấy tra session làm PostgreSQL chậm | Không cần sticky session ([ADR-0003](adr/0003-server-side-session.md)) | G8.02 mục 4.4 |
| Nginx `least_conn`, không retry `POST` ở load balancer | Request nặng nhẹ khác nhau; retry `POST` có thể tạo đơn trùng | G9.01 mục 5, 10.2 |
| Giữ hàng 10 phút bằng Redis TTL; PostgreSQL vẫn là nguồn sự thật | Nhả hàng tự động khi khách bỏ đi | G4.10 mục 10 |
| Rate limit hai lớp: Nginx theo IP, app theo `userId` (token bucket trên Redis) | Chặn bot và người bấm liên tục | G9.04 mục 10, 20 |
| Redis lỗi: login **fail-closed**, mua drop **fail-open** có giới hạn cục bộ | An toàn vs doanh thu; DB vẫn chặn bán vượt | G9.04 mục 20.3 |
| Webhook thanh toán idempotent; timeout, retry có backoff, circuit breaker khi gọi cổng | Cổng gọi lại nhiều lần; cổng chậm không kéo sập app | G4.12, G9.04 mục 13–15 |
| Ước lượng tải trước khi test | Biết cần đo cái gì, con số nào là "đạt" | G9.06 |
| Load test k6: 1.000 người tranh 100 đôi | Chứng minh NFR bằng số | G5.04 |
| Cache danh sách sản phẩm (HTTP `Cache-Control` + cache trong app) | Trang drop bị tải lại liên tục | G4.10, G9.01 mục 10.3 |

Ước lượng nhanh mẫu (G9.06), làm lại bằng số thật của bạn:

| Đại lượng | Giả định | Kết quả |
|---|---|---|
| Người chờ lúc mở bán | 1.000 | |
| Mỗi người bấm "Mua" trong 10 giây đầu | ~3 lần | ~300 request ghi/giây |
| Mỗi người tải lại trang 1 lần/giây trong 30 giây | | ~1.000 request đọc/giây |
| Số đơn thành công | 100 | 100 dòng ghi vào `orders` |

Từ đó rút ra: tải đọc gấp ~3 lần tải ghi → cache trang drop quan trọng hơn tối ưu ghi. Ghi kết luận vào design doc `docs/design/limited-drop.md`.

Tài liệu cần có: design doc Limited Drop, ADR "Chống bán vượt tồn kho", ADR "Chính sách khi Redis lỗi", kết quả k6 trong README.

### Giai đoạn C: khi số đo cho thấy cần (có thể không bao giờ tới)

| Thành phần | Trigger (đo được) | Kiến thức |
|---|---|---|
| **Outbox + message queue** cho email xác nhận đơn, trừ điểm thưởng | Có việc phụ sau khi đặt hàng làm request chậm, hoặc cần không mất sự kiện | G4.11, G9.05 mục 3 |
| **Read replica** + định tuyến `readOnly` sang replica | CPU PostgreSQL > 70% lúc cao điểm, phần lớn là đọc | G9.02 mục 13 |
| Read-your-writes cho "Đơn của tôi" | Ngay khi có replica | G9.02 mục 5, G9.03 |
| **PgBouncer** | Tổng số kết nối từ các instance gần giới hạn của PostgreSQL | G9.01 mục 10.5 |
| **Waiting room** cho drop | Load test cho thấy hệ thống quá tải dù đã cache và rate limit | G9.01 mục 10.4 |
| **CQRS mức nhẹ**: bảng/khung nhìn riêng cho trang danh mục | Truy vấn lọc sản phẩm vẫn chậm sau khi đã thêm index | G9.05 mục 5, G4.05 |

### Giai đoạn D: để học, ghi rõ là "vượt nhu cầu"

| Việc | Kiến thức |
|---|---|
| Chuyển Docker Compose sang Kubernetes (Deployment, Service, Ingress, probe) | G6.05 |
| Mô tả hạ tầng bằng Terraform | G6.05 mục 11–17 |
| Deploy blue-green hoặc canary, feature flag cho Limited Drop | G6.06 |
| Metrics (Prometheus), tracing (OpenTelemetry), dashboard Grafana | G7.02 |
| SLO + error budget + cảnh báo theo burn rate | G7.04 |
| Diễn tập sự cố, viết postmortem | G7.05 |

Ghi trong README: "Giai đoạn D được làm để học, không phải vì Stridely cần". Câu này cho thấy bạn phân biệt được nhu cầu thật và over-engineering.

---

## 3. Những thứ cố ý **không** làm, và khi nào xem lại

Mỗi dòng nên thành một ADR ngắn khi tới giai đoạn tương ứng.

| Không làm | Vì sao | Xem lại khi |
|---|---|---|
| Sharding database | Một PostgreSQL chịu được hàng nghìn ghi/giây; dữ liệu nhỏ | Lượng ghi lúc cao điểm vượt 50% sức leader đã đo (G9.02 mục 13.4) |
| Microservices | Một người, một deploy; tách ra chỉ thêm mạng, lỗi phân tán, Saga | Một phần cần scale hoặc deploy độc lập thật sự (ví dụ payment), và ranh giới module đã ổn định (`*Api.java` thành HTTP client) |
| Event sourcing | Không có yêu cầu kiểm toán từng thay đổi; phức tạp cao | Có yêu cầu nghiệp vụ dựng lại trạng thái theo thời gian |
| Multi-region | Chỉ bán trong Việt Nam | Không dự kiến |
| GraphQL, gRPC | Một frontend, REST đủ | Có nhiều client với nhu cầu dữ liệu rất khác nhau (G4.02) |
| JWT, OAuth, identity provider riêng | Một web app, một backend: session phía server đơn giản và đúng hơn ([ADR-0003](adr/0003-server-side-session.md)) | Có mobile app, service khác gọi API, hoặc muốn "Đăng nhập bằng Google" (G8.02 mục 6.3, 8–9) |

## 4. Cách thể hiện trong portfolio

Điền dần vào bảng "Điểm nhấn kỹ thuật" của README:
- **Một sơ đồ** kiến trúc giai đoạn hiện tại, không vẽ giai đoạn chưa làm như thể đã làm.
- **Một design doc** có ước lượng, phương án đã cân nhắc và kết quả k6.
- **Các ADR "chưa làm"** có trigger: chứng minh bạn hiểu scale mà không over-engineer.
- **Con số thật**: p95, số request/giây, tỉ lệ lỗi, số đơn bán đúng bằng tồn kho.
