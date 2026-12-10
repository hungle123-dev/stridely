package com.stridely.cart.application.port.out;

import com.stridely.cart.domain.model.CustomerId;
import com.stridely.cart.domain.model.VariantId;
import java.util.List;

/** Phía đọc: truy vấn thẳng các dòng giỏ, không dựng aggregate. Tên, giá, tồn kho lấy từ {@link VariantCatalogPort}. */
public interface CartViewPort {

    /** Theo thứ tự thêm vào; rỗng nếu chưa có giỏ. */
    List<Item> findItems(CustomerId customerId);

    record Item(VariantId variantId, int quantity) {}
}
