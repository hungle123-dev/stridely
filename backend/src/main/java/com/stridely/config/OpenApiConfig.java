package com.stridely.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import java.util.ArrayList;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI là hợp đồng với frontend: frontend sinh kiểu TypeScript từ {@code /v3/api-docs} (G4.02, architecture.md
 * mục 6.2).
 */
@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

    @Bean
    OpenAPI stridelyOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Stridely API")
                        .version("v1")
                        .description("REST API của Stridely, xem docs/api.md"));
    }

    /**
     * Mọi trường của response là bắt buộc, để kiểu sinh ra ở frontend không toàn {@code field?: T}. Khi có trường thật
     * sự tùy chọn (bị bỏ khỏi JSON khi không có giá trị, api.md mục 1), cần đánh dấu riêng cho trường đó.
     */
    @Bean
    OpenApiCustomizer allPropertiesRequired() {
        return openApi -> {
            if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
                return;
            }
            openApi.getComponents().getSchemas().values().forEach(schema -> {
                if (schema.getProperties() != null) {
                    schema.setRequired(new ArrayList<>(schema.getProperties().keySet()));
                }
            });
        };
    }
}
