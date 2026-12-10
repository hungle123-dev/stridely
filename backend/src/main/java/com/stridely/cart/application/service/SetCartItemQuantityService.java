package com.stridely.cart.application.service;

import com.stridely.cart.application.command.SetCartItemQuantityCommand;
import com.stridely.cart.application.port.in.SetCartItemQuantityUseCase;
import com.stridely.cart.application.port.out.CartRepository;
import com.stridely.cart.application.port.out.VariantCatalogPort;
import com.stridely.cart.domain.exception.VariantNotFoundException;
import com.stridely.shared.application.UseCase;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

@UseCase
class SetCartItemQuantityService implements SetCartItemQuantityUseCase {

    private final CartRepository carts;
    private final VariantCatalogPort catalog;
    private final Clock clock;

    SetCartItemQuantityService(CartRepository carts, VariantCatalogPort catalog, Clock clock) {
        this.carts = carts;
        this.catalog = catalog;
        this.clock = clock;
    }

    @Override
    public void setQuantity(SetCartItemQuantityCommand command) {
        var variantId = command.variantId();
        var variant = Optional.ofNullable(catalog.findByIds(List.of(variantId)).get(variantId))
                .orElseThrow(() -> new VariantNotFoundException(variantId));
        var now = clock.instant();
        var cart = carts.lockFor(command.customerId(), now);
        cart.setQuantity(variantId, command.quantity(), variant.onHand(), now);
        carts.save(cart);
    }
}
