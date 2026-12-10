package com.stridely.cart.application.port.in;

import com.stridely.cart.application.view.CartView;
import com.stridely.cart.domain.model.CustomerId;

public interface FindCartsQuery {

    /** Người chưa có giỏ thì nhận giỏ rỗng. */
    CartView ofCustomer(CustomerId customerId);
}
