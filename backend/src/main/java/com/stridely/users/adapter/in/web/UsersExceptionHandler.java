package com.stridely.users.adapter.in.web;

import com.stridely.shared.adapter.in.web.Problems;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.exception.InvalidCredentialsException;
import com.stridely.users.domain.exception.LoginLockedException;
import com.stridely.users.domain.exception.UserNotFoundException;
import com.stridely.users.domain.exception.UsersException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Ánh xạ lỗi nghiệp vụ của users sang Problem Details. Ưu tiên cao hơn {@code GlobalExceptionHandler}, vốn bắt mọi
 * {@code Exception} thành {@code 500}.
 */
@RestControllerAdvice(basePackageClasses = UsersExceptionHandler.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class UsersExceptionHandler {

    @ExceptionHandler(UsersException.class)
    ResponseEntity<ProblemDetail> handle(UsersException e) {
        return switch (e) {
            case EmailAlreadyUsedException _ ->
                problem(HttpStatus.CONFLICT, "email-already-used", "Email đã được dùng", "Email này đã có tài khoản.");
            // Một câu cho cả "không có email" lẫn "sai mật khẩu" (G8.02 mục 3.3)
            case InvalidCredentialsException _ ->
                problem(
                        HttpStatus.UNAUTHORIZED,
                        "invalid-credentials",
                        "Đăng nhập thất bại",
                        "Email hoặc mật khẩu không đúng.");
            case UserNotFoundException _ ->
                problem(HttpStatus.NOT_FOUND, "not-found", "Không tìm thấy", "Không tìm thấy tài khoản.");
            case LoginLockedException locked ->
                ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .header(HttpHeaders.RETRY_AFTER, Long.toString(retryAfterSeconds(locked)))
                        .body(Problems.of(
                                HttpStatus.TOO_MANY_REQUESTS,
                                "login-locked",
                                "Tạm khóa đăng nhập",
                                "Bạn đã nhập sai quá nhiều lần. Hãy thử lại sau ít phút."));
        };
    }

    private static ResponseEntity<ProblemDetail> problem(HttpStatus status, String type, String title, String detail) {
        return ResponseEntity.status(status).body(Problems.of(status, type, title, detail));
    }

    // Làm tròn lên: báo 0 giây trong khi còn khóa vài trăm mili giây thì client thử lại ngay và lại bị từ chối
    private static long retryAfterSeconds(LoginLockedException e) {
        var retryAfter = e.retryAfter();
        return retryAfter.toSeconds() + (retryAfter.toNanosPart() > 0 ? 1 : 0);
    }
}
