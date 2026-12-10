package com.stridely.cart.application.port.out;

import com.stridely.cart.domain.model.Cart;
import com.stridely.cart.domain.model.CustomerId;
import java.time.Instant;

public interface CartRepository {

    /**
     * Lấy và khóa giỏ tới hết transaction, tạo giỏ rỗng nếu chưa có. Hai tab cùng sửa giỏ phải xếp hàng, nếu không lần
     * ghi sau đè mất lần ghi trước.
     */
    Cart lockFor(CustomerId customerId, Instant now);

    void save(Cart cart);
}
