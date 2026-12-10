package com.stridely.catalog.adapter.in.web;

import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.domain.model.Gender;
import com.stridely.shared.adapter.in.web.FieldViolation;
import com.stridely.shared.adapter.in.web.InvalidRequestException;
import com.stridely.shared.application.PageRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Locale;

/** Tham số query của {@code GET /api/v1/products}. Tên trường là tên tham số. */
record ProductSearchRequest(
        @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*", message = "Slug danh mục không hợp lệ.") @Size(max = 100)
        String category,

        @Pattern(regexp = "MEN|WOMEN|UNISEX|KIDS", message = "Chỉ nhận MEN, WOMEN, UNISEX, KIDS.")
        String gender,

        @Size(max = 10) String size,

        @Pattern(regexp = "[a-z]+(-[a-z]+)*", message = "Màu viết thường, ví dụ black.") @Size(max = 30)
        String color,

        @PositiveOrZero Long minPrice,
        @PositiveOrZero Long maxPrice,
        @Size(max = 100) String q,

        @Pattern(regexp = "newest|price_asc|price_desc", message = "Chỉ nhận newest, price_asc, price_desc.")
        String sort,

        @PositiveOrZero Integer page,
        @Min(1) @Max(PageRequest.MAX_LIMIT) Integer limit) {

    ProductFilter toFilter() {
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new InvalidRequestException(List.of(new FieldViolation(
                    "maxPrice", "less-than-min-price", "maxPrice phải lớn hơn hoặc bằng minPrice.")));
        }
        var parsedGender = gender == null ? null : Gender.valueOf(gender);
        return new ProductFilter(category, parsedGender, size, color, minPrice, maxPrice, q);
    }

    // @Pattern đã giới hạn giá trị, nên valueOf không thể lỗi
    ProductSort toSort() {
        return sort == null ? ProductSort.NEWEST : ProductSort.valueOf(sort.toUpperCase(Locale.ROOT));
    }

    PageRequest toPageRequest() {
        return new PageRequest(page == null ? 0 : page, limit == null ? PageRequest.DEFAULT_LIMIT : limit);
    }
}
