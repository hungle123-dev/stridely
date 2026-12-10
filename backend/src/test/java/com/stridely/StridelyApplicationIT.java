package com.stridely;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Khói (smoke): toàn app khởi động trên PostgreSQL thật, Flyway chạy, `ddl-auto=validate` qua, các đường chính sống. */
@SpringBootTest(properties = "stridely.cors.allowed-origins=http://localhost:3000")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class StridelyApplicationIT {

    @Autowired
    MockMvcTester mvc;

    @Test
    void health_is_up() {
        assertThat(mvc.get().uri("/actuator/health"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.status")
                .isEqualTo("UP");
    }

    @Test
    void categories_endpoint_answers_on_empty_database() {
        assertThat(mvc.get().uri("/api/v1/categories")).hasStatusOk().bodyJson().isEqualTo("[]");
    }

    @Test
    void products_endpoint_answers_on_empty_database() {
        assertThat(mvc.get().uri("/api/v1/products"))
                .hasStatusOk()
                .bodyJson()
                .isEqualTo("{\"items\":[],\"page\":0,\"limit\":20,\"totalItems\":0,\"totalPages\":0}");
    }

    @Test
    void openapi_spec_is_published_for_frontend_type_generation() {
        assertThat(mvc.get().uri("/v3/api-docs"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.paths['/api/v1/categories']")
                .isNotNull();
        assertThat(mvc.get().uri("/v3/api-docs"))
                .bodyJson()
                .extractingPath("$.paths['/api/v1/products'].get.parameters[*].name")
                .asArray()
                .contains("category", "size", "color", "minPrice", "maxPrice", "q", "sort", "page", "limit");
    }

    @Test
    void cors_allows_the_dev_frontend() {
        var result = mvc.options()
                .uri("/api/v1/categories")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET");

        assertThat(result).hasStatusOk().hasHeader("Access-Control-Allow-Origin", "http://localhost:3000");
    }

    /** Mặc định là từ chối: người chưa đăng nhập nhận 401, kể cả với đường dẫn không có (AuthorizationMatrixIT). */
    @Test
    void unknown_path_returns_problem_details() {
        assertThat(mvc.get().uri("/api/v1/does-not-exist")).hasStatus(401).hasContentType("application/problem+json");
    }
}
