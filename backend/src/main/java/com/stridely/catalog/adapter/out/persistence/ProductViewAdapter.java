package com.stridely.catalog.adapter.out.persistence;

import com.stridely.catalog.application.port.out.ProductViewPort;
import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class ProductViewAdapter implements ProductViewPort {

    /** Mỗi sản phẩm kèm giá thấp nhất và cờ còn hàng, tính trên các biến thể của nó. */
    private static final String PRODUCTS = """
            SELECT p.slug, p.name, p.gender,
                   c.slug AS category_slug, c.name AS category_name,
                   variants.price_from, variants.in_stock
            FROM products p
            JOIN categories c ON c.id = p.category_id
            JOIN LATERAL (
                SELECT min(v.price) AS price_from, bool_or(s.on_hand > 0) AS in_stock
                FROM product_variants v
                JOIN stock_items s ON s.variant_id = v.id
                WHERE v.product_id = p.id
            ) variants ON variants.price_from IS NOT NULL
            """;

    private final JdbcClient jdbc;

    ProductViewAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Page<ProductSummaryView> search(ProductFilter filter, ProductSort sort, PageRequest page) {
        var conditions = ProductConditions.from(filter);
        var filteredProducts = PRODUCTS + conditions.whereClause();

        long total = jdbc.sql("SELECT count(*) FROM (" + filteredProducts + ") AS filtered")
                .params(conditions.params())
                .query(Long.class)
                .single();

        var items = jdbc.sql(filteredProducts + orderBy(sort) + " LIMIT :limit OFFSET :offset")
                .params(conditions.params())
                .param("limit", page.limit())
                .param("offset", page.offset())
                .query(ProductSummaryView.class)
                .list();

        return new Page<>(items, page, total);
    }

    // p.id đứng cuối để thứ tự không đổi giữa các trang khi giá hay ngày tạo trùng nhau
    private static String orderBy(ProductSort sort) {
        return switch (sort) {
            case NEWEST -> " ORDER BY p.created_at DESC, p.id";
            case PRICE_ASC -> " ORDER BY variants.price_from ASC, p.created_at DESC, p.id";
            case PRICE_DESC -> " ORDER BY variants.price_from DESC, p.created_at DESC, p.id";
        };
    }
}
