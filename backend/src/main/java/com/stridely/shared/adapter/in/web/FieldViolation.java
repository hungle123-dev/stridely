package com.stridely.shared.adapter.in.web;

/**
 * Lỗi của một trường hoặc tham số, phần tử của {@code errors} trong Problem Details.
 *
 * @param code mã ổn định cho frontend rẽ nhánh, ví dụ {@code too-large}
 * @param message câu cho người đọc, có thể đổi
 */
public record FieldViolation(String field, String code, String message) {}
