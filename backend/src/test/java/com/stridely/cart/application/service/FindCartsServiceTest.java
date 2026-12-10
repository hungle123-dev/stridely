package com.stridely.cart.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.cart.application.FakeVariantCatalog;
import com.stridely.cart.application.InMemoryCartRepository;
import com.stridely.cart.application.command.SetCartItemQuantityCommand;
import com.stridely.cart.application.view.CartView;
import com.stridely.cart.domain.model.CustomerId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake trong bộ nhớ, không Spring, không database. */
class FindCartsServiceTest {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00Z");
    static final CustomerId AN = new CustomerId(UUID.randomUUID());

    final InMemoryCartRepository carts = new InMemoryCartRepository();
    final FakeVariantCatalog catalog = new FakeVariantCatalog();
    final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    final SetCartItemQuantityService setQuantity = new SetCartItemQuantityService(carts, catalog, clock);
    final FindCartsService service = new FindCartsService(carts, catalog);

    @Test
    @DisplayName("chưa có giỏ thì nhận giỏ rỗng")
    void no_cart_is_an_empty_cart() {
        assertThat(service.ofCustomer(AN)).isEqualTo(new CartView(List.of(), 0));
    }

    @Test
    @DisplayName("US-04: giỏ kèm tên, giá hiện tại và tạm tính")
    void cart_has_catalog_details_and_subtotal() {
        var aero41 = catalog.add("AR-BLA-41", 5);
        var aero42 = catalog.add("AR-BLA-42", 5);
        setQuantity.setQuantity(new SetCartItemQuantityCommand(AN, aero41, 2));
        setQuantity.setQuantity(new SetCartItemQuantityCommand(AN, aero42, 1));

        var cart = service.ofCustomer(AN);

        assertThat(cart.lines()).extracting(CartView.Line::sku).containsExactly("AR-BLA-41", "AR-BLA-42");
        assertThat(cart.lines().getFirst().lineTotal()).isEqualTo(2 * FakeVariantCatalog.PRICE);
        assertThat(cart.subtotal()).isEqualTo(3 * FakeVariantCatalog.PRICE);
    }

    @Test
    @DisplayName("hàng vừa bán bớt dưới số lượng trong giỏ thì dòng báo không đủ hàng")
    void line_is_flagged_when_stock_drops_below_its_quantity() {
        var aero41 = catalog.add("AR-BLA-41", 5);
        setQuantity.setQuantity(new SetCartItemQuantityCommand(AN, aero41, 3));

        catalog.setOnHand(aero41, 2);

        assertThat(service.ofCustomer(AN).lines())
                .singleElement()
                .extracting(CartView.Line::inStock)
                .isEqualTo(false);
    }

    @Test
    @DisplayName("dòng của sản phẩm đã ẩn không hiện và không tính vào tạm tính")
    void hidden_products_are_left_out() {
        var aero41 = catalog.add("AR-BLA-41", 5);
        var aero42 = catalog.add("AR-BLA-42", 5);
        setQuantity.setQuantity(new SetCartItemQuantityCommand(AN, aero41, 1));
        setQuantity.setQuantity(new SetCartItemQuantityCommand(AN, aero42, 1));

        catalog.hide(aero41);

        var cart = service.ofCustomer(AN);
        assertThat(cart.lines()).extracting(CartView.Line::sku).containsExactly("AR-BLA-42");
        assertThat(cart.subtotal()).isEqualTo(FakeVariantCatalog.PRICE);
    }
}
