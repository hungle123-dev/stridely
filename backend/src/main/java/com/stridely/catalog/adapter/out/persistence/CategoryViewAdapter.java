package com.stridely.catalog.adapter.out.persistence;

import com.stridely.catalog.application.port.out.CategoryViewPort;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Phía đọc dùng SQL thẳng qua {@link JdbcClient}: trả đúng cột cần, không qua JPA entity. */
@Component
class CategoryViewAdapter implements CategoryViewPort {

    private final JdbcClient jdbc;

    CategoryViewAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CategoryRow> findAll() {
        return jdbc.sql("SELECT id, parent_id, slug, name FROM categories")
                .query(CategoryRow.class)
                .list();
    }
}
