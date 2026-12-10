package com.stridely.cart.application.port.in;

import com.stridely.cart.application.command.RemoveCartItemCommand;

public interface RemoveCartItemUseCase {

    /** Dòng không có thì không làm gì. */
    void remove(RemoveCartItemCommand command);
}
