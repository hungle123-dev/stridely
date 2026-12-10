package com.stridely.catalog.application.service;

import com.stridely.catalog.application.port.in.ListCategoriesQuery;
import com.stridely.catalog.application.port.out.CategoryViewPort;
import com.stridely.catalog.application.port.out.CategoryViewPort.CategoryRow;
import com.stridely.catalog.application.view.CategoryNodeView;
import com.stridely.shared.application.ReadOnlyUseCase;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@ReadOnlyUseCase
class ListCategoriesService implements ListCategoriesQuery {

    /** Sắp theo tiếng Việt: "Áo thun" đứng trước "Quần short" (so mã ký tự thì ngược lại). */
    private static final Comparator<CategoryRow> BY_NAME =
            Comparator.comparing(CategoryRow::name, Collator.getInstance(Locale.forLanguageTag("vi")));

    private final CategoryViewPort categories;

    ListCategoriesService(CategoryViewPort categories) {
        this.categories = categories;
    }

    @Override
    public List<CategoryNodeView> tree() {
        var rows = categories.findAll();
        Map<UUID, List<CategoryRow>> childrenByParent = rows.stream()
                .filter(row -> row.parentId() != null)
                .collect(Collectors.groupingBy(CategoryRow::parentId));
        return rows.stream()
                .filter(row -> row.parentId() == null)
                .sorted(BY_NAME)
                .map(root -> toNode(root, childrenByParent))
                .toList();
    }

    private static CategoryNodeView toNode(CategoryRow row, Map<UUID, List<CategoryRow>> childrenByParent) {
        var children = childrenByParent.getOrDefault(row.id(), List.of()).stream()
                .sorted(BY_NAME)
                .map(child -> toNode(child, childrenByParent))
                .toList();
        return new CategoryNodeView(row.slug(), row.name(), children);
    }
}
