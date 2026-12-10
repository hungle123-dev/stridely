package com.stridely.catalog.adapter.out.persistence;

import com.stridely.catalog.domain.model.Gender;
import java.util.Locale;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Một sản phẩm đã lưu; mỗi method ghi ngay xuống database và trả lại chính nó để viết nối tiếp. */
class ProductFixture {

    static final long DEFAULT_PRICE = 1_000_000;

    private final JdbcClient jdbc;
    private final UUID id;
    private final String slug;

    ProductFixture(JdbcClient jdbc, UUID id, String slug) {
        this.jdbc = jdbc;
        this.id = id;
        this.slug = slug;
    }

    UUID id() {
        return id;
    }

    ProductFixture named(String name) {
        return update("name = ?", name);
    }

    ProductFixture forGender(Gender gender) {
        return update("gender = ?", gender.name());
    }

    ProductFixture createdDaysAgo(int days) {
        return update("created_at = now() - make_interval(days => ?)", days);
    }

    ProductFixture hidden() {
        return update("status = ?", "HIDDEN");
    }

    ProductFixture draft() {
        return update("status = ?", "DRAFT");
    }

    /** @param color {@code null} là ảnh chung cho mọi màu */
    ProductFixture image(String url, String color, int sortOrder) {
        jdbc.sql("INSERT INTO product_images (product_id, url, color, sort_order) VALUES (?, ?, ?, ?)")
                .params(id, url, color, sortOrder)
                .update();
        return this;
    }

    /** Biến thể giá mặc định; {@code onHand = 0} là hết hàng. */
    ProductFixture variant(String size, String color, int onHand) {
        return variant(size, color, onHand, DEFAULT_PRICE);
    }

    ProductFixture variant(String size, String color, int onHand, long price) {
        var sku = (slug + "-" + color + "-" + size).toUpperCase(Locale.ROOT);
        var variantId = jdbc.sql("""
                        INSERT INTO product_variants (product_id, sku, size, color, price)
                        VALUES (?, ?, ?, ?, ?)
                        RETURNING id
                        """)
                .params(id, sku, size, color, price)
                .query(UUID.class)
                .single();
        jdbc.sql("INSERT INTO stock_items (variant_id, on_hand) VALUES (?, ?)")
                .params(variantId, onHand)
                .update();
        return this;
    }

    UUID variantId(String size, String color) {
        return jdbc.sql("SELECT id FROM product_variants WHERE product_id = ? AND size = ? AND color = ?")
                .params(id, size, color)
                .query(UUID.class)
                .single();
    }

    private ProductFixture update(String assignment, Object value) {
        jdbc.sql("UPDATE products SET " + assignment + " WHERE id = ?")
                .params(value, id)
                .update();
        return this;
    }
}
