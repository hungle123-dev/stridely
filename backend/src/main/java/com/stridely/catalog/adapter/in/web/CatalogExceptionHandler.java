package com.stridely.catalog.adapter.in.web;

import com.stridely.catalog.domain.exception.CatalogException;
import com.stridely.catalog.domain.exception.ProductNotFoundException;
import com.stridely.shared.adapter.in.web.Problems;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Ánh xạ lỗi nghiệp vụ của catalog sang Problem Details. Ưu tiên cao hơn {@code GlobalExceptionHandler}, vốn bắt mọi
 * {@code Exception} thành {@code 500}.
 */
@RestControllerAdvice(basePackageClasses = CatalogExceptionHandler.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class CatalogExceptionHandler {

    @ExceptionHandler(CatalogException.class)
    ProblemDetail handle(CatalogException e) {
        return switch (e) {
            case ProductNotFoundException x ->
                Problems.of(HttpStatus.NOT_FOUND, "not-found", "Không tìm thấy", "Không tìm thấy sản phẩm.");
        };
    }
}
