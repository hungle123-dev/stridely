package com.stridely.cart.domain.model;

import java.time.Instant;
import java.util.Objects;

/** Một dòng giỏ: một biến thể và số lượng từ 1 đến {@value #MAX_QUANTITY}. Chỉ {@link Cart} được đổi số lượng. */
public final class CartItem {

    /** Mỗi biến thể tối đa 10 đôi: đủ cho khách lẻ, chặn một người gom hết hàng vào giỏ. */
    public static final int MAX_QUANTITY = 10;

    private final VariantId variantId;
    private final Instant addedAt;
    private int quantity;

    private CartItem(VariantId variantId, int quantity, Instant addedAt) {
        this.variantId = Objects.requireNonNull(variantId, "variantId");
        this.addedAt = Objects.requireNonNull(addedAt, "addedAt");
        changeQuantity(quantity);
    }

    static CartItem create(VariantId variantId, int quantity, Instant now) {
        return new CartItem(variantId, quantity, now);
    }

    public static CartItem restore(VariantId variantId, int quantity, Instant addedAt) {
        return new CartItem(variantId, quantity, addedAt);
    }

    void changeQuantity(int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Số lượng phải từ 1 đến " + MAX_QUANTITY + ": " + quantity);
        }
        this.quantity = quantity;
    }

    public VariantId variantId() {
        return variantId;
    }

    public int quantity() {
        return quantity;
    }

    public Instant addedAt() {
        return addedAt;
    }

    /** Định danh là biến thể: trong một giỏ, mỗi biến thể một dòng. */
    @Override
    public boolean equals(Object o) {
        return o instanceof CartItem other && variantId.equals(other.variantId);
    }

    @Override
    public int hashCode() {
        return variantId.hashCode();
    }
}
