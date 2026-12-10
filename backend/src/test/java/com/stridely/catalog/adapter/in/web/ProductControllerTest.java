package com.stridely.catalog.adapter.in.web;

import static com.stridely.catalog.application.query.ProductFilterBuilder.noFilter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import com.stridely.catalog.application.port.in.FindProductsQuery;
import com.stridely.catalog.application.query.ProductFilter;
import com.stridely.catalog.application.query.ProductSort;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.catalog.domain.model.Gender;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Hợp đồng HTTP của {@code GET /api/v1/products}: tham số thành bộ lọc, JSON trả về, các lỗi 400. */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    FindProductsQuery findProducts;

    @BeforeEach
    void noProductsByDefault() {
        given(findProducts.search(any(), any(), any())).willReturn(new Page<>(List.of(), PageRequest.first(), 0));
    }

    @Test
    void returns_a_page_with_money_as_string() {
        var airRunner =
                new ProductSummaryView("aero-run-3", "Aero Run 3", "MEN", "running", "Giày chạy bộ", 1_890_000, true);
        given(findProducts.search(any(), any(), any()))
                .willReturn(new Page<>(List.of(airRunner), PageRequest.first(), 41));

        var result = mvc.get().uri("/api/v1/products").exchange();

        assertThat(result).hasStatusOk();
        var json = assertThat(result).bodyJson();
        json.extractingPath("$.items[0].slug").isEqualTo("aero-run-3");
        json.extractingPath("$.items[0].category.name").isEqualTo("Giày chạy bộ");
        json.extractingPath("$.items[0].priceFrom.amount").isEqualTo("1890000");
        json.extractingPath("$.items[0].priceFrom.currency").isEqualTo("VND");
        json.extractingPath("$.items[0].inStock").isEqualTo(true);
        json.extractingPath("$.totalItems").isEqualTo(41);
        json.extractingPath("$.totalPages").isEqualTo(3);
    }

    @Test
    void without_parameters_uses_no_filter_newest_first_page() {
        mvc.get().uri("/api/v1/products").exchange();

        then(findProducts).should().search(noFilter(), ProductSort.NEWEST, PageRequest.first());
    }

    @Test
    void maps_every_parameter() {
        mvc.get()
                .uri("/api/v1/products?category=running&gender=WOMEN&size=42&color=black"
                        + "&minPrice=1000000&maxPrice=2000000&q=aero&sort=price_asc&page=2&limit=10")
                .exchange();

        var expectedFilter = new ProductFilter("running", Gender.WOMEN, "42", "black", 1_000_000L, 2_000_000L, "aero");
        then(findProducts).should().search(expectedFilter, ProductSort.PRICE_ASC, new PageRequest(2, 10));
    }

    @ParameterizedTest(name = "?{0} -> {1}: {2}")
    @CsvSource({
        "limit=101,             limit,    too-large",
        "limit=0,               limit,    too-small",
        "page=-1,               page,     too-small",
        "page=abc,              page,     invalid-format",
        "sort=cheapest,         sort,     not-allowed",
        "gender=men,            gender,   not-allowed",
        "sizes=42,              sizes,    unknown-parameter",
        "minPrice=5&maxPrice=1, maxPrice, less-than-min-price",
    })
    void invalid_parameter_gives_400_naming_the_field(String query, String field, String code) {
        var result = mvc.get()
                .uri("/api/v1/products?" + query)
                .header("X-Request-Id", "req-400")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        var json = assertThat(result).bodyJson();
        json.extractingPath("$.type").isEqualTo("https://stridely.dev/problems/invalid-input");
        json.extractingPath("$.errors[0].field").isEqualTo(field);
        json.extractingPath("$.errors[0].code").isEqualTo(code);
        json.extractingPath("$.requestId").isEqualTo("req-400");
        then(findProducts).should(never()).search(any(), any(), any());
    }
}
