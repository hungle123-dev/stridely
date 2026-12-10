package com.stridely.catalog.application.query;

import com.stridely.catalog.domain.model.Gender;

/** Test chỉ ghi điều kiện mình quan tâm: {@code aProductFilter().withSize("42").build()}. */
public final class ProductFilterBuilder {

    private String categorySlug;
    private Gender gender;
    private String size;
    private String color;
    private Long minPrice;
    private Long maxPrice;
    private String nameContains;

    private ProductFilterBuilder() {}

    public static ProductFilterBuilder aProductFilter() {
        return new ProductFilterBuilder();
    }

    public static ProductFilter noFilter() {
        return aProductFilter().build();
    }

    public ProductFilterBuilder withCategory(String categorySlug) {
        this.categorySlug = categorySlug;
        return this;
    }

    public ProductFilterBuilder withGender(Gender gender) {
        this.gender = gender;
        return this;
    }

    public ProductFilterBuilder withSize(String size) {
        this.size = size;
        return this;
    }

    public ProductFilterBuilder withColor(String color) {
        this.color = color;
        return this;
    }

    public ProductFilterBuilder withPriceBetween(long minPrice, long maxPrice) {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        return this;
    }

    public ProductFilterBuilder withNameContaining(String text) {
        this.nameContains = text;
        return this;
    }

    public ProductFilter build() {
        return new ProductFilter(categorySlug, gender, size, color, minPrice, maxPrice, nameContains);
    }
}
