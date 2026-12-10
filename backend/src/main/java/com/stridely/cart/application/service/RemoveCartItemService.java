package com.stridely.cart.application.service;

import com.stridely.cart.application.command.RemoveCartItemCommand;
import com.stridely.cart.application.port.in.RemoveCartItemUseCase;
import com.stridely.cart.application.port.out.CartRepository;
import com.stridely.shared.application.UseCase;
import java.time.Clock;

@UseCase
class RemoveCartItemService implements RemoveCartItemUseCase {

    private final CartRepository carts;
    private final Clock clock;

    RemoveCartItemService(CartRepository carts, Clock clock) {
        this.carts = carts;
        this.clock = clock;
    }

    @Override
    public void remove(RemoveCartItemCommand command) {
        var now = clock.instant();
        var cart = carts.lockFor(command.customerId(), now);
        cart.remove(command.variantId(), now);
        carts.save(cart);
    }
}
