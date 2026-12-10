package com.stridely.users.domain.exception;

import java.time.Duration;
import java.util.Objects;

/** Cặp (email, IP) đang bị khóa vì sai quá nhiều lần (ADR-0004). */
public final class LoginLockedException extends UsersException {

    private final Duration retryAfter;

    public LoginLockedException(Duration retryAfter) {
        super("Login locked for " + retryAfter);
        this.retryAfter = Objects.requireNonNull(retryAfter, "retryAfter");
    }

    public Duration retryAfter() {
        return retryAfter;
    }
}
