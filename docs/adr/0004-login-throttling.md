# ADR-0004: Khóa đăng nhập theo cặp (email, IP), lưu trong PostgreSQL

| | |
|---|---|
| Trạng thái | Accepted |
| Ngày | 2026-12-10 |
| Liên quan | US-03 (AC3), NFR-03 · [ADR-0003](0003-server-side-session.md) · G8.02 mục 3.3, 3.4, 3.5 · G8.01 mục 10 |

## Bối cảnh

- US-03 yêu cầu: sai mật khẩu 5 lần trong 15 phút thì tạm khóa đăng nhập 15 phút.
- G8.02 mục 3.4 chỉ ra mặt trái của "khóa như thẻ ATM": khóa **theo tài khoản** thì kẻ xấu cố ý gõ sai 5 lần là khóa được tài khoản của người khác (tấn công từ chối dịch vụ bằng chính cơ chế bảo vệ).
- Bản 1 chưa có Redis; PostgreSQL là kho dữ liệu duy nhất.
- Request đăng nhập sai phải trả lỗi, nhưng **lần sai phải được ghi lại**. Nếu ghi trong cùng transaction rồi ném exception, transaction bị rollback và bộ đếm không bao giờ tăng.
- Nhiều request đăng nhập của cùng một kẻ dò có thể tới cùng lúc.

## Tiêu chí

| Tiêu chí | Trọng số |
|---|---|
| Chặn được việc dò mật khẩu của **một** tài khoản | 3 |
| Kẻ xấu **không** khóa được tài khoản của người khác | 3 |
| Không thêm hạ tầng ở bản 1 | 2 |
| Đúng khi nhiều request tới cùng lúc | 2 |

## Các lựa chọn đã cân nhắc

### 1. Khóa theo email
- Ưu: đơn giản nhất, chặn dò một tài khoản từ mọi nơi.
- Nhược: ai biết email của bạn cũng khóa được bạn. Trái tiêu chí 2.

### 2. Khóa theo IP
- Ưu: không khóa được người khác.
- Nhược: nhiều người dùng chung một IP (mạng công ty, NAT của nhà mạng) bị khóa lây; kẻ dò một tài khoản đổi IP là thoát.

### 3. Khóa theo cặp (email, IP)
- Ưu: kẻ cố ý gõ sai chỉ khóa được **chính IP của họ** với email đó; chủ tài khoản ở máy khác vẫn đăng nhập bình thường. Vẫn chặn dò một tài khoản từ một máy.
- Nhược: botnet nhiều IP vẫn dò được (mỗi IP 4 lần mỗi 15 phút). Không chặn credential stuffing (mỗi tài khoản chỉ bị thử một lần).

### 4. Làm chậm dần, CAPTCHA, MFA (G8.02 mục 3.4)
- Ưu: cân bằng hơn, MFA chặn gần như mọi kiểu dò.
- Nhược: nhiều việc hơn mức bản 1 cần; CAPTCHA cần dịch vụ ngoài.

## Quyết định

Dùng **lựa chọn 3**:

1. Bảng `login_attempts` khóa chính `(email, client_ip)`: số lần sai, lúc bắt đầu khung đếm, khóa tới lúc nào. Đếm cả email **không có tài khoản**, nếu không phản hồi sẽ lộ email nào đã đăng ký.
2. Luật nằm trong domain (`LoginAttempts`): sai lần thứ 5 trong khung 15 phút → khóa 15 phút. Lần sai đầu tiên sau khi khung đã qua thì đếm lại từ 1. Đăng nhập đúng thì xóa dòng.
3. Khi đang khóa, **không kiểm mật khẩu**, kể cả mật khẩu đúng: trả `429 login-locked` kèm header `Retry-After` (giây, làm tròn lên).
4. **Đồng thời**: `INSERT ... ON CONFLICT DO NOTHING` rồi `SELECT ... FOR UPDATE`. Các request của cùng một cặp xếp hàng, bộ đếm không mất cập nhật.
5. **Không mất bộ đếm khi rollback**: use case trả kết quả (`Success`, `InvalidCredentials`, `Locked`) thay vì ném exception. Transaction commit lần sai; controller mới đổi kết quả thành lỗi HTTP.
6. *(Cách tin header của Nginx: xem [ADR-0005](0005-nginx-single-origin-in-dev.md).)* **IP lấy từ kết nối** (`remoteAddr`), không đọc `X-Forwarded-For`: header đó ai cũng tự đặt được để né khóa. Khi có Nginx phía trước (giai đoạn A) thì chỉ tin header do Nginx đặt, cấu hình lúc đó.
7. Đăng nhập sai và email không tồn tại trả **cùng một** `401 invalid-credentials`, và tốn **cùng thời gian** (so mật khẩu với một hash giả) (G8.02 mục 3.3).

## Hệ quả

- (+) Không thêm hạ tầng; luật thuần Java, test không cần database.
- (+) Kẻ xấu không khóa được người khác.
- (−) Botnet và credential stuffing vẫn lọt. Chấp nhận ở bản 1; ghi vào backlog: rate limit theo IP ở Nginx, kiểm mật khẩu đã lộ, giám sát tỷ lệ thất bại toàn hệ thống.
- (−) Mỗi lần đăng nhập ghi database một hoặc hai câu, kể cả khi thành công (xóa dòng).
- (−) Dòng của các cặp không bao giờ đăng nhập đúng nằm lại trong bảng. Ít và nhỏ; dọn định kỳ khi có job nền.
- Cách kiểm chứng:
  - Unit test `LoginAttemptsTest`: sai 4 lần chưa khóa, lần 5 khóa đúng 15 phút, lần thứ 5 đúng lúc hết khung không khóa, hết khóa thì đếm lại.
  - Unit test `LogInServiceTest`: đang khóa thì mật khẩu đúng cũng bị từ chối và không kiểm mật khẩu; IP khác vẫn đăng nhập được.
  - IT `AuthApiIT`: qua HTTP, sai 5 lần → `429` + `Retry-After: 900`, chứng minh bộ đếm đã commit dù request trả lỗi.

## Khi nào xem lại

- Bản 2 có Redis: chuyển bộ đếm sang Redis (G9.04 mục 20.3: login **fail-closed** khi Redis lỗi), thêm rate limit theo IP ở Nginx.
- Thấy dấu hiệu credential stuffing (tỷ lệ đăng nhập sai toàn hệ thống tăng vọt): thêm kiểm mật khẩu đã lộ (Pwned Passwords, k-anonymity) hoặc CAPTCHA sau vài lần sai.
- Có MFA: nới lỏng khóa.
