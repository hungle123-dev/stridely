package com.stridely.catalog.application.port.in;

import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductDetailView;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.catalog.domain.exception.ProductNotFoundException;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;

public interface FindProductsQuery {

    Page<ProductSummaryView> search(ProductFilter filter, ProductSort sort, PageRequest page);

    /**
     * Sản phẩm khách xem được: {@code ACTIVE} và có ít nhất một biến thể (US-02).
     *
     * @throws ProductNotFoundException không có, chưa bán hoặc đã ẩn
     */
    ProductDetailView bySlug(String slug);
}
