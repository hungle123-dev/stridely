package com.stridely.catalog.adapter.out.persistence;

import com.stridely.catalog.application.port.out.ProductViewPort;
import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductDetailView;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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

    /** Sản phẩm đang bán; luật "có ít nhất một biến thể" kiểm ở {@link #findBySlug} khi đã có danh sách biến thể. */
    private static final String ACTIVE_PRODUCT = """
            SELECT p.id, p.slug, p.name, p.description, p.gender,
                   c.slug AS category_slug, c.name AS category_name
            FROM products p
            JOIN categories c ON c.id = p.category_id
            WHERE p.slug = :slug AND p.status = 'ACTIVE'
            """;

    // Chỉ biến thể có dòng tồn kho, như truy vấn danh sách. Thứ tự size để giao diện quyết định (S, M, L không sắp
    // theo chữ cái được); ở đây chỉ cần ổn định.
    private static final String VARIANTS = """
            SELECT v.id, v.sku, v.size, v.color, v.price, s.on_hand > 0 AS in_stock
            FROM product_variants v
            JOIN stock_items s ON s.variant_id = v.id
            WHERE v.product_id = :productId
            ORDER BY v.color, v.size
            """;

    private static final String IMAGES = """
            SELECT url, color FROM product_images
            WHERE product_id = :productId
            ORDER BY sort_order, id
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

    /**
     * Ba truy vấn ngắn thay vì một truy vấn gộp bằng {@code json_agg}: dễ đọc, dễ test; tốn thêm hai lượt gọi database,
     * chưa đáng kể khi chưa có số đo nói khác.
     */
    @Override
    public Optional<ProductDetailView> findBySlug(String slug) {
        var product = jdbc.sql(ACTIVE_PRODUCT)
                .param("slug", slug)
                .query(ProductRow.class)
                .optional();
        if (product.isEmpty()) {
            return Optional.empty();
        }
        var productId = product.get().id();
        var variants = jdbc.sql(VARIANTS)
                .param("productId", productId)
                .query(ProductDetailView.Variant.class)
                .list();
        if (variants.isEmpty()) {
            return Optional.empty();
        }
        var images = jdbc.sql(IMAGES)
                .param("productId", productId)
                .query(ProductDetailView.Image.class)
                .list();
        return Optional.of(product.get().toView(variants, images));
    }

    // p.id đứng cuối để thứ tự không đổi giữa các trang khi giá hay ngày tạo trùng nhau
    private static String orderBy(ProductSort sort) {
        return switch (sort) {
            case NEWEST -> " ORDER BY p.created_at DESC, p.id";
            case PRICE_ASC -> " ORDER BY variants.price_from ASC, p.created_at DESC, p.id";
            case PRICE_DESC -> " ORDER BY variants.price_from DESC, p.created_at DESC, p.id";
        };
    }

    private record ProductRow(
            UUID id,
            String slug,
            String name,
            String description,
            String gender,
            String categorySlug,
            String categoryName) {

        ProductDetailView toView(List<ProductDetailView.Variant> variants, List<ProductDetailView.Image> images) {
            return new ProductDetailView(slug, name, description, gender, categorySlug, categoryName, variants, images);
        }
    }
}
