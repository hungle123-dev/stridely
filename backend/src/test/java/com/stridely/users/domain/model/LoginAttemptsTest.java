package com.stridely.users.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Ranh giới của ADR-0004: lần sai thứ 4 và 5, hết khung 15 phút, hết khóa. */
class LoginAttemptsTest {

    static final Email EMAIL = new Email("an@example.com");
    static final String IP = "203.0.113.7";
    static final Instant T0 = Instant.parse("2026-12-10T08:00:00Z");

    @Test
    @DisplayName("US-03: sai 4 lần chưa khóa")
    void four_failures_do_not_lock() {
        var attempts = failedTimes(4);

        assertThat(attempts.lockRemaining(T0.plusSeconds(5))).isEmpty();
    }

    @Test
    @DisplayName("US-03: sai lần thứ 5 trong 15 phút thì khóa 15 phút")
    void fifth_failure_within_the_window_locks_for_15_minutes() {
        var attempts = failedTimes(4);

        attempts.recordFailure(T0.plusSeconds(60));

        assertThat(attempts.lockRemaining(T0.plusSeconds(60))).contains(Duration.ofMinutes(15));
        assertThat(attempts.lockRemaining(T0.plusSeconds(60).plus(Duration.ofMinutes(14))))
                .contains(Duration.ofMinutes(1));
    }

    @Test
    @DisplayName("US-03: hết khóa đúng 15 phút sau lần sai thứ 5")
    void lock_ends_exactly_15_minutes_after_the_fifth_failure() {
        var attempts = failedTimes(5);
        var fifthFailureAt = T0.plusSeconds(4);

        assertThat(attempts.lockRemaining(fifthFailureAt.plus(LoginAttempts.LOCK)))
                .isEmpty();
    }

    @Test
    @DisplayName("sai rải rác quá khung 15 phút thì không bao giờ khóa")
    void failures_spread_beyond_the_window_never_lock() {
        var attempts = failedTimes(4);

        // Lần thứ 5 tới đúng lúc khung 15 phút kết thúc: bắt đầu khung mới, đếm lại từ 1
        attempts.recordFailure(T0.plus(LoginAttempts.WINDOW));

        assertThat(attempts.failures()).isEqualTo(1);
        assertThat(attempts.lockRemaining(T0.plus(LoginAttempts.WINDOW))).isEmpty();
    }

    @Test
    @DisplayName("hết khóa rồi sai thêm thì đếm lại từ 1")
    void after_the_lock_expires_one_more_failure_starts_over() {
        var attempts = failedTimes(5);
        var afterLock = T0.plusSeconds(4).plus(LoginAttempts.LOCK);

        attempts.recordFailure(afterLock);

        assertThat(attempts.failures()).isEqualTo(1);
        assertThat(attempts.lockRemaining(afterLock)).isEmpty();
    }

    /** Sai {@code count} lần, mỗi giây một lần, bắt đầu từ T0. */
    private static LoginAttempts failedTimes(int count) {
        var attempts = LoginAttempts.create(EMAIL, IP, T0);
        for (int i = 0; i < count; i++) {
            attempts.recordFailure(T0.plusSeconds(i));
        }
        return attempts;
    }
}
