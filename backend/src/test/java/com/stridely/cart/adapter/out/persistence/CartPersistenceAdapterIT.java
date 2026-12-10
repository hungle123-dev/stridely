package com.stridely.cart.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.stridely.TestcontainersConfiguration;
import com.stridely.cart.domain.model.CartItem;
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

/** Giỏ trên PostgreSQL thật; mỗi test rollback sau khi chạy. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, CartPersistenceAdapter.class})
class CartPersistenceAdapterIT {

    static final Instant T0 = Instant.parse("2026-12-10T08:00:00Z");
    static final Instant T1 = T0.plusSeconds(60);
    static final CustomerId AN = new CustomerId(UUID.randomUUID());
    static final VariantId AERO_41 = new VariantId(UUID.randomUUID());
    static final VariantId AERO_42 = new VariantId(UUID.randomUUID());

    @Autowired
    CartPersistenceAdapter adapter;

    @Test
    @DisplayName("người chưa có giỏ thì tạo giỏ rỗng")
    void creates_an_empty_cart() {
        var cart = adapter.lockFor(AN, T0);

        assertThat(cart.owner()).isEqualTo(AN);
        assertThat(cart.items()).isEmpty();
        assertThat(cart.updatedAt()).isEqualTo(T0);
    }

    @Test
    @DisplayName("lưu dòng thêm, sửa, xóa rồi đọc lại đúng số lượng và thứ tự")
    void saves_added_changed_and_removed_items() {
        var cart = adapter.lockFor(AN, T0);
        cart.setQuantity(AERO_42, 1, 5, T0);
        cart.setQuantity(AERO_41, 1, 5, T0.plusSeconds(1));
        adapter.save(cart);

        var reloaded = adapter.lockFor(AN, T1);
        reloaded.setQuantity(AERO_41, 3, 5, T1);
        reloaded.setQuantity(new VariantId(UUID.randomUUID()), 1, 5, T1);
        reloaded.remove(reloaded.items().getLast().variantId(), T1);
        adapter.save(reloaded);

        var saved = adapter.lockFor(AN, T1.plusSeconds(60));
        assertThat(saved.items())
                .extracting(CartItem::variantId, CartItem::quantity)
                .containsExactly(tuple(AERO_42, 1), tuple(AERO_41, 3));
        assertThat(saved.updatedAt()).isEqualTo(T1);
    }

    @Test
    @DisplayName("giỏ của người này không lẫn với người khác")
    void carts_are_per_customer() {
        var anCart = adapter.lockFor(AN, T0);
        anCart.setQuantity(AERO_41, 2, 5, T0);
        adapter.save(anCart);

        assertThat(adapter.lockFor(new CustomerId(UUID.randomUUID()), T0).items())
                .isEmpty();
    }
}
