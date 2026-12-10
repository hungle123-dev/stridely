package com.stridely.catalog.adapter.in.web;

import com.stridely.catalog.application.view.ProductDetailView;
import com.stridely.shared.adapter.in.web.MoneyResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.UUID;

/** {@code GET /api/v1/products/{slug}}. Biến thể chỉ có {@code inStock}, không có số tồn kho (docs/api.md mục 2.2). */
record ProductDetailResponse(
        String slug,
        String name,
        String description,
        String gender,
        ProductCategoryResponse category,
        MoneyResponse priceFrom,
        List<ProductImageResponse> images,
        List<ProductVariantResponse> variants) {

    static ProductDetailResponse from(ProductDetailView view) {
        return new ProductDetailResponse(
                view.slug(),
                view.name(),
                view.description(),
                view.gender(),
                new ProductCategoryResponse(view.categorySlug(), view.categoryName()),
                MoneyResponse.vnd(view.priceFrom()),
                view.images().stream().map(ProductImageResponse::from).toList(),
                view.variants().stream().map(ProductVariantResponse::from).toList());
    }

    record ProductVariantResponse(
            UUID id, String sku, String size, String color, MoneyResponse price, boolean inStock) {

        static ProductVariantResponse from(ProductDetailView.Variant variant) {
            return new ProductVariantResponse(
                    variant.id(),
                    variant.sku(),
                    variant.size(),
                    variant.color(),
                    MoneyResponse.vnd(variant.price()),
                    variant.inStock());
        }
    }

    /** @param color {@code null} là ảnh chung cho mọi màu */
    record ProductImageResponse(
            String url, @Schema(types = {"string", "null"}) String color) {

        static ProductImageResponse from(ProductDetailView.Image image) {
            return new ProductImageResponse(image.url(), image.color());
        }
    }
}
