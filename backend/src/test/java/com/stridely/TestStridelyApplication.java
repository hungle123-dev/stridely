package com.stridely;

import org.springframework.boot.SpringApplication;

/** Chạy app với PostgreSQL trong Testcontainers, không cần `docker compose`: chạy main này từ IDE. */
public class TestStridelyApplication {

    public static void main(String[] args) {
        SpringApplication.from(StridelyApplication::main)
                .with(TestcontainersConfiguration.class)
                .withAdditionalProfiles("test")
                .run(args);
    }
}
