package com.stridely.cart.application.view;

import java.util.List;
import java.util.UUID;

/**
 * Giỏ để hiển thị: giá là giá hiện tại của catalog, chưa chốt; chỉ đặt hàng mới chốt giá (US-05).
 *
 * @param subtotal tổng tiền các dòng, VND
 */
public record CartView(List<Line> lines, long subtotal) {

    public CartView {
        lines = List.copyOf(lines);
    }

    public static CartView of(List<Line> lines) {
        return new CartView(lines, lines.stream().mapToLong(Line::lineTotal).sum());
    }

    /**
     * @param unitPrice VND
     * @param inStock tồn kho đủ cho số lượng của dòng; {@code false} khi hàng vừa bán bớt sau lúc khách thêm vào giỏ
     */
    public record Line(
            UUID variantId,
            String sku,
            String productName,
            String productSlug,
            String size,
            String color,
            long unitPrice,
            int quantity,
            boolean inStock) {

        public long lineTotal() {
            return unitPrice * quantity;
        }
    }
}
