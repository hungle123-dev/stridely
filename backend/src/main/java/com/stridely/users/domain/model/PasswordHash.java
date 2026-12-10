package com.stridely.users.domain.model;

import java.util.Objects;

/** Hash Argon2id của mật khẩu, dạng chuỗi tự mô tả ({@code $argon2id$v=19$m=19456,t=2,p=1$...}). */
public record PasswordHash(String value) {

    public PasswordHash {
        Objects.requireNonNull(value, "value");
    }

    /** Không bao giờ in hash ra log. */
    @Override
    public String toString() {
        return "PasswordHash[***]";
    }
}
