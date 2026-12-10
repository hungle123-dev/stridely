package com.stridely.cart.domain.exception;

import com.stridely.cart.domain.model.Cart;

/** Giỏ đã đủ {@value Cart#MAX_ITEMS} dòng, không thêm được biến thể mới. */
public final class CartFullException extends CartException {

    public CartFullException() {
        super("Cart already has " + Cart.MAX_ITEMS + " items");
    }
}
