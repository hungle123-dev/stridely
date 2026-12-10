package com.stridely.cart.adapter.in.web;

import com.stridely.cart.application.command.RemoveCartItemCommand;
import com.stridely.cart.application.port.in.FindCartsQuery;
import com.stridely.cart.application.port.in.MergeCartUseCase;
import com.stridely.cart.application.port.in.RemoveCartItemUseCase;
import com.stridely.cart.application.port.in.SetCartItemQuantityUseCase;
import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import com.stridely.shared.adapter.in.web.AuthenticatedUser;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Giỏ của người đang đăng nhập (US-04). Mọi lần sửa trả lại cả giỏ, để frontend không phải gọi thêm {@code GET}. */
@RestController
@RequestMapping("/api/v1/cart")
class CartController {

    private final FindCartsQuery findCarts;
    private final SetCartItemQuantityUseCase setCartItemQuantity;
    private final RemoveCartItemUseCase removeCartItem;
    private final MergeCartUseCase mergeCart;

    CartController(
            FindCartsQuery findCarts,
            SetCartItemQuantityUseCase setCartItemQuantity,
            RemoveCartItemUseCase removeCartItem,
            MergeCartUseCase mergeCart) {
        this.findCarts = findCarts;
        this.setCartItemQuantity = setCartItemQuantity;
        this.removeCartItem = removeCartItem;
        this.mergeCart = mergeCart;
    }

    @GetMapping
    CartResponse cart(@AuthenticationPrincipal AuthenticatedUser user) {
        return cartOf(user);
    }

    @PutMapping("/items/{variantId}")
    CartResponse setItemQuantity(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID variantId,
            @Valid @RequestBody SetCartItemQuantityRequest body) {
        setCartItemQuantity.setQuantity(body.toCommand(customerId(user), new VariantId(variantId)));
        return cartOf(user);
    }

    @DeleteMapping("/items/{variantId}")
    CartResponse removeItem(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID variantId) {
        removeCartItem.remove(new RemoveCartItemCommand(customerId(user), new VariantId(variantId)));
        return cartOf(user);
    }

    @PostMapping("/merge")
    CartResponse merge(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody MergeCartRequest body) {
        mergeCart.merge(body.toCommand(customerId(user)));
        return cartOf(user);
    }

    private CartResponse cartOf(AuthenticatedUser user) {
        return CartResponse.from(findCarts.ofCustomer(customerId(user)));
    }

    private static CustomerId customerId(AuthenticatedUser user) {
        return new CustomerId(user.id());
    }
}
