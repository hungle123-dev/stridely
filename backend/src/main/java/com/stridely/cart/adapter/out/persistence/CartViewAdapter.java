package com.stridely.cart.adapter.out.persistence;

import com.stridely.cart.application.port.out.CartViewPort;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class CartViewAdapter implements CartViewPort {

    private final JdbcClient jdbc;

    CartViewAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Item> findItems(CustomerId customerId) {
        return jdbc.sql("""
                        SELECT variant_id, quantity
                        FROM cart_items
                        WHERE user_id = :userId
                        ORDER BY added_at, variant_id
                        """)
                .param("userId", customerId.value())
                .query((rs, row) ->
                        new Item(new VariantId(rs.getObject("variant_id", UUID.class)), rs.getInt("quantity")))
                .list();
    }
}
