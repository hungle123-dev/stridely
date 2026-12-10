package com.stridely.cart.application;

import com.stridely.cart.application.port.out.VariantCatalogPort;
import com.stridely.cart.domain.model.VariantId;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Fake dùng chung cho test tầng application: catalog trong bộ nhớ, chỉ có biến thể đã {@link #add}. */
public class FakeVariantCatalog implements VariantCatalogPort {

    public static final long PRICE = 1_890_000;

    private final Map<VariantId, CatalogVariant> variants = new HashMap<>();

    /** Thêm một biến thể đang bán, giá {@link #PRICE}. */
    public VariantId add(String sku, int onHand) {
        var id = new VariantId(UUID.randomUUID());
        variants.put(id, new CatalogVariant(id, sku, "Aero Run", "aero-run", "41", "black", PRICE, onHand));
        return id;
    }

    public void setOnHand(VariantId id, int onHand) {
        var v = variants.get(id);
        variants.put(
                id,
                new CatalogVariant(
                        id, v.sku(), v.productName(), v.productSlug(), v.size(), v.color(), v.price(), onHand));
    }

    /** Như sản phẩm bị ẩn: catalog không trả biến thể này nữa. */
    public void hide(VariantId id) {
        variants.remove(id);
    }

    @Override
    public Map<VariantId, CatalogVariant> findByIds(Collection<VariantId> ids) {
        var found = new HashMap<VariantId, CatalogVariant>();
        ids.stream().filter(variants::containsKey).forEach(id -> found.put(id, variants.get(id)));
        return found;
    }
}
