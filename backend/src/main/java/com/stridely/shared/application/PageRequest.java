package com.stridely.shared.application;

/**
 * Trang cần lấy, phân trang theo offset.
 *
 * @param page đếm từ 0
 * @param limit số phần tử mỗi trang, từ 1 tới {@link #MAX_LIMIT}
 */
public record PageRequest(int page, int limit) {

    public static final int DEFAULT_LIMIT = 20;
    public static final int MAX_LIMIT = 100;

    public PageRequest {
        if (page < 0) {
            throw new IllegalArgumentException("page phải >= 0, nhận " + page);
        }
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new IllegalArgumentException("limit phải trong 1.." + MAX_LIMIT + ", nhận " + limit);
        }
    }

    public static PageRequest first() {
        return new PageRequest(0, DEFAULT_LIMIT);
    }

    public long offset() {
        return (long) page * limit;
    }
}
