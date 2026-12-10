package com.stridely.cart.application.port.in;

import com.stridely.cart.application.command.SetCartItemQuantityCommand;
import com.stridely.cart.domain.exception.CartFullException;
import com.stridely.cart.domain.exception.OutOfStockException;
import com.stridely.cart.domain.exception.VariantNotFoundException;

public interface SetCartItemQuantityUseCase {

    /**
     * @throws VariantNotFoundException không có biến thể đang bán với ID này
     * @throws OutOfStockException số lượng lớn hơn tồn kho; giỏ giữ nguyên
     * @throws CartFullException biến thể mới mà giỏ đã đầy
     */
    void setQuantity(SetCartItemQuantityCommand command);
}
