package com.stridely.catalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.stridely.catalog.application.port.out.ProductViewPort;
import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductDetailView;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.catalog.domain.exception.ProductNotFoundException;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake trong bộ nhớ, không Spring, không database. */
class FindProductsServiceTest {

    private static final ProductDetailView AERO_RUN = new ProductDetailView(
            "aero-run",
            "Aero Run",
            "",
            "MEN",
            "running",
            "Giày chạy bộ",
            List.of(new ProductDetailView.Variant(UUID.randomUUID(), "AR-BLA-41", "41", "black", 1_890_000, true)),
            List.of());

    private final FindProductsService service = new FindProductsService(new InMemoryProducts(AERO_RUN));

    @Test
    @DisplayName("US-02: trả chi tiết của sản phẩm xem được")
    void returns_the_product() {
        assertThat(service.bySlug("aero-run")).isEqualTo(AERO_RUN);
    }

    @Test
    @DisplayName("US-02: không có sản phẩm thì báo ProductNotFoundException kèm slug")
    void unknown_slug_is_not_found() {
        assertThatThrownBy(() -> service.bySlug("missing"))
                .isInstanceOfSatisfying(
                        ProductNotFoundException.class,
                        e -> assertThat(e.slug()).isEqualTo("missing"));
    }

    private record InMemoryProducts(Map<String, ProductDetailView> bySlug) implements ProductViewPort {

        InMemoryProducts(ProductDetailView... products) {
            this(Arrays.stream(products).collect(Collectors.toMap(ProductDetailView::slug, p -> p)));
        }

        @Override
        public Page<ProductSummaryView> search(ProductFilter filter, ProductSort sort, PageRequest page) {
            throw new UnsupportedOperationException("không dùng trong test này");
        }

        @Override
        public Optional<ProductDetailView> findBySlug(String slug) {
            return Optional.ofNullable(bySlug.get(slug));
        }
    }
}
