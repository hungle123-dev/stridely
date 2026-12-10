package com.stridely.users.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Tài khoản (aggregate root). Bản 1 chưa có hành vi sửa: tạo bằng {@link #register}, đọc lại bằng {@link #restore}.
 */
public final class User {

    public static final int MAX_FULL_NAME_LENGTH = 100;

    private final UserId id;
    private final Email email;
    private final PasswordHash passwordHash;
    private final String fullName;
    private final Role role;
    private final Instant createdAt;
    private final Long version;

    private User(
            UserId id,
            Email email,
            PasswordHash passwordHash,
            String fullName,
            Role role,
            Instant createdAt,
            Long version) {
        this.id = Objects.requireNonNull(id, "id");
        this.email = Objects.requireNonNull(email, "email");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.fullName = requireFullName(fullName);
        this.role = Objects.requireNonNull(role, "role");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.version = version;
    }

    /** Khách tự đăng ký luôn là {@link Role#CUSTOMER}; admin chỉ tạo bằng script vận hành. */
    public static User register(UserId id, Email email, PasswordHash passwordHash, String fullName, Instant now) {
        return new User(id, email, passwordHash, fullName, Role.CUSTOMER, now, null);
    }

    /** Dựng lại từ dữ liệu đã lưu; chỉ adapter persistence gọi. */
    public static User restore(
            UserId id,
            Email email,
            PasswordHash passwordHash,
            String fullName,
            Role role,
            Instant createdAt,
            long version) {
        return new User(id, email, passwordHash, fullName, role, createdAt, version);
    }

    private static String requireFullName(String fullName) {
        Objects.requireNonNull(fullName, "fullName");
        var trimmed = fullName.strip();
        if (trimmed.isEmpty() || trimmed.length() > MAX_FULL_NAME_LENGTH) {
            throw new IllegalArgumentException("Họ tên phải từ 1 đến " + MAX_FULL_NAME_LENGTH + " ký tự");
        }
        return trimmed;
    }

    public UserId id() {
        return id;
    }

    public Email email() {
        return email;
    }

    public PasswordHash passwordHash() {
        return passwordHash;
    }

    public String fullName() {
        return fullName;
    }

    public Role role() {
        return role;
    }

    public Instant createdAt() {
        return createdAt;
    }

    /** {@code null} khi chưa lưu lần nào. */
    public Long version() {
        return version;
    }

    /** Hai đối tượng cùng ID là cùng một tài khoản. */
    @Override
    public boolean equals(Object o) {
        return o instanceof User other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
