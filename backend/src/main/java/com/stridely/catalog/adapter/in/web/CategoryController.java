package com.stridely.catalog.adapter.in.web;

import com.stridely.catalog.application.port.in.FindCategoriesQuery;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
class CategoryController {

    private final FindCategoriesQuery findCategories;

    CategoryController(FindCategoriesQuery findCategories) {
        this.findCategories = findCategories;
    }

    @GetMapping
    List<CategoryResponse> tree() {
        return findCategories.tree().stream().map(CategoryResponse::from).toList();
    }
}
