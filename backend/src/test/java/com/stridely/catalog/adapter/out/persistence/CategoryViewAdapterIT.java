package com.stridely.catalog.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.TestcontainersConfiguration;
import com.stridely.catalog.application.port.out.CategoryViewPort.CategoryRow;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

/** Adapter persistence trên PostgreSQL thật; schema do Flyway tạo (cũng kiểm migration chạy được). */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, CategoryViewAdapter.class})
class CategoryViewAdapterIT {

    @Autowired
    CategoryViewAdapter adapter;

    @Autowired
    JdbcClient jdbc;

    @Test
    void reads_all_categories_with_parent() {
        var shoes = UUID.randomUUID();
        var running = UUID.randomUUID();
        insert(shoes, null, "shoes", "Giày");
        insert(running, shoes, "running", "Giày chạy bộ");

        assertThat(adapter.findAll())
                .containsExactlyInAnyOrder(
                        new CategoryRow(shoes, null, "shoes", "Giày"),
                        new CategoryRow(running, shoes, "running", "Giày chạy bộ"));
    }

    private void insert(UUID id, UUID parentId, String slug, String name) {
        jdbc.sql("INSERT INTO categories (id, parent_id, slug, name) VALUES (?, ?, ?, ?)")
                .params(id, parentId, slug, name)
                .update();
    }
}
