package com.stridely.cart.application.service;

import com.stridely.cart.application.port.in.FindCartsQuery;
import com.stridely.cart.application.port.out.CartViewPort;
import com.stridely.cart.application.port.out.VariantCatalogPort;
import com.stridely.cart.application.view.CartView;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.shared.application.ReadOnlyUseCase;

@ReadOnlyUseCase
class FindCartsService implements FindCartsQuery {

    private final CartViewPort carts;
    private final VariantCatalogPort catalog;

    FindCartsService(CartViewPort carts, VariantCatalogPort catalog) {
        this.carts = carts;
        this.catalog = catalog;
    }

    @Override
    public CartView ofCustomer(CustomerId customerId) {
        var items = carts.findItems(customerId);
        var variants = catalog.findByIds(
                items.stream().map(CartViewPort.Item::variantId).toList());
        // Dòng của sản phẩm vừa bị ẩn không hiện: khách không mua được nữa. Dòng vẫn nằm trong database, và hiện lại
        // nếu
        // sản phẩm được bán lại.
        var lines = items.stream()
                .filter(item -> variants.containsKey(item.variantId()))
                .map(item -> {
                    var variant = variants.get(item.variantId());
                    return new CartView.Line(
                            item.variantId().value(),
                            variant.sku(),
                            variant.productName(),
                            variant.productSlug(),
                            variant.size(),
                            variant.color(),
                            variant.price(),
                            item.quantity(),
                            variant.onHand() >= item.quantity());
                })
                .toList();
        return CartView.of(lines);
    }
}
