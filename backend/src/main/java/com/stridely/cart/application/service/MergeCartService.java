package com.stridely.cart.application.service;

import com.stridely.cart.application.command.MergeCartCommand;
import com.stridely.cart.application.command.MergeCartCommand.GuestItem;
import com.stridely.cart.application.port.in.MergeCartUseCase;
import com.stridely.cart.application.port.out.CartRepository;
import com.stridely.cart.application.port.out.VariantCatalogPort;
import com.stridely.shared.application.UseCase;
import java.time.Clock;

@UseCase
class MergeCartService implements MergeCartUseCase {

    private final CartRepository carts;
    private final VariantCatalogPort catalog;
    private final Clock clock;

    MergeCartService(CartRepository carts, VariantCatalogPort catalog, Clock clock) {
        this.carts = carts;
        this.catalog = catalog;
        this.clock = clock;
    }

    @Override
    public void merge(MergeCartCommand command) {
        var variants = catalog.findByIds(
                command.items().stream().map(GuestItem::variantId).toList());
        var now = clock.instant();
        var cart = carts.lockFor(command.customerId(), now);
        for (var item : command.items()) {
            var variant = variants.get(item.variantId());
            // Biến thể không còn bán (sản phẩm đã ẩn) thì bỏ qua, như dòng hết hàng
            if (variant != null) {
                cart.merge(item.variantId(), item.quantity(), variant.onHand(), now);
            }
        }
        carts.save(cart);
    }
}
