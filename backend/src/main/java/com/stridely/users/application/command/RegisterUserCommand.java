package com.stridely.users.application.command;

import com.stridely.users.domain.model.Email;
import java.util.Objects;

/**
 * Đăng ký (US-03). Tự kiểm hợp lệ: adapter web đã kiểm và trả {@code 422} trước, nên vi phạm ở đây là lỗi lập trình.
 *
 * @param password mật khẩu gốc, {@value #MIN_PASSWORD_LENGTH} đến {@value #MAX_PASSWORD_LENGTH} ký tự. Không bắt chữ
 *     hoa, số hay ký tự đặc biệt: luật thành phần không làm mật khẩu mạnh hơn (NIST SP 800-63B). Giới hạn trên chặn
 *     việc gửi mật khẩu cực dài để bắt server băm tốn tài nguyên.
 */
public record RegisterUserCommand(Email email, String password, String fullName) {

    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 128;

    public RegisterUserCommand {
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(fullName, "fullName");
        Objects.requireNonNull(password, "password");
        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Mật khẩu phải từ " + MIN_PASSWORD_LENGTH + " đến " + MAX_PASSWORD_LENGTH + " ký tự");
        }
    }

    /** Record tự sinh toString có cả mật khẩu; ghi đè để không bao giờ lọt vào log. */
    @Override
    public String toString() {
        return "RegisterUserCommand[email=" + email + ", fullName=" + fullName + ", password=***]";
    }
}
