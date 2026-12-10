package com.stridely.cart.application.command;

import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import java.util.Objects;

public record RemoveCartItemCommand(CustomerId customerId, VariantId variantId) {

    public RemoveCartItemCommand {
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(variantId, "variantId");
    }
}
