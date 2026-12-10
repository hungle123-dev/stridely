package com.stridely.cart.adapter.in.web;

import com.stridely.cart.application.command.MergeCartCommand;
import com.stridely.cart.domain.model.Cart;
import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/** Body của {@code POST /api/v1/cart/merge}: giỏ tạm frontend lưu ở trình duyệt khi khách chưa đăng nhập. */
record MergeCartRequest(@NotNull @Size(max = Cart.MAX_ITEMS) List<@NotNull @Valid GuestItemRequest> items) {

    MergeCartCommand toCommand(CustomerId customerId) {
        return new MergeCartCommand(
                customerId,
                items.stream()
                        .map(item -> new MergeCartCommand.GuestItem(new VariantId(item.variantId()), item.quantity()))
                        .toList());
    }

    record GuestItemRequest(
            @NotNull UUID variantId,
            @NotNull @Min(1) @Max(CartItem.MAX_QUANTITY) Integer quantity) {}
}
