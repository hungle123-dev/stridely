package com.stridely.catalog.application.view;

import java.util.List;
import java.util.UUID;

/**
 * Trang chi tiết sản phẩm (US-02). Như danh sách, chỉ cho biết từng biến thể còn hay hết hàng, không lộ số tồn kho.
 *
 * @param variants ít nhất một: sản phẩm không có biến thể thì khách không xem được
 * @param images theo thứ tự hiển thị; có thể rỗng
 */
public record ProductDetailView(
        String slug,
        String name,
        String description,
        String gender,
        String categorySlug,
        String categoryName,
        List<Variant> variants,
        List<Image> images) {

    public ProductDetailView {
        variants = List.copyOf(variants);
        images = List.copyOf(images);
        if (variants.isEmpty()) {
            throw new IllegalArgumentException("Sản phẩm " + slug + " không có biến thể nào");
        }
    }

    /** Giá thấp nhất trong các biến thể, tính như {@code priceFrom} của danh sách. */
    public long priceFrom() {
        return variants.stream().mapToLong(Variant::price).min().orElseThrow();
    }

    /** @param price đơn vị đồng */
    public record Variant(UUID id, String sku, String size, String color, long price, boolean inStock) {}

    /** @param color màu của biến thể mà ảnh thể hiện; {@code null} là ảnh chung */
    public record Image(String url, String color) {}
}
