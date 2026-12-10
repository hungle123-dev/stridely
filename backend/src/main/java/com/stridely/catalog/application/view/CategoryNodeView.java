package com.stridely.catalog.application.view;

import java.util.List;

/** Một nút trong cây danh mục. */
public record CategoryNodeView(String slug, String name, List<CategoryNodeView> children) {

    public CategoryNodeView {
        children = List.copyOf(children);
    }
}
