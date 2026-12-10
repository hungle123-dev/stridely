package com.stridely.cart.domain.exception;

import com.stridely.cart.domain.model.VariantId;

/** Tồn kho của biến thể không đủ cho số lượng khách muốn đặt vào giỏ. */
public final class OutOfStockException extends CartException {

    private final VariantId variantId;

    public OutOfStockException(VariantId variantId) {
        super("Not enough stock for variant " + variantId.value());
        this.variantId = variantId;
    }

    public VariantId variantId() {
        return variantId;
    }
}
