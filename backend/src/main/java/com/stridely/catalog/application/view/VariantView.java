package com.stridely.catalog.application.view;

import java.util.UUID;

/**
 * Một biến thể kèm sản phẩm và tồn kho, cho module khác hỏi qua {@code CatalogApi}.
 *
 * @param price VND
 */
public record VariantView(
        UUID id,
        String sku,
        String productName,
        String productSlug,
        String size,
        String color,
        long price,
        int onHand) {}
