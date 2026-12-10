package com.stridely.catalog.application.service;

import com.stridely.catalog.application.port.in.FindProductsQuery;
import com.stridely.catalog.application.port.out.ProductViewPort;
import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductDetailView;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.catalog.domain.exception.ProductNotFoundException;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;
import com.stridely.shared.application.ReadOnlyUseCase;

/** Luật lọc nằm trong SQL của adapter; service chỉ là ranh giới transaction read-only. */
@ReadOnlyUseCase
class FindProductsService implements FindProductsQuery {

    private final ProductViewPort products;

    FindProductsService(ProductViewPort products) {
        this.products = products;
    }

    @Override
    public Page<ProductSummaryView> search(ProductFilter filter, ProductSort sort, PageRequest page) {
        return products.search(filter, sort, page);
    }

    @Override
    public ProductDetailView bySlug(String slug) {
        return products.findBySlug(slug).orElseThrow(() -> new ProductNotFoundException(slug));
    }
}
