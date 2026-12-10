package com.stridely.shared.application;

import java.util.List;

/** Một trang kết quả kèm tổng số phần tử, để giao diện hiện "trang 3/7". */
public record Page<T>(List<T> items, PageRequest request, long totalItems) {

    public Page {
        items = List.copyOf(items);
        if (totalItems < 0) {
            throw new IllegalArgumentException("totalItems phải >= 0, nhận " + totalItems);
        }
    }

    public int totalPages() {
        return (int) ((totalItems + request.limit() - 1) / request.limit());
    }
}
