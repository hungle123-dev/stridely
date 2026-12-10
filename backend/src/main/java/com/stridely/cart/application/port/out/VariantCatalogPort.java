package com.stridely.cart.application.port.out;

import com.stridely.cart.domain.model.VariantId;
import java.util.Collection;
import java.util.Map;

/** Cart hỏi catalog về biến thể bằng ngôn ngữ của cart (ACL, docs/architecture.md mục 4.1). */
public interface VariantCatalogPort {

    /** Chỉ biến thể của sản phẩm đang bán; ID không có trong kết quả là không tồn tại hoặc đã ẩn. */
    Map<VariantId, CatalogVariant> findByIds(Collection<VariantId> ids);

    /**
     * @param price giá bán hiện tại, VND
     * @param onHand tồn kho hiện tại
     */
    record CatalogVariant(
            VariantId id,
            String sku,
            String productName,
            String productSlug,
            String size,
            String color,
            long price,
            int onHand) {}
}
