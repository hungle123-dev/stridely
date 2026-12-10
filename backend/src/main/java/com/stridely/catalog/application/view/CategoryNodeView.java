package com.stridely.catalog.application.view;

import java.util.List;

/** Một nút trong cây danh mục. View phẳng, chỉ dữ liệu (coding-conventions mục 3.5). */
public record CategoryNodeView(String slug, String name, List<CategoryNodeView> children) {

    public CategoryNodeView {
        children = List.copyOf(children);
    }
}
