package com.stridely.cart.domain.model;

import java.util.Objects;
import java.util.UUID;

/** Chủ giỏ. Cùng giá trị với {@code UserId} của users, nhưng cart không dùng class của module khác (ADR-0001). */
public record CustomerId(UUID value) {

    public CustomerId {
        Objects.requireNonNull(value, "value");
    }
}
