package com.stridely.catalog.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.stridely.catalog.application.port.in.ListCategoriesQuery;
import com.stridely.catalog.application.view.CategoryNodeView;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Adapter web: chỉ kiểm hợp đồng HTTP (URL, status, JSON, lỗi); use case là mock. */
@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    ListCategoriesQuery listCategories;

    @Test
    void returns_category_tree_as_json() {
        given(listCategories.tree())
                .willReturn(List.of(new CategoryNodeView(
                        "shoes", "Giày", List.of(new CategoryNodeView("running", "Giày chạy bộ", List.of())))));

        var result = mvc.get()
                .uri("/api/v1/categories")
                .accept(MediaType.APPLICATION_JSON)
                .exchange();

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$[0].slug").isEqualTo("shoes");
        assertThat(result).bodyJson().extractingPath("$[0].children[0].name").isEqualTo("Giày chạy bộ");
        assertThat(result).containsHeader("X-Request-Id");
    }

    @Test
    void unexpected_error_becomes_generic_500_with_request_id() {
        given(listCategories.tree()).willThrow(new IllegalStateException("db password is hunter2"));

        var result = mvc.get()
                .uri("/api/v1/categories")
                .header("X-Request-Id", "req-123")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(result).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(result)
                .bodyJson()
                .extractingPath("$.type")
                .isEqualTo("https://stridely.dev/problems/internal-error");
        assertThat(result).bodyJson().extractingPath("$.requestId").isEqualTo("req-123");
        assertThat(result).bodyText().doesNotContain("hunter2", "IllegalStateException");
    }
}
