package com.stridely.catalog.adapter.in.web;

import com.stridely.catalog.application.port.in.ListCategoriesQuery;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
class CategoryController {

    private final ListCategoriesQuery listCategories;

    CategoryController(ListCategoriesQuery listCategories) {
        this.listCategories = listCategories;
    }

    /** Cây danh mục (api.md mục 2.2). Công khai, không cần đăng nhập. */
    @GetMapping
    List<CategoryResponse> tree() {
        return listCategories.tree().stream().map(CategoryResponse::from).toList();
    }
}
