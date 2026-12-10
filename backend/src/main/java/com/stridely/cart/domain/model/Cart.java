package com.stridely.cart.domain.model;

import com.stridely.cart.domain.exception.CartFullException;
import com.stridely.cart.domain.exception.OutOfStockException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Giỏ hàng của một người (US-04): mỗi biến thể một dòng, tối đa {@value #MAX_ITEMS} dòng. Giỏ không giữ hàng; nó chỉ
 * từ chối số lượng lớn hơn tồn kho lúc đặt, để khách biết sớm thay vì tới lúc đặt hàng mới biết.
 */
public final class Cart {

    public static final int MAX_ITEMS = 20;

    private final CustomerId owner;
    // Giữ thứ tự thêm vào để giỏ hiện các dòng ổn định, dòng mới ở cuối
    private final Map<VariantId, CartItem> items;
    private Instant updatedAt;

    private Cart(CustomerId owner, List<CartItem> items, Instant updatedAt) {
        this.owner = Objects.requireNonNull(owner, "owner");
        this.items = new LinkedHashMap<>();
        items.forEach(item -> this.items.put(item.variantId(), item));
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /** Giỏ rỗng, tạo lần đầu người dùng ghi vào giỏ. */
    public static Cart create(CustomerId owner, Instant now) {
        return new Cart(owner, List.of(), now);
    }

    public static Cart restore(CustomerId owner, List<CartItem> items, Instant updatedAt) {
        return new Cart(owner, items, updatedAt);
    }

    /**
     * Đặt số lượng tuyệt đối của một biến thể, thêm dòng nếu chưa có.
     *
     * @param onHand tồn kho hiện tại của biến thể
     * @throws OutOfStockException số lượng lớn hơn tồn kho; giỏ giữ nguyên
     * @throws CartFullException biến thể chưa có trong giỏ và giỏ đã đủ {@value #MAX_ITEMS} dòng
     */
    public void setQuantity(VariantId variantId, int quantity, int onHand, Instant now) {
        if (quantity > onHand) {
            throw new OutOfStockException(variantId);
        }
        var item = items.get(variantId);
        if (item != null) {
            item.changeQuantity(quantity);
        } else if (items.size() >= MAX_ITEMS) {
            throw new CartFullException();
        } else {
            items.put(variantId, CartItem.create(variantId, quantity, now));
        }
        updatedAt = now;
    }

    /** Xóa một dòng; dòng không có thì không làm gì, để gửi lại {@code DELETE} vẫn cùng kết quả. */
    public void remove(VariantId variantId, Instant now) {
        if (items.remove(variantId) != null) {
            updatedAt = now;
        }
    }

    /**
     * Gộp một dòng của giỏ tạm (lưu ở trình duyệt khi chưa đăng nhập) vào giỏ. Không bao giờ báo lỗi: số lượng cộng dồn
     * rồi cắt về giới hạn và tồn kho, dòng không thêm được thì bỏ qua. Khách vừa đăng nhập không nên gặp lỗi vì giỏ cũ
     * của chính mình; giỏ sau khi gộp cho họ thấy kết quả.
     *
     * @param onHand tồn kho hiện tại của biến thể
     */
    public void merge(VariantId variantId, int quantity, int onHand, Instant now) {
        var item = items.get(variantId);
        int current = item == null ? 0 : item.quantity();
        int merged = Math.min(Math.min(current + quantity, CartItem.MAX_QUANTITY), onHand);
        if (merged <= current) {
            return;
        }
        if (item != null) {
            item.changeQuantity(merged);
        } else if (items.size() < MAX_ITEMS) {
            items.put(variantId, CartItem.create(variantId, merged, now));
        } else {
            return;
        }
        updatedAt = now;
    }

    public CustomerId owner() {
        return owner;
    }

    /** Các dòng theo thứ tự thêm vào. */
    public List<CartItem> items() {
        return List.copyOf(items.values());
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    /** Định danh là chủ giỏ: mỗi người một giỏ. */
    @Override
    public boolean equals(Object o) {
        return o instanceof Cart other && owner.equals(other.owner);
    }

    @Override
    public int hashCode() {
        return owner.hashCode();
    }
}
