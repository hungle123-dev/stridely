package com.stridely.catalog.application.service;

import com.stridely.catalog.CatalogApi;
import com.stridely.catalog.application.port.out.VariantViewPort;
import com.stridely.shared.application.ReadOnlyUseCase;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@ReadOnlyUseCase
class CatalogApiService implements CatalogApi {

    private final VariantViewPort variants;

    CatalogApiService(VariantViewPort variants) {
        this.variants = variants;
    }

    @Override
    public List<VariantSnapshot> findVariants(Collection<UUID> variantIds) {
        return variants.findByIds(variantIds).stream()
                .map(v -> new VariantSnapshot(
                        v.id(), v.sku(), v.productName(), v.productSlug(), v.size(), v.color(), v.price(), v.onHand()))
                .toList();
    }
}
