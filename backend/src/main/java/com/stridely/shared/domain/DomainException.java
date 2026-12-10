package com.stridely.shared.domain;

/**
 * Gốc của mọi lỗi nghiệp vụ. Mỗi module có cây {@code sealed} riêng kế thừa lớp này và tự ánh xạ sang Problem
 * Details trong {@code adapter/in/web} (docs/architecture.md mục 5.1).
 *
 * <p>{@code message} viết cho người đọc log; câu hiển thị cho người dùng do adapter web quyết định.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
