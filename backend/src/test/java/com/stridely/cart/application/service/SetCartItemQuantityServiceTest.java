package com.stridely.cart.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.stridely.cart.application.FakeVariantCatalog;
import com.stridely.cart.application.InMemoryCartRepository;
import com.stridely.cart.application.command.SetCartItemQuantityCommand;
import com.stridely.cart.domain.exception.OutOfStockException;
import com.stridely.cart.domain.exception.VariantNotFoundException;
import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake trong bộ nhớ, không Spring, không database. */
class SetCartItemQuantityServiceTest {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00Z");
    static final CustomerId AN = new CustomerId(UUID.randomUUID());

    final InMemoryCartRepository carts = new InMemoryCartRepository();
    final FakeVariantCatalog catalog = new FakeVariantCatalog();
    final SetCartItemQuantityService service =
            new SetCartItemQuantityService(carts, catalog, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    @DisplayName("US-04: lần ghi đầu tạo giỏ và lưu dòng")
    void first_write_creates_the_cart() {
        var aero41 = catalog.add("AR-BLA-41", 3);

        service.setQuantity(new SetCartItemQuantityCommand(AN, aero41, 2));

        assertThat(carts.find(AN))
                .hasValueSatisfying(cart -> assertThat(cart.items())
                        .singleElement()
                        .extracting(CartItem::quantity)
                        .isEqualTo(2));
    }

    @Test
    @DisplayName("US-04: vượt tồn kho thì báo lỗi và giỏ đã lưu giữ nguyên")
    void out_of_stock_keeps_the_saved_cart() {
        var aero41 = catalog.add("AR-BLA-41", 3);
        service.setQuantity(new SetCartItemQuantityCommand(AN, aero41, 2));

        assertThatThrownBy(() -> service.setQuantity(new SetCartItemQuantityCommand(AN, aero41, 5)))
                .isInstanceOf(OutOfStockException.class);
        assertThat(carts.find(AN).orElseThrow().items())
                .singleElement()
                .extracting(CartItem::quantity)
                .isEqualTo(2);
    }

    @Test
    @DisplayName("biến thể không đang bán thì báo VariantNotFoundException, không tạo giỏ")
    void unknown_variant_is_not_found() {
        var unknown = new VariantId(UUID.randomUUID());

        assertThatThrownBy(() -> service.setQuantity(new SetCartItemQuantityCommand(AN, unknown, 1)))
                .isInstanceOfSatisfying(
                        VariantNotFoundException.class,
                        e -> assertThat(e.variantId()).isEqualTo(unknown));
        assertThat(carts.find(AN)).isEmpty();
    }
}
