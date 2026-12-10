package com.stridely;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

/**
 * Modular monolith: mỗi package con trực tiếp ({@code catalog}, {@code shared}, {@code config}...) là một
 * module của Spring Modulith. Xem docs/architecture.md mục 4.
 */
// Tắt tài khoản "user" mật khẩu ngẫu nhiên mà Boot tạo sẵn: đăng nhập đi qua module users, không qua UserDetailsService
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class StridelyApplication {

    public static void main(String[] args) {
        SpringApplication.run(StridelyApplication.class, args);
    }
}
