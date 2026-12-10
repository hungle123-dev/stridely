package com.stridely.cart.application.port.in;

import com.stridely.cart.application.command.MergeCartCommand;

public interface MergeCartUseCase {

    /** Không báo lỗi: dòng nào không gộp được (hết hàng, sản phẩm đã ẩn, giỏ đầy) thì bỏ qua. */
    void merge(MergeCartCommand command);
}
