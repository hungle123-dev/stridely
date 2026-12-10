package com.stridely.catalog.application.port.out;

import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;

/** Phía đọc: truy vấn thẳng ra view, không dựng aggregate. */
public interface ProductViewPort {

    /** Chỉ sản phẩm {@code ACTIVE} có ít nhất một biến thể. */
    Page<ProductSummaryView> search(ProductFilter filter, ProductSort sort, PageRequest page);
}
