package com.stridely.cart.application.command;

import com.stridely.cart.domain.model.Cart;
import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import java.util.List;
import java.util.Objects;

/**
 * Gộp giỏ tạm của trình duyệt vào giỏ tài khoản ngay sau khi đăng nhập (US-04). Giỏ tạm có tối đa
 * {@value Cart#MAX_ITEMS} dòng, như giỏ thật.
 */
public record MergeCartCommand(CustomerId customerId, List<GuestItem> items) {

    public MergeCartCommand {
        Objects.requireNonNull(customerId, "customerId");
        items = List.copyOf(items);
        if (items.size() > Cart.MAX_ITEMS) {
            throw new IllegalArgumentException("Giỏ tạm có tối đa " + Cart.MAX_ITEMS + " dòng: " + items.size());
        }
    }

    public record GuestItem(VariantId variantId, int quantity) {

        public GuestItem {
            Objects.requireNonNull(variantId, "variantId");
            if (quantity < 1 || quantity > CartItem.MAX_QUANTITY) {
                throw new IllegalArgumentException("Số lượng phải từ 1 đến " + CartItem.MAX_QUANTITY + ": " + quantity);
            }
        }
    }
}
