package com.stridely.config;

import com.stridely.shared.adapter.in.web.FieldViolation;
import com.stridely.shared.adapter.in.web.InvalidRequestException;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Lỗi không thuộc riêng module nào, dạng Problem Details: request sai hình dạng thành {@code 400 invalid-input}, lỗi
 * của Spring MVC (404, 405...) do lớp cha lo, còn lại thành {@code 500} chung chung không lộ chi tiết. Lỗi nghiệp vụ
 * do {@code *ExceptionHandler} của từng module lo, với độ ưu tiên cao hơn.
 */
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    static final URI INTERNAL_ERROR = URI.create("https://stridely.dev/problems/internal-error");
    static final URI INVALID_INPUT = URI.create("https://stridely.dev/problems/invalid-input");
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidRequestException.class)
    ProblemDetail handleInvalidRequest(InvalidRequestException e) {
        return invalidInput(e.violations());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var violations = e.getBindingResult().getFieldErrors().stream()
                .map(GlobalExceptionHandler::toViolation)
                .toList();
        return ResponseEntity.badRequest().body(invalidInput(violations));
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception e) {
        log.error("Unhandled exception", e);
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Có lỗi xảy ra phía máy chủ. Hãy thử lại sau.");
        problem.setType(INTERNAL_ERROR);
        problem.setTitle("Lỗi hệ thống");
        return withRequestId(problem);
    }

    // Mọi lỗi do lớp cha tạo đi qua đây: gắn requestId để tra log
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problem) {
            withRequestId(problem);
        }
        return super.handleExceptionInternal(e, body, headers, status, request);
    }

    private static ProblemDetail invalidInput(List<FieldViolation> violations) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Tham số của request không hợp lệ.");
        problem.setType(INVALID_INPUT);
        problem.setTitle("Yêu cầu không hợp lệ");
        problem.setProperty("errors", violations);
        return withRequestId(problem);
    }

    private static FieldViolation toViolation(FieldError error) {
        if (error.isBindingFailure()) {
            return new FieldViolation(error.getField(), "invalid-format", "Sai định dạng.");
        }
        var code = switch (String.valueOf(error.getCode())) {
            case "Max" -> "too-large";
            case "Min", "PositiveOrZero", "Positive" -> "too-small";
            case "Size" -> "too-long";
            case "Pattern" -> "not-allowed";
            default -> "invalid";
        };
        return new FieldViolation(error.getField(), code, error.getDefaultMessage());
    }

    private static ProblemDetail withRequestId(ProblemDetail problem) {
        problem.setProperty(CorrelationIdFilter.MDC_KEY, MDC.get(CorrelationIdFilter.MDC_KEY));
        return problem;
    }
}
