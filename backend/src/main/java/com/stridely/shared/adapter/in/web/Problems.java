package com.stridely.shared.adapter.in.web;

import java.net.URI;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

/**
 * Tạo body lỗi dạng Problem Details (RFC 9457) theo quy ước chung (docs/api.md mục 1.3): {@code type} là URI cố định
 * mà client rẽ nhánh theo, kèm {@code requestId} để tra log.
 */
public final class Problems {

    /** Khóa MDC giữ request ID của request đang xử lý, cũng là tên trường trong body lỗi. */
    public static final String REQUEST_ID = "requestId";

    private static final String TYPE_BASE = "https://stridely.dev/problems/";

    private Problems() {}

    /**
     * @param type phần cuối của URI loại lỗi, ví dụ {@code not-found}
     * @param detail câu hiển thị được cho người dùng, không chứa chi tiết nội bộ
     */
    public static ProblemDetail of(HttpStatus status, String type, String title, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(typeUri(type));
        problem.setTitle(title);
        return withRequestId(problem);
    }

    public static URI typeUri(String type) {
        return URI.create(TYPE_BASE + type);
    }

    public static ProblemDetail withRequestId(ProblemDetail problem) {
        problem.setProperty(REQUEST_ID, MDC.get(REQUEST_ID));
        return problem;
    }
}
