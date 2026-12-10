package com.stridely.catalog.adapter.out.persistence;

import static com.stridely.catalog.application.query.ProductFilterBuilder.aProductFilter;
import static com.stridely.catalog.application.query.ProductFilterBuilder.noFilter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.stridely.TestcontainersConfiguration;
import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductDetailView;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.catalog.domain.model.Gender;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

/** Luật lọc của US-01 nằm trong SQL nên test trên PostgreSQL thật; mỗi test rollback sau khi chạy. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, ProductViewAdapter.class})
class ProductViewAdapterIT {

    @Autowired
    ProductViewAdapter adapter;

    @Autowired
    JdbcClient jdbc;

    CatalogFixtures catalog;
    UUID running;
    UUID lifestyle;
    UUID tShirts;

    @BeforeEach
    void createCategories() {
        catalog = new CatalogFixtures(jdbc);
        var shoes = catalog.category("shoes", null);
        running = catalog.category("running", shoes);
        lifestyle = catalog.category("lifestyle", shoes);
        tShirts = catalog.category("t-shirts", null);
    }

    @Test
    @DisplayName("US-01: danh mục có 50 sản phẩm thì trang đầu có 20 và có phân trang")
    void first_page_has_20_of_50_products() {
        for (int i = 0; i < 50; i++) {
            catalog.product("runner-" + i, running).variant("42", "black", 5);
        }
        var inRunning = aProductFilter().withCategory("running").build();

        var first = adapter.search(inRunning, ProductSort.NEWEST, PageRequest.first());
        var last = adapter.search(inRunning, ProductSort.NEWEST, new PageRequest(2, 20));

        assertThat(first.items()).hasSize(20);
        assertThat(first.totalItems()).isEqualTo(50);
        assertThat(first.totalPages()).isEqualTo(3);
        assertThat(last.items()).hasSize(10);
    }

    @Test
    @DisplayName("US-01: lọc size 42 chỉ ra sản phẩm còn biến thể size 42 còn hàng")
    void size_filter_keeps_only_products_with_that_size_in_stock() {
        catalog.product("has-42", running).variant("42", "black", 3);
        catalog.product("sold-out-42", running).variant("42", "black", 0).variant("41", "black", 9);
        catalog.product("no-42", running).variant("40", "black", 9);

        var result = search(aProductFilter().withSize("42").build());

        assertThat(slugsOf(result)).containsExactly("has-42");
    }

    @Test
    @DisplayName("US-01: sắp xếp giá tăng dần thì rẻ nhất đứng đầu; giá là giá thấp nhất trong các biến thể")
    void price_sort_uses_lowest_variant_price() {
        catalog.product("mid", running).variant("42", "black", 1, 2_000_000);
        catalog.product("cheap-variant", running)
                .variant("42", "black", 1, 3_000_000)
                .variant("43", "white", 1, 900_000);
        catalog.product("expensive", running).variant("42", "black", 1, 5_000_000);

        var ascending = adapter.search(noFilter(), ProductSort.PRICE_ASC, PageRequest.first());
        var descending = adapter.search(noFilter(), ProductSort.PRICE_DESC, PageRequest.first());

        assertThat(slugsOf(ascending)).containsExactly("cheap-variant", "mid", "expensive");
        assertThat(ascending.items().getFirst().priceFrom()).isEqualTo(900_000);
        assertThat(slugsOf(descending)).containsExactly("expensive", "mid", "cheap-variant");
    }

    @Test
    void size_and_color_must_match_the_same_in_stock_variant() {
        catalog.product("black-40-red-42", running).variant("40", "black", 5).variant("42", "red", 5);
        catalog.product("black-42", running).variant("42", "black", 5);

        var result = search(aProductFilter().withSize("42").withColor("black").build());

        assertThat(slugsOf(result)).containsExactly("black-42");
    }

    @Test
    void parent_category_includes_products_of_child_categories() {
        catalog.product("run", running).variant("42", "black", 1);
        catalog.product("life", lifestyle).variant("42", "black", 1);
        catalog.product("tee", tShirts).variant("M", "black", 1);

        var result = search(aProductFilter().withCategory("shoes").build());

        assertThat(slugsOf(result)).containsExactlyInAnyOrder("run", "life");
    }

    @Test
    void unknown_category_gives_empty_page() {
        catalog.product("run", running).variant("42", "black", 1);

        var result = search(aProductFilter().withCategory("no-such-category").build());

        assertThat(result.items()).isEmpty();
    }

    @Test
    void lists_only_active_products_that_have_variants() {
        catalog.product("active", running).variant("42", "black", 1);
        catalog.product("hidden", running).variant("42", "black", 1).hidden();
        catalog.product("no-variants", running);

        assertThat(slugsOf(search(noFilter()))).containsExactly("active");
    }

    @Test
    void out_of_stock_product_is_listed_but_marked() {
        catalog.product("sold-out", running).variant("42", "black", 0);

        var product = search(noFilter()).items().getFirst();

        assertThat(product.inStock()).isFalse();
    }

    @Test
    void newest_first_by_default() {
        catalog.product("old", running).variant("42", "black", 1).createdDaysAgo(10);
        catalog.product("new", running).variant("42", "black", 1).createdDaysAgo(1);

        assertThat(slugsOf(search(noFilter()))).containsExactly("new", "old");
    }

    @Test
    void filters_by_gender_and_price_range() {
        catalog.product("men-cheap", running).forGender(Gender.MEN).variant("42", "black", 1, 500_000);
        catalog.product("men-mid", running).forGender(Gender.MEN).variant("42", "black", 1, 1_500_000);
        catalog.product("women-mid", running).forGender(Gender.WOMEN).variant("42", "black", 1, 1_500_000);

        var result = search(aProductFilter()
                .withGender(Gender.MEN)
                .withPriceBetween(1_000_000, 2_000_000)
                .build());

        assertThat(slugsOf(result)).containsExactly("men-mid");
    }

    @Test
    void name_search_ignores_case_and_treats_wildcards_as_text() {
        catalog.product("sale-50", running).named("Sale 50% Runner").variant("42", "black", 1);
        catalog.product("runner-500", running).named("Runner 500").variant("42", "black", 1);

        var percent = search(aProductFilter().withNameContaining("50%").build());
        var upperCase = search(aProductFilter().withNameContaining("RUNNER").build());

        assertThat(slugsOf(percent)).containsExactly("sale-50");
        assertThat(slugsOf(upperCase)).containsExactlyInAnyOrder("sale-50", "runner-500");
    }

    @Test
    void page_after_the_last_is_empty_but_keeps_the_total() {
        catalog.product("only", running).variant("42", "black", 1);

        var result = adapter.search(noFilter(), ProductSort.NEWEST, new PageRequest(5, 20));

        assertThat(result.items()).isEmpty();
        assertThat(result.totalItems()).isEqualTo(1);
    }

    @Test
    void database_generates_time_ordered_uuid_v7_ids() {
        var first = catalog.product("first", running).id();
        var second = catalog.product("second", running).id();

        assertThat(first.version()).isEqualTo(7);
        assertThat(second).isGreaterThan(first);
    }

    private Page<ProductSummaryView> search(ProductFilter filter) {
        return adapter.search(filter, ProductSort.NEWEST, PageRequest.first());
    }

    private static List<String> slugsOf(Page<ProductSummaryView> page) {
        return page.items().stream().map(ProductSummaryView::slug).toList();
    }

    @Test
    @DisplayName("US-02: chi tiết có mọi biến thể, mỗi biến thể chỉ cho biết còn hay hết hàng")
    void detail_marks_each_variant_in_or_out_of_stock() {
        catalog.product("aero-run", running)
                .named("Aero Run")
                .variant("40", "black", 0)
                .variant("41", "black", 2)
                .variant("41", "white", 1, 1_200_000);

        var detail = adapter.findBySlug("aero-run").orElseThrow();

        assertThat(detail.name()).isEqualTo("Aero Run");
        assertThat(detail.categorySlug()).isEqualTo("running");
        assertThat(detail.variants())
                .extracting(ProductDetailView.Variant::size, ProductDetailView.Variant::color, v -> v.inStock())
                .containsExactlyInAnyOrder(
                        tuple("40", "black", false), tuple("41", "black", true), tuple("41", "white", true));
        assertThat(detail.variants())
                .allSatisfy(variant -> assertThat(variant.id()).isNotNull());
        assertThat(detail.priceFrom()).isEqualTo(ProductFixture.DEFAULT_PRICE);
    }

    @Test
    @DisplayName("US-02: ảnh theo thứ tự hiển thị, giữ màu của ảnh")
    void detail_images_follow_sort_order() {
        catalog.product("aero-run", running)
                .variant("41", "black", 1)
                .image("https://img.test/side.jpg", "black", 2)
                .image("https://img.test/front.jpg", null, 1);

        var images = adapter.findBySlug("aero-run").orElseThrow().images();

        assertThat(images)
                .containsExactly(
                        new ProductDetailView.Image("https://img.test/front.jpg", null),
                        new ProductDetailView.Image("https://img.test/side.jpg", "black"));
    }

    @Test
    @DisplayName("US-02: sản phẩm chưa có ảnh vẫn xem được")
    void detail_without_images_has_empty_list() {
        catalog.product("aero-run", running).variant("41", "black", 1);

        assertThat(adapter.findBySlug("aero-run").orElseThrow().images()).isEmpty();
    }

    @Test
    @DisplayName("US-02: sản phẩm ẩn, chưa bán, không có biến thể hoặc không tồn tại thì khách không xem được")
    void detail_is_empty_for_products_customers_cannot_see() {
        catalog.product("hidden-one", running).variant("41", "black", 1).hidden();
        catalog.product("draft-one", running).variant("41", "black", 1).draft();
        catalog.product("no-variants", running);

        assertThat(adapter.findBySlug("hidden-one")).isEmpty();
        assertThat(adapter.findBySlug("draft-one")).isEmpty();
        assertThat(adapter.findBySlug("no-variants")).isEmpty();
        assertThat(adapter.findBySlug("does-not-exist")).isEmpty();
    }

    @Test
    @DisplayName("US-02: sản phẩm hết sạch hàng vẫn xem được, mọi biến thể đều hết")
    void sold_out_product_still_has_a_detail_page() {
        catalog.product("sold-out", running).variant("41", "black", 0).variant("42", "black", 0);

        var detail = adapter.findBySlug("sold-out").orElseThrow();

        assertThat(detail.variants()).noneMatch(ProductDetailView.Variant::inStock);
    }
}
