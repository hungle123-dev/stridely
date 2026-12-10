package com.stridely.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Ai được gọi gì (ADR-0003, docs/api.md mục 1.1). Mặc định là từ chối: endpoint mới quên khai báo thì đòi đăng nhập,
 * không vô tình mở cho mọi người (G8.03 mục 11).
 *
 * <ul>
 *   <li>Đăng nhập lưu trong session phía server (Spring Session JDBC), trình duyệt chỉ giữ cookie {@code HttpOnly}.
 *   <li>CSRF kiểu SPA: cookie {@code XSRF-TOKEN} đọc được bằng JavaScript, frontend gửi lại qua header
 *       {@code X-XSRF-TOKEN}. Trang khác không đọc được cookie của mình nên không giả được header.
 *   <li>401 và 403 đi qua {@link GlobalExceptionHandler} để có cùng dạng Problem Details với mọi lỗi khác.
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

    @Bean
    SecurityFilterChain api(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver)
            throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        // Khách vãng lai được xem hàng (US-01, US-02)
                        .requestMatchers(HttpMethod.GET, "/api/v1/categories", "/api/v1/products", "/api/v1/products/*")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login")
                        .permitAll()
                        .requestMatchers("/actuator/health/**", "/v3/api-docs/**", "/swagger-ui/**", "/error")
                        .permitAll()
                        .requestMatchers("/api/v1/admin/**")
                        .hasRole("ADMIN")
                        .anyRequest()
                        .authenticated())
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.spa())
                .securityContext(context -> context.securityContextRepository(securityContextRepository))
                // Chỉ tạo session khi đăng nhập, không tạo cho mọi khách xem hàng
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .logout(logout -> logout.logoutUrl("/api/v1/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, e) ->
                                handlerExceptionResolver.resolveException(request, response, null, e))
                        .accessDeniedHandler((request, response, e) ->
                                handlerExceptionResolver.resolveException(request, response, null, e)))
                // API JSON: không có trang đăng nhập, không Basic, không lưu request để chuyển hướng lại
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .requestCache(cache -> cache.disable());
        return http.build();
    }

    /** Dùng chung cho filter chain và {@code AuthController}, để cả hai đọc ghi cùng một chỗ. */
    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}
