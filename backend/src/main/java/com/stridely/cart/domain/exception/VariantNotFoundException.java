package com.stridely.cart.domain.exception;

import com.stridely.cart.domain.model.VariantId;

/** Không có biến thể đang bán với ID này: không tồn tại, hoặc sản phẩm của nó chưa bán hay đã ẩn. */
public final class VariantNotFoundException extends CartException {

    private final VariantId variantId;

    public VariantNotFoundException(VariantId variantId) {
        super("Variant not found: " + variantId.value());
        this.variantId = variantId;
    }

    public VariantId variantId() {
        return variantId;
    }
}
