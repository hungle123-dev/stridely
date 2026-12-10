package com.stridely.users.domain.model;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Email đã chuẩn hóa: bỏ khoảng trắng hai đầu, chữ thường. "An@Example.com" và "an@example.com" là một tài khoản.
 *
 * <p>Chỉ kiểm hình dạng tối thiểu; email có thật hay không chỉ biết được khi gửi thư xác minh (ngoài phạm vi bản 1).
 */
public record Email(String value) {

    public static final int MAX_LENGTH = 254;

    // Chỉ chặn thứ rõ ràng không phải email; kiểm kỹ hơn là việc của @Email ở adapter web
    private static final Pattern SHAPE = Pattern.compile("[^@\\s]+@[^@\\s]+");

    public Email {
        Objects.requireNonNull(value, "value");
        value = value.strip().toLowerCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH || !SHAPE.matcher(value).matches()) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
