package com.stridely.shared.application;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Đánh dấu một service cài đặt use case GHI. Ranh giới transaction = một use case.
 *
 * <p>Đây là chỗ duy nhất tầng application chạm vào Spring (docs/architecture.md mục 5.2).
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
@Transactional
public @interface UseCase {}
