package com.stridely.config;

import com.stridely.shared.adapter.in.web.FieldViolation;
import com.stridely.shared.adapter.in.web.InvalidRequestException;
import com.stridely.shared.adapter.in.web.Problems;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
        return Problems.of(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "internal-error",
                "Lỗi hệ thống",
                "Có lỗi xảy ra phía máy chủ. Hãy thử lại sau.");
    }

    // Mọi lỗi do lớp cha tạo đi qua đây: gắn requestId để tra log
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problem) {
            Problems.withRequestId(problem);
        }
        return super.handleExceptionInternal(e, body, headers, status, request);
    }

    private static ProblemDetail invalidInput(List<FieldViolation> violations) {
        var problem = Problems.of(
                HttpStatus.BAD_REQUEST, "invalid-input", "Yêu cầu không hợp lệ", "Tham số của request không hợp lệ.");
        problem.setProperty("errors", violations);
        return problem;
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
}
