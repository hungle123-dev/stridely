package com.stridely.catalog.adapter.out.persistence;

import com.stridely.catalog.application.port.out.VariantViewPort;
import com.stridely.catalog.application.view.VariantView;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class VariantViewAdapter implements VariantViewPort {

    private final JdbcClient jdbc;

    VariantViewAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<VariantView> findByIds(Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return jdbc.sql("""
                        SELECT v.id, v.sku, p.name AS product_name, p.slug AS product_slug,
                               v.size, v.color, v.price, s.on_hand
                        FROM product_variants v
                        JOIN products p ON p.id = v.product_id
                        JOIN stock_items s ON s.variant_id = v.id
                        WHERE v.id IN (:ids) AND p.status = 'ACTIVE'
                        """)
                .param("ids", List.copyOf(ids))
                .query(VariantView.class)
                .list();
    }
}
