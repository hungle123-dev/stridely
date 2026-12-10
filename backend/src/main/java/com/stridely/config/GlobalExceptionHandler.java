package com.stridely.config;

import com.stridely.shared.adapter.in.web.FieldViolation;
import com.stridely.shared.adapter.in.web.InvalidRequestException;
import com.stridely.shared.adapter.in.web.Problems;
import jakarta.validation.ConstraintViolation;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Lỗi không thuộc riêng module nào, dạng Problem Details: tham số query sai thành {@code 400 invalid-input}, body JSON
 * sai thành {@code 422 validation-error}, chưa đăng nhập {@code 401}, không đủ quyền {@code 403}, lỗi của Spring MVC
 * (404, 405...) do lớp cha lo, còn lại thành {@code 500} chung chung không lộ chi tiết. Lỗi nghiệp vụ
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

    /**
     * Body JSON đúng cú pháp nhưng sai nghiệp vụ (thiếu trường, mật khẩu ngắn...) là {@code 422}; tham số query sai là
     * {@code 400} như trước (api.md mục 1.4).
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var violations = e.getBindingResult().getFieldErrors().stream()
                .map(GlobalExceptionHandler::toViolation)
                .toList();
        if (e.getParameter().hasParameterAnnotation(RequestBody.class)) {
            var problem = Problems.of(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "validation-error",
                    "Dữ liệu không hợp lệ",
                    "Một số trường chưa hợp lệ.");
            problem.setProperty("errors", violations);
            return ResponseEntity.unprocessableContent().body(problem);
        }
        return ResponseEntity.badRequest().body(invalidInput(violations));
    }

    /** Từ SecurityConfig (entry point) hoặc từ controller khi session không còn ứng với tài khoản nào. */
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ProblemDetail> handleUnauthenticated(AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Problems.of(
                        HttpStatus.UNAUTHORIZED, "unauthorized", "Chưa đăng nhập", "Hãy đăng nhập để tiếp tục."));
    }

    /** Thiếu hoặc sai token CSRF: frontend cần đọc lại cookie {@code XSRF-TOKEN} (ADR-0003). */
    @ExceptionHandler(CsrfException.class)
    ResponseEntity<ProblemDetail> handleCsrf(CsrfException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Problems.of(
                        HttpStatus.FORBIDDEN,
                        "csrf-token-invalid",
                        "Phiên không hợp lệ",
                        "Hãy tải lại trang rồi thử lại."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ProblemDetail> handleForbidden(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Problems.of(
                        HttpStatus.FORBIDDEN,
                        "forbidden",
                        "Không có quyền",
                        "Bạn không có quyền thực hiện thao tác này."));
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
            case "Size" -> isShorterThanMin(error) ? "too-short" : "too-long";
            case "NotNull", "NotBlank", "NotEmpty" -> "required";
            case "Pattern" -> "not-allowed";
            default -> "invalid";
        };
        return new FieldViolation(error.getField(), code, error.getDefaultMessage());
    }

    // @Size báo cùng một mã cho cả hai đầu; đọc "min" của chính ràng buộc bị vi phạm để phân biệt
    private static boolean isShorterThanMin(FieldError error) {
        if (!error.contains(ConstraintViolation.class) || !(error.getRejectedValue() instanceof CharSequence value)) {
            return false;
        }
        var attributes = error.unwrap(ConstraintViolation.class)
                .getConstraintDescriptor()
                .getAttributes();
        return value.length() < (int) attributes.get("min");
    }
}
