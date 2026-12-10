package com.stridely.cart.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.TestcontainersConfiguration;
import com.stridely.cart.application.port.out.CartViewPort.Item;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Phía đọc của giỏ trên PostgreSQL thật; mỗi test rollback sau khi chạy. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, CartViewAdapter.class, CartPersistenceAdapter.class})
class CartViewAdapterIT {

    static final Instant T0 = Instant.parse("2026-12-10T08:00:00Z");
    static final CustomerId AN = new CustomerId(UUID.randomUUID());

    @Autowired
    CartViewAdapter adapter;

    @Autowired
    CartPersistenceAdapter carts;

    @Test
    @DisplayName("chưa có giỏ thì không có dòng nào")
    void no_cart_has_no_items() {
        assertThat(adapter.findItems(AN)).isEmpty();
    }

    @Test
    @DisplayName("các dòng theo thứ tự thêm vào")
    void items_in_insertion_order() {
        var second = new VariantId(UUID.randomUUID());
        var first = new VariantId(UUID.randomUUID());
        var cart = carts.lockFor(AN, T0);
        cart.setQuantity(first, 2, 5, T0);
        cart.setQuantity(second, 1, 5, T0.plusSeconds(1));
        carts.save(cart);

        assertThat(adapter.findItems(AN)).containsExactly(new Item(first, 2), new Item(second, 1));
    }
}
