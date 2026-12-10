package com.stridely.users.application.port.out;

import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.LoginAttempts;
import java.time.Instant;

public interface LoginAttemptsRepository {

    /**
     * Lấy và khóa dòng của cặp (email, IP) tới hết transaction, tạo mới nếu chưa có. Các lần đăng nhập song song của
     * cùng cặp phải xếp hàng, nếu không bộ đếm mất cập nhật và kẻ dò thử được quá 5 lần.
     */
    LoginAttempts lockFor(Email email, String clientIp, Instant now);

    void save(LoginAttempts attempts);

    void delete(Email email, String clientIp);
}
