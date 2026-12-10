package com.stridely.shared.adapter.in.web;

import com.stridely.shared.application.Page;
import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(List<T> items, int page, int limit, long totalItems, int totalPages) {

    public static <V, T> PageResponse<T> from(Page<V> page, Function<V, T> toResponse) {
        return new PageResponse<>(
                page.items().stream().map(toResponse).toList(),
                page.request().page(),
                page.request().limit(),
                page.totalItems(),
                page.totalPages());
    }
}
