package com.stridely.catalog.application.view;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProductDetailViewTest {

    @Test
    @DisplayName("priceFrom là giá thấp nhất trong các biến thể, kể cả biến thể hết hàng (như danh sách)")
    void price_from_is_the_lowest_variant_price() {
        var view = withVariants(variant(1_500_000, true), variant(1_200_000, false), variant(1_900_000, true));

        assertThat(view.priceFrom()).isEqualTo(1_200_000);
    }

    @Test
    @DisplayName("không có biến thể thì không dựng được view: khách không xem được sản phẩm đó")
    void requires_at_least_one_variant() {
        assertThatIllegalArgumentException().isThrownBy(() -> withVariants());
    }

    private static ProductDetailView withVariants(ProductDetailView.Variant... variants) {
        return new ProductDetailView(
                "aero-run", "Aero Run", "", "MEN", "running", "Giày chạy bộ", List.of(variants), List.of());
    }

    private static ProductDetailView.Variant variant(long price, boolean inStock) {
        return new ProductDetailView.Variant(UUID.randomUUID(), "AR-" + price, "41", "black", price, inStock);
    }
}
