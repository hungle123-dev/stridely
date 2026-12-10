package com.stridely.cart.application;

import com.stridely.cart.application.port.out.CartRepository;
import com.stridely.cart.application.port.out.CartViewPort;
import com.stridely.cart.domain.model.Cart;
import com.stridely.cart.domain.model.CartItem;
import com.stridely.cart.domain.model.CustomerId;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Fake dùng chung cho test tầng application, cài cả phía ghi lẫn phía đọc trên cùng dữ liệu. Bản thật khóa dòng bằng
 * {@code SELECT ... FOR UPDATE}; ở đây một luồng.
 */
public class InMemoryCartRepository implements CartRepository, CartViewPort {

    private final Map<CustomerId, Cart> carts = new HashMap<>();

    @Override
    public Cart lockFor(CustomerId customerId, Instant now) {
        var saved = carts.get(customerId);
        // Trả bản sao như database: sửa giỏ mà không save thì không có tác dụng
        return saved == null ? Cart.create(customerId, now) : copy(saved);
    }

    @Override
    public void save(Cart cart) {
        carts.put(cart.owner(), copy(cart));
    }

    @Override
    public List<Item> findItems(CustomerId customerId) {
        return find(customerId).map(Cart::items).orElse(List.of()).stream()
                .map(item -> new Item(item.variantId(), item.quantity()))
                .toList();
    }

    public Optional<Cart> find(CustomerId customerId) {
        return Optional.ofNullable(carts.get(customerId)).map(InMemoryCartRepository::copy);
    }

    private static Cart copy(Cart cart) {
        return Cart.restore(
                cart.owner(),
                cart.items().stream()
                        .map(item -> CartItem.restore(item.variantId(), item.quantity(), item.addedAt()))
                        .toList(),
                cart.updatedAt());
    }
}
