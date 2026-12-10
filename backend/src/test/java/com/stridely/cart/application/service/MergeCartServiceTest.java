package com.stridely.cart.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.stridely.cart.application.FakeVariantCatalog;
import com.stridely.cart.application.InMemoryCartRepository;
import com.stridely.cart.application.command.MergeCartCommand;
import com.stridely.cart.application.command.MergeCartCommand.GuestItem;
import com.stridely.cart.application.command.SetCartItemQuantityCommand;
import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake trong bộ nhớ, không Spring, không database. */
class MergeCartServiceTest {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00Z");
    static final CustomerId AN = new CustomerId(UUID.randomUUID());

    final InMemoryCartRepository carts = new InMemoryCartRepository();
    final FakeVariantCatalog catalog = new FakeVariantCatalog();
    final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    final MergeCartService service = new MergeCartService(carts, catalog, clock);

    @Test
    @DisplayName("US-04: đăng nhập thì giỏ tạm được gộp vào giỏ tài khoản")
    void guest_items_are_merged_into_the_account_cart() {
        var aero41 = catalog.add("AR-BLA-41", 10);
        var aero42 = catalog.add("AR-BLA-42", 10);
        new SetCartItemQuantityService(carts, catalog, clock)
                .setQuantity(new SetCartItemQuantityCommand(AN, aero41, 1));

        service.merge(new MergeCartCommand(AN, List.of(new GuestItem(aero41, 2), new GuestItem(aero42, 1))));

        assertThat(carts.find(AN).orElseThrow().items())
                .extracting(CartItem::variantId, CartItem::quantity)
                .containsExactly(tuple(aero41, 3), tuple(aero42, 1));
    }

    @Test
    @DisplayName("dòng của sản phẩm đã ẩn hoặc hết hàng thì bỏ qua, không báo lỗi")
    void hidden_or_sold_out_variants_are_skipped() {
        var hidden = catalog.add("AR-BLA-41", 10);
        catalog.hide(hidden);
        var soldOut = catalog.add("AR-BLA-42", 0);
        var available = catalog.add("AR-BLA-43", 10);

        service.merge(new MergeCartCommand(
                AN, List.of(new GuestItem(hidden, 1), new GuestItem(soldOut, 1), new GuestItem(available, 1))));

        assertThat(carts.find(AN).orElseThrow().items())
                .extracting(CartItem::variantId)
                .containsExactly(available);
    }
}
