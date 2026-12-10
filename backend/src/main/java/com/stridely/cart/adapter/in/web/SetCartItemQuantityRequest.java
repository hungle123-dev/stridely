package com.stridely.cart.adapter.in.web;

import com.stridely.cart.application.command.SetCartItemQuantityCommand;
import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Body của {@code PUT /api/v1/cart/items/{variantId}}: số lượng tuyệt đối, không phải "thêm bao nhiêu". */
record SetCartItemQuantityRequest(
        @NotNull @Min(1) @Max(CartItem.MAX_QUANTITY) Integer quantity) {

    SetCartItemQuantityCommand toCommand(CustomerId customerId, VariantId variantId) {
        return new SetCartItemQuantityCommand(customerId, variantId, quantity);
    }
}
