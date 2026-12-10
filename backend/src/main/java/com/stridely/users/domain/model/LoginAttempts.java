package com.stridely.users.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Đăng nhập sai của một cặp (email, IP) (US-03, ADR-0004): sai {@value #MAX_FAILURES} lần trong {@link #WINDOW} thì
 * cặp đó bị khóa trong {@link #LOCK}.
 *
 * <p>Khóa theo cặp chứ không theo email: kẻ xấu gõ sai cố ý chỉ khóa được chính IP của họ, chủ tài khoản đăng nhập từ
 * máy khác vẫn bình thường (G8.02 mục 3.4).
 */
public final class LoginAttempts {

    public static final int MAX_FAILURES = 5;
    public static final Duration WINDOW = Duration.ofMinutes(15);
    public static final Duration LOCK = Duration.ofMinutes(15);

    private final Email email;
    private final String clientIp;
    private int failures;
    private Instant windowStartedAt;
    private Instant lockedUntil;

    private LoginAttempts(Email email, String clientIp, int failures, Instant windowStartedAt, Instant lockedUntil) {
        this.email = Objects.requireNonNull(email, "email");
        this.clientIp = Objects.requireNonNull(clientIp, "clientIp");
        this.failures = failures;
        this.windowStartedAt = Objects.requireNonNull(windowStartedAt, "windowStartedAt");
        this.lockedUntil = lockedUntil;
    }

    /** Cặp chưa sai lần nào. */
    public static LoginAttempts create(Email email, String clientIp, Instant now) {
        return new LoginAttempts(email, clientIp, 0, now, null);
    }

    public static LoginAttempts restore(
            Email email, String clientIp, int failures, Instant windowStartedAt, Instant lockedUntil) {
        return new LoginAttempts(email, clientIp, failures, windowStartedAt, lockedUntil);
    }

    /** Còn bị khóa bao lâu; rỗng nếu được thử đăng nhập. */
    public Optional<Duration> lockRemaining(Instant now) {
        if (lockedUntil != null && now.isBefore(lockedUntil)) {
            return Optional.of(Duration.between(now, lockedUntil));
        }
        return Optional.empty();
    }

    /**
     * Ghi một lần sai. Lần sai đầu tiên sau khi khung {@link #WINDOW} đã qua thì bắt đầu khung mới, nên các lần sai rải
     * rác (mỗi ngày một lần) không bao giờ dẫn tới khóa.
     */
    public void recordFailure(Instant now) {
        if (!now.isBefore(windowStartedAt.plus(WINDOW))) {
            failures = 0;
            windowStartedAt = now;
            lockedUntil = null;
        }
        failures++;
        if (failures >= MAX_FAILURES) {
            lockedUntil = now.plus(LOCK);
        }
    }

    public Email email() {
        return email;
    }

    public String clientIp() {
        return clientIp;
    }

    public int failures() {
        return failures;
    }

    public Instant windowStartedAt() {
        return windowStartedAt;
    }

    public Optional<Instant> lockedUntil() {
        return Optional.ofNullable(lockedUntil);
    }

    /** Định danh là cặp (email, IP). */
    @Override
    public boolean equals(Object o) {
        return o instanceof LoginAttempts other && email.equals(other.email) && clientIp.equals(other.clientIp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, clientIp);
    }
}
