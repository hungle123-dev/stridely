package com.stridely.catalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.catalog.application.port.out.CategoryViewPort.CategoryRow;
import com.stridely.catalog.application.view.CategoryNodeView;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake (lambda), không Spring, không database. */
class ListCategoriesServiceTest {

    private static final UUID SHOES = UUID.randomUUID();
    private static final UUID APPAREL = UUID.randomUUID();

    @Test
    @DisplayName("dựng cây: danh mục con nằm dưới đúng cha, mỗi cấp sắp theo tên")
    void builds_tree_sorted_by_name() {
        var rows = List.of(
                new CategoryRow(UUID.randomUUID(), SHOES, "running", "Giày chạy bộ"),
                new CategoryRow(APPAREL, null, "apparel", "Quần áo"),
                new CategoryRow(UUID.randomUUID(), SHOES, "basketball", "Giày bóng rổ"),
                new CategoryRow(SHOES, null, "shoes", "Giày"),
                new CategoryRow(UUID.randomUUID(), APPAREL, "t-shirts", "Áo thun"));
        var service = new ListCategoriesService(() -> rows);

        var tree = service.tree();

        assertThat(tree).extracting(CategoryNodeView::slug).containsExactly("shoes", "apparel");
        assertThat(tree.get(0).children()).extracting(CategoryNodeView::slug).containsExactly("basketball", "running");
        assertThat(tree.get(1).children()).extracting(CategoryNodeView::slug).containsExactly("t-shirts");
    }

    @Test
    @DisplayName("sắp theo thứ tự tiếng Việt, không theo mã ký tự")
    void sorts_by_vietnamese_collation() {
        var rows = List.of(
                new CategoryRow(UUID.randomUUID(), null, "shorts", "Quần short"),
                new CategoryRow(UUID.randomUUID(), null, "t-shirts", "Áo thun"),
                new CategoryRow(UUID.randomUUID(), null, "shoes", "Giày"));
        var service = new ListCategoriesService(() -> rows);

        assertThat(service.tree()).extracting(CategoryNodeView::name).containsExactly("Áo thun", "Giày", "Quần short");
    }

    @Test
    @DisplayName("không có danh mục thì trả danh sách rỗng")
    void empty_when_no_categories() {
        var service = new ListCategoriesService(List::of);

        assertThat(service.tree()).isEmpty();
    }
}
