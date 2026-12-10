package com.stridely.catalog.adapter.in.web;

import com.stridely.catalog.application.view.CategoryNodeView;
import java.util.List;

record CategoryResponse(String slug, String name, List<CategoryResponse> children) {

    static CategoryResponse from(CategoryNodeView view) {
        return new CategoryResponse(
                view.slug(),
                view.name(),
                view.children().stream().map(CategoryResponse::from).toList());
    }
}
