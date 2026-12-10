package com.stridely;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Modular monolith: mỗi package con trực tiếp ({@code catalog}, {@code shared}, {@code config}...) là một
 * module của Spring Modulith. Xem docs/architecture.md mục 4.
 */
@SpringBootApplication
public class StridelyApplication {

    public static void main(String[] args) {
        SpringApplication.run(StridelyApplication.class, args);
    }
}
