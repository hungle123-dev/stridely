package com.stridely.config;

import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Lưới cuối cùng: lỗi không ai xử lý thành {@code 500} chung chung, có {@code requestId}, không lộ tên class hay
 * stack trace (api.md mục 1.3, test case 12).
 *
 * <p>Lỗi của Spring MVC (400, 404, 405...) do {@code spring.mvc.problemdetails.enabled} lo; lỗi nghiệp vụ do
 * {@code *ExceptionHandler} của từng module lo. Lớp này có độ ưu tiên thấp nhất nên chỉ nhận phần còn lại.
 */
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
class GlobalExceptionHandler {

    static final URI INTERNAL_ERROR = URI.create("https://stridely.dev/problems/internal-error");
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception e) {
        log.error("Unhandled exception", e);
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Có lỗi xảy ra phía máy chủ. Hãy thử lại sau.");
        problem.setType(INTERNAL_ERROR);
        problem.setTitle("Lỗi hệ thống");
        problem.setProperty(CorrelationIdFilter.MDC_KEY, MDC.get(CorrelationIdFilter.MDC_KEY));
        return problem;
    }
}
