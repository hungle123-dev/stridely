package com.stridely.catalog.domain.exception;

import com.stridely.shared.domain.DomainException;

/**
 * Lỗi nghiệp vụ của module catalog. {@code sealed} để {@code CatalogExceptionHandler} phải ánh xạ đủ mọi lỗi: thêm lỗi
 * mới mà quên ánh xạ là lỗi biên dịch (docs/architecture.md mục 5.1).
 */
public abstract sealed class CatalogException extends DomainException permits ProductNotFoundException {

    protected CatalogException(String message) {
        super(message);
    }
}
