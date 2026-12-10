package com.stridely.cart.adapter.out.persistence;

import com.stridely.cart.application.port.out.CartRepository;
import com.stridely.cart.domain.model.Cart;
import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * SQL thẳng thay vì JPA, như {@code LoginAttemptsPersistenceAdapter}: cần {@code INSERT ... ON CONFLICT DO NOTHING}
 * rồi {@code SELECT ... FOR UPDATE}, để hai tab cùng ghi giỏ lần đầu không cùng tạo giỏ, và các lần ghi sau xếp hàng
 * thay vì đè lên nhau.
 */
@Component
class CartPersistenceAdapter implements CartRepository {

    private final JdbcClient jdbc;

    CartPersistenceAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Cart lockFor(CustomerId customerId, Instant now) {
        jdbc.sql("INSERT INTO carts (user_id, updated_at) VALUES (:userId, :now) ON CONFLICT (user_id) DO NOTHING")
                .param("userId", customerId.value())
                .param("now", Timestamp.from(now))
                .update();
        var updatedAt = jdbc.sql("SELECT updated_at FROM carts WHERE user_id = :userId FOR UPDATE")
                .param("userId", customerId.value())
                .query((rs, row) -> rs.getTimestamp("updated_at").toInstant())
                .single();
        var items = jdbc.sql("""
                        SELECT variant_id, quantity, added_at
                        FROM cart_items
                        WHERE user_id = :userId
                        ORDER BY added_at, variant_id
                        """)
                .param("userId", customerId.value())
                .query((rs, row) -> CartItem.restore(
                        new VariantId(rs.getObject("variant_id", UUID.class)),
                        rs.getInt("quantity"),
                        rs.getTimestamp("added_at").toInstant()))
                .list();
        return Cart.restore(customerId, items, updatedAt);
    }

    /** Giỏ có tối đa 20 dòng nên ghi lại cả giỏ: đơn giản hơn tính dòng nào thêm, sửa, xóa. */
    @Override
    public void save(Cart cart) {
        var userId = cart.owner().value();
        jdbc.sql("UPDATE carts SET updated_at = :updatedAt WHERE user_id = :userId")
                .param("updatedAt", Timestamp.from(cart.updatedAt()))
                .param("userId", userId)
                .update();
        jdbc.sql("DELETE FROM cart_items WHERE user_id = :userId")
                .param("userId", userId)
                .update();
        for (var item : cart.items()) {
            jdbc.sql("""
                            INSERT INTO cart_items (user_id, variant_id, quantity, added_at)
                            VALUES (:userId, :variantId, :quantity, :addedAt)
                            """)
                    .param("userId", userId)
                    .param("variantId", item.variantId().value())
                    .param("quantity", item.quantity())
                    .param("addedAt", Timestamp.from(item.addedAt()))
                    .update();
        }
    }
}
