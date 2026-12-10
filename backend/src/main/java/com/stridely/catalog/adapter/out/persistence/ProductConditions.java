package com.stridely.catalog.adapter.out.persistence;

import com.stridely.catalog.application.query.ProductFilter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Phần {@code WHERE} của truy vấn danh sách sản phẩm. Chỉ thêm điều kiện cho trường bộ lọc có giá trị, để mỗi tổ hợp
 * lọc có kế hoạch truy vấn riêng phù hợp với index. Giá trị luôn đi qua tham số đặt tên, không nối vào chuỗi SQL.
 */
final class ProductConditions {

    // Danh mục gồm cả danh mục con (erd.md quyết định 11)
    private static final String IN_CATEGORY_TREE = """
            p.category_id IN (
                WITH RECURSIVE tree AS (
                    SELECT id FROM categories WHERE slug = :category
                    UNION ALL
                    SELECT child.id FROM categories child JOIN tree ON child.parent_id = tree.id
                )
                SELECT id FROM tree
            )""";

    // Size và màu phải khớp trên cùng một biến thể còn hàng
    private static final String HAS_IN_STOCK_VARIANT = """
            EXISTS (
                SELECT 1 FROM product_variants fv
                JOIN stock_items fs ON fs.variant_id = fv.id
                WHERE fv.product_id = p.id AND fs.on_hand > 0""";

    private final List<String> clauses = new ArrayList<>(List.of("p.status = 'ACTIVE'"));
    private final Map<String, Object> params = new HashMap<>();

    private ProductConditions() {}

    static ProductConditions from(ProductFilter filter) {
        var conditions = new ProductConditions();
        if (filter.categorySlug() != null) {
            conditions.add(IN_CATEGORY_TREE, "category", filter.categorySlug());
        }
        if (filter.gender() != null) {
            conditions.add("p.gender = :gender", "gender", filter.gender().name());
        }
        if (filter.size() != null || filter.color() != null) {
            conditions.addInStockVariant(filter.size(), filter.color());
        }
        if (filter.minPrice() != null) {
            conditions.add("variants.price_from >= :minPrice", "minPrice", filter.minPrice());
        }
        if (filter.maxPrice() != null) {
            conditions.add("variants.price_from <= :maxPrice", "maxPrice", filter.maxPrice());
        }
        if (filter.nameContains() != null) {
            conditions.add(
                    "p.name ILIKE :name ESCAPE '\\'", "name", "%" + escapeWildcards(filter.nameContains()) + "%");
        }
        return conditions;
    }

    String whereClause() {
        return " WHERE " + String.join(" AND ", clauses);
    }

    Map<String, Object> params() {
        return Map.copyOf(params);
    }

    private void add(String clause, String param, Object value) {
        clauses.add(clause);
        params.put(param, value);
    }

    private void addInStockVariant(String size, String color) {
        var clause = new StringBuilder(HAS_IN_STOCK_VARIANT);
        if (size != null) {
            clause.append(" AND fv.size = :size");
            params.put("size", size);
        }
        if (color != null) {
            clause.append(" AND fv.color = :color");
            params.put("color", color);
        }
        clauses.add(clause.append(")").toString());
    }

    // Khách gõ "50%" thì tìm đúng chuỗi "50%", không phải "50 rồi bất kỳ gì"
    private static String escapeWildcards(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
