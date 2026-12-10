package com.stridely.catalog.application.port.out;

import com.stridely.catalog.application.view.VariantView;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Phía đọc của biến thể, cho {@code CatalogApi}: truy vấn thẳng ra view, không dựng aggregate. */
public interface VariantViewPort {

    /** Cùng luật với {@code ProductViewPort}: chỉ biến thể có dòng tồn kho của sản phẩm {@code ACTIVE}. */
    List<VariantView> findByIds(Collection<UUID> ids);
}
