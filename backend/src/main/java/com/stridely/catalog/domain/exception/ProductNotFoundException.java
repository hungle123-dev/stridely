package com.stridely.catalog.domain.exception;

/** Không có sản phẩm khách xem được với slug này: không tồn tại, chưa bán ({@code DRAFT}) hoặc đã ẩn. */
public final class ProductNotFoundException extends CatalogException {

    private final String slug;

    public ProductNotFoundException(String slug) {
        super("Product not found: " + slug);
        this.slug = slug;
    }

    public String slug() {
        return slug;
    }
}
