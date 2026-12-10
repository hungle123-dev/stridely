package com.stridely.catalog.adapter.in.web;

import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.shared.adapter.in.web.MoneyResponse;

record ProductSummaryResponse(
        String slug,
        String name,
        String gender,
        ProductCategoryResponse category,
        MoneyResponse priceFrom,
        boolean inStock) {

    static ProductSummaryResponse from(ProductSummaryView view) {
        return new ProductSummaryResponse(
                view.slug(),
                view.name(),
                view.gender(),
                new ProductCategoryResponse(view.categorySlug(), view.categoryName()),
                MoneyResponse.vnd(view.priceFrom()),
                view.inStock());
    }
}
