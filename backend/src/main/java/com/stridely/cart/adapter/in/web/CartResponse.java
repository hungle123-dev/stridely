package com.stridely.cart.adapter.in.web;

import com.stridely.cart.application.view.CartView;
import com.stridely.shared.adapter.in.web.MoneyResponse;
import java.util.List;
import java.util.UUID;

/** Giỏ, trả cho mọi endpoint của giỏ để frontend thay cả giỏ trong cache sau mỗi lần sửa (docs/api.md mục 2.3). */
record CartResponse(List<CartItemResponse> items, MoneyResponse subtotal) {

    static CartResponse from(CartView view) {
        return new CartResponse(
                view.lines().stream().map(CartItemResponse::from).toList(), MoneyResponse.vnd(view.subtotal()));
    }

    /** @param inStock tồn kho đủ cho số lượng của dòng; không trả số tồn kho */
    record CartItemResponse(
            UUID variantId,
            String sku,
            String productName,
            String productSlug,
            String size,
            String color,
            MoneyResponse unitPrice,
            int quantity,
            MoneyResponse lineTotal,
            boolean inStock) {

        static CartItemResponse from(CartView.Line line) {
            return new CartItemResponse(
                    line.variantId(),
                    line.sku(),
                    line.productName(),
                    line.productSlug(),
                    line.size(),
                    line.color(),
                    MoneyResponse.vnd(line.unitPrice()),
                    line.quantity(),
                    MoneyResponse.vnd(line.lineTotal()),
                    line.inStock());
        }
    }
}
