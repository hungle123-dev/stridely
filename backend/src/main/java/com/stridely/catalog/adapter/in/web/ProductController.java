package com.stridely.catalog.adapter.in.web;

import com.stridely.catalog.application.port.in.FindProductsQuery;
import com.stridely.shared.adapter.in.web.PageResponse;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
class ProductController {

    private final FindProductsQuery findProducts;

    ProductController(FindProductsQuery findProducts) {
        this.findProducts = findProducts;
    }

    @GetMapping
    PageResponse<ProductSummaryResponse> search(@Valid @ParameterObject ProductSearchRequest request) {
        var products = findProducts.search(request.toFilter(), request.toSort(), request.toPageRequest());
        return PageResponse.from(products, ProductSummaryResponse::from);
    }

    /** Slug sai định dạng cũng là "không tìm thấy" ({@code 404}), không phải {@code 400}: không có gì để sửa. */
    @GetMapping("/{slug}")
    ProductDetailResponse detail(@PathVariable String slug) {
        return ProductDetailResponse.from(findProducts.bySlug(slug));
    }
}
