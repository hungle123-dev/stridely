package com.stridely.cart.domain.exception;

import com.stridely.shared.domain.DomainException;

/**
 * Lỗi nghiệp vụ của module cart. {@code sealed} để {@code CartExceptionHandler} phải ánh xạ đủ mọi lỗi: thêm lỗi mới
 * mà quên ánh xạ là lỗi biên dịch (docs/architecture.md mục 5.1).
 */
public abstract sealed class CartException extends DomainException
        permits CartFullException, OutOfStockException, VariantNotFoundException {

    protected CartException(String message) {
        super(message);
    }
}
