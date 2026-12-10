package com.stridely.cart.domain.model;

import java.util.Objects;
import java.util.UUID;

/** Biến thể (size + màu) của catalog mà một dòng giỏ trỏ tới; chỉ là ID, không có khóa ngoại (docs/erd.md). */
public record VariantId(UUID value) {

    public VariantId {
        Objects.requireNonNull(value, "value");
    }
}
