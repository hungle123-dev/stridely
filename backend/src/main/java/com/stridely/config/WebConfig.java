package com.stridely.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(StridelyProperties.class)
class WebConfig implements WebMvcConfigurer {

    private final StridelyProperties properties;

    WebConfig(StridelyProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new StrictQueryParamsInterceptor()).addPathPatterns("/api/**");
    }

    /** CORS chỉ cần lúc dev (hai origin). Cookie refresh cần {@code allowCredentials} (ADR-0003). */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        var origins = properties.cors().allowedOrigins();
        if (origins.isEmpty()) {
            return;
        }
        registry.addMapping("/api/**")
                .allowedOrigins(origins.toArray(String[]::new))
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("Authorization", "Content-Type", "Idempotency-Key", CorrelationIdFilter.HEADER)
                .exposedHeaders("Location", CorrelationIdFilter.HEADER)
                .allowCredentials(true);
    }
}
