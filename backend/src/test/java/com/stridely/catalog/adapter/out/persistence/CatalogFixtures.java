package com.stridely.catalog.adapter.out.persistence;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Ghi dữ liệu catalog cho integration test bằng SQL thẳng, vì phía ghi (aggregate {@code Product}) chưa có tới US-07.
 *
 * <pre>{@code
 * catalog.product("aero-run", running).variant("42", "black", 3).variant("41", "black", 0);
 * }</pre>
 */
class CatalogFixtures {

    private final JdbcClient jdbc;

    CatalogFixtures(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    UUID category(String slug, UUID parentId) {
        return jdbc.sql("INSERT INTO categories (parent_id, slug, name) VALUES (?, ?, ?) RETURNING id")
                .params(parentId, slug, slug)
                .query(UUID.class)
                .single();
    }

    /** Sản phẩm {@code ACTIVE}, {@code UNISEX}, tên bằng slug, tạo lúc này; chỉnh tiếp qua {@link ProductFixture}. */
    ProductFixture product(String slug, UUID categoryId) {
        var id = jdbc.sql("""
                        INSERT INTO products (category_id, name, slug, gender, status)
                        VALUES (?, ?, ?, 'UNISEX', 'ACTIVE')
                        RETURNING id
                        """).params(categoryId, slug, slug).query(UUID.class).single();
        return new ProductFixture(jdbc, id, slug);
    }
}
