package com.stridely.cart.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.stridely.cart.domain.exception.CartFullException;
import com.stridely.cart.domain.exception.OutOfStockException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CartTest {

    static final Instant T0 = Instant.parse("2026-12-10T08:00:00Z");
    static final Instant T1 = T0.plusSeconds(60);
    static final VariantId AERO_41 = variant();
    static final VariantId AERO_42 = variant();

    final Cart cart = Cart.create(new CustomerId(UUID.randomUUID()), T0);

    @Test
    @DisplayName("US-04: thêm cùng một biến thể hai lần thì giỏ có một dòng với số lượng 2")
    void same_variant_twice_is_one_line_with_quantity_two() {
        cart.setQuantity(AERO_41, 1, 5, T0);

        cart.setQuantity(AERO_41, 2, 5, T1);

        assertThat(cart.items()).singleElement().satisfies(item -> {
            assertThat(item.variantId()).isEqualTo(AERO_41);
            assertThat(item.quantity()).isEqualTo(2);
            assertThat(item.addedAt()).isEqualTo(T0);
        });
        assertThat(cart.updatedAt()).isEqualTo(T1);
    }

    @Test
    @DisplayName("US-04: tồn kho còn 3 mà đặt 5 thì báo hết hàng và giữ số lượng cũ")
    void more_than_stock_is_refused_and_keeps_the_old_quantity() {
        cart.setQuantity(AERO_41, 2, 3, T0);

        assertThatThrownBy(() -> cart.setQuantity(AERO_41, 5, 3, T1))
                .isInstanceOfSatisfying(
                        OutOfStockException.class,
                        e -> assertThat(e.variantId()).isEqualTo(AERO_41));
        assertThat(cart.items()).singleElement().extracting(CartItem::quantity).isEqualTo(2);
        assertThat(cart.updatedAt()).isEqualTo(T0);
    }

    @Test
    @DisplayName("số lượng phải từ 1 đến 10")
    void quantity_must_be_between_one_and_ten() {
        assertThatThrownBy(() -> cart.setQuantity(AERO_41, 0, 50, T0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> cart.setQuantity(AERO_41, CartItem.MAX_QUANTITY + 1, 50, T0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(cart.items()).isEmpty();
    }

    @Test
    @DisplayName("giỏ đủ 20 dòng thì không thêm được biến thể mới, nhưng vẫn sửa được dòng đã có")
    void a_full_cart_refuses_new_variants_but_accepts_changes() {
        var first = variant();
        cart.setQuantity(first, 1, 5, T0);
        for (int i = 1; i < Cart.MAX_ITEMS; i++) {
            cart.setQuantity(variant(), 1, 5, T0);
        }

        assertThatThrownBy(() -> cart.setQuantity(variant(), 1, 5, T1)).isInstanceOf(CartFullException.class);
        cart.setQuantity(first, 3, 5, T1);

        assertThat(cart.items())
                .hasSize(Cart.MAX_ITEMS)
                .first()
                .extracting(CartItem::quantity)
                .isEqualTo(3);
    }

    @Test
    @DisplayName("xóa một dòng; xóa dòng không có thì không đổi gì")
    void remove_is_idempotent() {
        cart.setQuantity(AERO_41, 1, 5, T0);
        cart.setQuantity(AERO_42, 1, 5, T0);

        cart.remove(AERO_41, T1);
        cart.remove(AERO_41, T1.plusSeconds(60));

        assertThat(cart.items()).extracting(CartItem::variantId).containsExactly(AERO_42);
        assertThat(cart.updatedAt()).isEqualTo(T1);
    }

    @Test
    @DisplayName("các dòng giữ thứ tự thêm vào")
    void items_keep_insertion_order() {
        cart.setQuantity(AERO_42, 1, 5, T0);
        cart.setQuantity(AERO_41, 1, 5, T1);
        cart.setQuantity(AERO_42, 2, 5, T1);

        assertThat(cart.items()).extracting(CartItem::variantId).containsExactly(AERO_42, AERO_41);
    }

    @Test
    @DisplayName("US-04: gộp giỏ tạm cộng dồn số lượng của cùng biến thể")
    void merge_adds_up_quantities() {
        cart.setQuantity(AERO_41, 1, 10, T0);

        cart.merge(AERO_41, 2, 10, T1);
        cart.merge(AERO_42, 1, 10, T1);

        assertThat(cart.items())
                .extracting(CartItem::variantId, CartItem::quantity)
                .containsExactly(tuple(AERO_41, 3), tuple(AERO_42, 1));
    }

    @Test
    @DisplayName("gộp không báo lỗi: cắt về tồn kho và giới hạn 10, bỏ dòng hết hàng")
    void merge_caps_instead_of_failing() {
        cart.setQuantity(AERO_41, 8, 50, T0);

        cart.merge(AERO_41, 5, 50, T1);
        cart.merge(AERO_42, 4, 2, T1);
        cart.merge(variant(), 1, 0, T1);

        assertThat(cart.items()).extracting(CartItem::quantity).containsExactly(CartItem.MAX_QUANTITY, 2);
    }

    @Test
    @DisplayName("gộp không bao giờ giảm số lượng đã có, kể cả khi tồn kho vừa giảm")
    void merge_never_lowers_a_quantity() {
        cart.setQuantity(AERO_41, 4, 4, T0);

        cart.merge(AERO_41, 1, 2, T1);

        assertThat(cart.items()).singleElement().extracting(CartItem::quantity).isEqualTo(4);
        assertThat(cart.updatedAt()).isEqualTo(T0);
    }

    @Test
    @DisplayName("gộp vào giỏ đã đầy thì bỏ qua biến thể mới")
    void merge_into_a_full_cart_skips_new_variants() {
        for (int i = 0; i < Cart.MAX_ITEMS; i++) {
            cart.setQuantity(variant(), 1, 5, T0);
        }

        cart.merge(AERO_41, 1, 5, T1);

        assertThat(cart.items())
                .hasSize(Cart.MAX_ITEMS)
                .extracting(CartItem::variantId)
                .doesNotContain(AERO_41);
    }

    private static VariantId variant() {
        return new VariantId(UUID.randomUUID());
    }
}
