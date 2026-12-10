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
import com.stridely.catalog.application.view.ProductDetailView;
import com.stridely.catalog.application.view.ProductSummaryView;
import com.stridely.catalog.domain.exception.ProductNotFoundException;
import com.stridely.catalog.domain.model.Gender;
import com.stridely.shared.application.Page;
import com.stridely.shared.application.PageRequest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Hợp đồng HTTP của {@code GET /api/v1/products} và {@code /products/{slug}}: tham số, JSON trả về, các lỗi. */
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

    @Test
    @DisplayName("US-02: chi tiết có biến thể kèm còn hàng, tiền là chuỗi, không có số tồn kho")
    void detail_returns_variants_and_images() {
        var variantId = UUID.fromString("0198f0a4-7b1c-7000-8000-000000000041");
        given(findProducts.bySlug("aero-run"))
                .willReturn(new ProductDetailView(
                        "aero-run",
                        "Aero Run",
                        "Nhẹ, êm.",
                        "MEN",
                        "running",
                        "Giày chạy bộ",
                        List.of(
                                new ProductDetailView.Variant(variantId, "AR-BLA-41", "41", "black", 1_890_000, true),
                                new ProductDetailView.Variant(
                                        UUID.randomUUID(), "AR-BLA-40", "40", "black", 1_790_000, false)),
                        List.of(new ProductDetailView.Image("https://img.test/front.jpg", null))));

        var result = mvc.get().uri("/api/v1/products/aero-run").exchange();

        assertThat(result).hasStatusOk();
        var json = assertThat(result).bodyJson();
        json.extractingPath("$.slug").isEqualTo("aero-run");
        json.extractingPath("$.description").isEqualTo("Nhẹ, êm.");
        json.extractingPath("$.category.name").isEqualTo("Giày chạy bộ");
        json.extractingPath("$.priceFrom.amount").isEqualTo("1790000");
        json.extractingPath("$.images[0].url").isEqualTo("https://img.test/front.jpg");
        json.extractingPath("$.variants[0].id").isEqualTo(variantId.toString());
        json.extractingPath("$.variants[0].sku").isEqualTo("AR-BLA-41");
        json.extractingPath("$.variants[0].price.amount").isEqualTo("1890000");
        json.extractingPath("$.variants[0].inStock").isEqualTo(true);
        json.extractingPath("$.variants[1].inStock").isEqualTo(false);
        json.extractingPath("$.variants[0]").asMap().doesNotContainKeys("onHand", "stock", "quantity");
    }

    @Test
    @DisplayName("US-02: không có sản phẩm thì 404 not-found kèm requestId")
    void unknown_product_gives_404() {
        given(findProducts.bySlug("missing")).willThrow(new ProductNotFoundException("missing"));

        var result = mvc.get()
                .uri("/api/v1/products/missing")
                .header("X-Request-Id", "req-404")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(result).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        var json = assertThat(result).bodyJson();
        json.extractingPath("$.type").isEqualTo("https://stridely.dev/problems/not-found");
        json.extractingPath("$.requestId").isEqualTo("req-404");
    }

    @Test
    void detail_rejects_query_parameters() {
        var result = mvc.get().uri("/api/v1/products/aero-run?size=42").exchange();

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().extractingPath("$.errors[0].code").isEqualTo("unknown-parameter");
    }
}
