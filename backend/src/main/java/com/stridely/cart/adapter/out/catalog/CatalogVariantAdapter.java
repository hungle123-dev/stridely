package com.stridely.cart.adapter.out.catalog;

import com.stridely.cart.application.port.out.VariantCatalogPort;
import com.stridely.cart.domain.model.VariantId;
import com.stridely.catalog.CatalogApi;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption layer tới catalog (docs/coding-conventions.md mục 5.2): chỉ gọi {@link CatalogApi} và dịch sang kiểu
 * của cart. Ngày catalog tách thành service riêng, chỉ phải sửa file này.
 */
@Component
class CatalogVariantAdapter implements VariantCatalogPort {

    private final CatalogApi catalog;

    CatalogVariantAdapter(CatalogApi catalog) {
        this.catalog = catalog;
    }

    @Override
    public Map<VariantId, CatalogVariant> findByIds(Collection<VariantId> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return catalog.findVariants(ids.stream().map(VariantId::value).toList()).stream()
                .map(CatalogVariantAdapter::toCatalogVariant)
                .collect(Collectors.toMap(CatalogVariant::id, Function.identity()));
    }

    private static CatalogVariant toCatalogVariant(CatalogApi.VariantSnapshot snapshot) {
        return new CatalogVariant(
                new VariantId(snapshot.id()),
                snapshot.sku(),
                snapshot.productName(),
                snapshot.productSlug(),
                snapshot.size(),
                snapshot.color(),
                snapshot.price(),
                snapshot.onHand());
    }
}
