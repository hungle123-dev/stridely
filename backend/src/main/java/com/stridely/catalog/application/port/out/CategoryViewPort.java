package com.stridely.catalog.application.port.out;

import java.util.List;
import java.util.UUID;

/**
 * Port out phía đọc: lấy danh mục dạng phẳng, không dựng aggregate (CQRS mức nhẹ, docs/architecture.md mục 4.4).
 */
public interface CategoryViewPort {

    List<CategoryRow> findAll();

    /** @param parentId {@code null} với danh mục gốc */
    record CategoryRow(UUID id, UUID parentId, String slug, String name) {}
}
