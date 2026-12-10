package com.stridely.catalog;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * API công khai của catalog cho module khác (docs/coding-conventions.md mục 6). Chỉ nhận và trả record của chính nó,
 * không lộ model bên trong.
 */
public interface CatalogApi {

    /** Biến thể của sản phẩm đang bán ({@code ACTIVE}); ID không tồn tại hoặc thuộc sản phẩm ẩn thì không có mặt. */
    List<VariantSnapshot> findVariants(Collection<UUID> variantIds);

    /**
     * @param price giá bán hiện tại, VND
     * @param onHand tồn kho hiện tại
     */
    record VariantSnapshot(
            UUID id,
            String sku,
            String productName,
            String productSlug,
            String size,
            String color,
            long price,
            int onHand) {}
}
