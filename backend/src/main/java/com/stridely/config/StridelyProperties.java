package com.stridely.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Cấu hình riêng của Stridely ({@code stridely.*}). Sai cấu hình thì app không khởi động (docs/architecture.md mục
 * 5.3).
 */
@Validated
@ConfigurationProperties("stridely")
public record StridelyProperties(
        @Valid @NotNull @DefaultValue Cors cors) {

    /**
     * @param allowedOrigins origin được gọi API từ trình duyệt. Lúc dev là {@code http://localhost:3000}; khi deploy
     *     cùng domain qua Nginx thì để trống (ADR-0003).
     */
    public record Cors(@NotNull @DefaultValue List<String> allowedOrigins) {}
}
