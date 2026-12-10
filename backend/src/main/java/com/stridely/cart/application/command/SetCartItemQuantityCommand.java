package com.stridely.cart.application.command;

import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import java.util.Objects;

/**
 * Đặt số lượng tuyệt đối của một biến thể trong giỏ (US-04). Tự kiểm hợp lệ: adapter web đã kiểm và trả {@code 422}
 * trước, nên vi phạm ở đây là lỗi lập trình.
 */
public record SetCartItemQuantityCommand(CustomerId customerId, VariantId variantId, int quantity) {

    public SetCartItemQuantityCommand {
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(variantId, "variantId");
        if (quantity < 1 || quantity > CartItem.MAX_QUANTITY) {
            throw new IllegalArgumentException("Số lượng phải từ 1 đến " + CartItem.MAX_QUANTITY + ": " + quantity);
        }
    }
}
