package com.stridely.cart.adapter.in.web;

import com.stridely.cart.domain.exception.CartException;
import com.stridely.cart.domain.exception.CartFullException;
import com.stridely.cart.domain.exception.OutOfStockException;
import com.stridely.cart.domain.exception.VariantNotFoundException;
import com.stridely.cart.domain.model.Cart;
import com.stridely.shared.adapter.in.web.Problems;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Ánh xạ lỗi nghiệp vụ của cart sang Problem Details. Ưu tiên cao hơn {@code GlobalExceptionHandler}, vốn bắt mọi
 * {@code Exception} thành {@code 500}.
 */
@RestControllerAdvice(basePackageClasses = CartExceptionHandler.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class CartExceptionHandler {

    @ExceptionHandler(CartException.class)
    ProblemDetail handle(CartException e) {
        return switch (e) {
            // Không nói còn bao nhiêu: số tồn kho không công khai (docs/api.md mục 2.2)
            case OutOfStockException _ ->
                Problems.of(HttpStatus.CONFLICT, "out-of-stock", "Không đủ hàng", "Không đủ hàng cho số lượng này.");
            case CartFullException _ ->
                Problems.of(
                        HttpStatus.CONFLICT,
                        "cart-full",
                        "Giỏ hàng đã đầy",
                        "Giỏ hàng có tối đa " + Cart.MAX_ITEMS + " sản phẩm.");
            case VariantNotFoundException _ ->
                Problems.of(HttpStatus.NOT_FOUND, "not-found", "Không tìm thấy", "Không tìm thấy sản phẩm.");
        };
    }
}
