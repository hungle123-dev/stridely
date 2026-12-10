package com.stridely.catalog.application.query;

import com.stridely.catalog.domain.model.Gender;

/**
 * Bộ lọc danh sách sản phẩm (US-01). Trường {@code null} nghĩa là không lọc theo trường đó.
 *
 * @param categorySlug gồm cả các danh mục con
 * @param size chỉ lấy sản phẩm còn ít nhất một biến thể size này còn hàng
 * @param color như {@code size}; khi có cả hai thì phải là cùng một biến thể
 * @param minPrice so với {@code priceFrom}, đơn vị đồng
 * @param maxPrice so với {@code priceFrom}, đơn vị đồng
 * @param nameContains tìm trong tên, không phân biệt hoa thường
 */
public record ProductFilter(
        String categorySlug,
        Gender gender,
        String size,
        String color,
        Long minPrice,
        Long maxPrice,
        String nameContains) {

    public ProductFilter {
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("minPrice (%d) lớn hơn maxPrice (%d)".formatted(minPrice, maxPrice));
        }
    }
}
