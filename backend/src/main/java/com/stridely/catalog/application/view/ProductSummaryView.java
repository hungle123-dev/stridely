package com.stridely.catalog.application.view;

/**
 * Chỉ cho biết còn hay hết hàng, không lộ số tồn kho.
 *
 * @param priceFrom giá thấp nhất trong các biến thể, đơn vị đồng
 * @param inStock còn ít nhất một biến thể còn hàng
 */
public record ProductSummaryView(
        String slug,
        String name,
        String gender,
        String categorySlug,
        String categoryName,
        long priceFrom,
        boolean inStock) {}
