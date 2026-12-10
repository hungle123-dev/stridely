package com.stridely.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
        @Valid @NotNull @DefaultValue Session session) {

    /**
     * @param secureCookie cookie session chỉ gửi qua HTTPS; tắt ở máy dev vì {@code http://localhost} không có HTTPS
     */
    public record Session(@DefaultValue("true") boolean secureCookie) {}
}
