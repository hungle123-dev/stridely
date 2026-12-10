package com.stridely.users.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.TestcontainersConfiguration;
import com.stridely.users.domain.model.Email;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Bộ đếm đăng nhập sai trên PostgreSQL thật; mỗi test rollback sau khi chạy. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, LoginAttemptsPersistenceAdapter.class})
class LoginAttemptsPersistenceAdapterIT {

    static final Email EMAIL = new Email("an@example.com");
    static final String IP = "203.0.113.7";
    static final Instant T0 = Instant.parse("2026-12-10T08:00:00Z");

    @Autowired
    LoginAttemptsPersistenceAdapter adapter;

    @Test
    @DisplayName("cặp chưa có dòng thì tạo mới với 0 lần sai")
    void creates_a_row_for_a_new_pair() {
        var attempts = adapter.lockFor(EMAIL, IP, T0);

        assertThat(attempts.failures()).isZero();
        assertThat(attempts.windowStartedAt()).isEqualTo(T0);
        assertThat(attempts.lockedUntil()).isEmpty();
    }

    @Test
    @DisplayName("lưu lần sai và khóa rồi đọc lại ra đúng trạng thái")
    void saves_failures_and_lock() {
        var attempts = adapter.lockFor(EMAIL, IP, T0);
        for (int i = 0; i < 5; i++) {
            attempts.recordFailure(T0);
        }

        adapter.save(attempts);

        var reloaded = adapter.lockFor(EMAIL, IP, T0.plusSeconds(1));
        assertThat(reloaded.failures()).isEqualTo(5);
        assertThat(reloaded.lockedUntil()).isEqualTo(attempts.lockedUntil());
    }

    @Test
    @DisplayName("xóa thì lần sau bắt đầu lại từ 0; cặp khác không bị ảnh hưởng")
    void delete_resets_only_that_pair() {
        var attempts = adapter.lockFor(EMAIL, IP, T0);
        attempts.recordFailure(T0);
        adapter.save(attempts);
        var otherIp = adapter.lockFor(EMAIL, "198.51.100.1", T0);
        otherIp.recordFailure(T0);
        adapter.save(otherIp);

        adapter.delete(EMAIL, IP);

        assertThat(adapter.lockFor(EMAIL, IP, T0).failures()).isZero();
        assertThat(adapter.lockFor(EMAIL, "198.51.100.1", T0).failures()).isEqualTo(1);
    }
}
