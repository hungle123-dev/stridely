package com.stridely.catalog.application.port.in;

import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;

public interface FindProductsQuery {

    Page<ProductSummaryView> search(ProductFilter filter, ProductSort sort, PageRequest page);
}
