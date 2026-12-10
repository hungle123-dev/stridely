package com.stridely.cart.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.cart.application.FakeVariantCatalog;
import com.stridely.cart.application.InMemoryCartRepository;
import com.stridely.cart.application.command.RemoveCartItemCommand;
import com.stridely.cart.application.command.SetCartItemQuantityCommand;
import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake trong bộ nhớ, không Spring, không database. */
class RemoveCartItemServiceTest {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00Z");
    static final CustomerId AN = new CustomerId(UUID.randomUUID());

    final InMemoryCartRepository carts = new InMemoryCartRepository();
    final FakeVariantCatalog catalog = new FakeVariantCatalog();
    final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    final RemoveCartItemService service = new RemoveCartItemService(carts, clock);

    @Test
    @DisplayName("xóa một dòng thì giỏ chỉ còn các dòng khác")
    void removes_only_that_line() {
        var aero41 = catalog.add("AR-BLA-41", 5);
        var aero42 = catalog.add("AR-BLA-42", 5);
        var setQuantity = new SetCartItemQuantityService(carts, catalog, clock);
        setQuantity.setQuantity(new SetCartItemQuantityCommand(AN, aero41, 1));
        setQuantity.setQuantity(new SetCartItemQuantityCommand(AN, aero42, 1));

        service.remove(new RemoveCartItemCommand(AN, aero41));

        assertThat(carts.find(AN).orElseThrow().items())
                .extracting(CartItem::variantId)
                .containsExactly(aero42);
    }
}
