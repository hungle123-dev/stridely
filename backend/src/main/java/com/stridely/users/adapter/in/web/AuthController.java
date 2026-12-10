package com.stridely.users.adapter.in.web;

import com.stridely.users.application.port.in.LogInUseCase;
import com.stridely.users.application.port.in.LogInUseCase.InvalidCredentials;
import com.stridely.users.application.port.in.LogInUseCase.Locked;
import com.stridely.users.application.port.in.LogInUseCase.Success;
import com.stridely.users.application.port.in.RegisterUserUseCase;
import com.stridely.users.domain.exception.InvalidCredentialsException;
import com.stridely.users.domain.exception.LoginLockedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Đăng ký, đăng nhập (US-03). Đăng xuất do Spring Security lo ({@code POST /api/v1/auth/logout}, SecurityConfig). */
@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    private final RegisterUserUseCase registerUser;
    private final LogInUseCase logIn;
    private final SessionLogin sessionLogin;

    AuthController(RegisterUserUseCase registerUser, LogInUseCase logIn, SessionLogin sessionLogin) {
        this.registerUser = registerUser;
        this.logIn = logIn;
        this.sessionLogin = sessionLogin;
    }

    /** Đăng ký xong là đăng nhập luôn (US-03). */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    UserResponse register(
            @Valid @RequestBody RegisterRequest body, HttpServletRequest request, HttpServletResponse response) {
        var user = registerUser.register(body.toCommand());
        sessionLogin.start(user, request, response);
        return UserResponse.from(user);
    }

    /**
     * IP lấy từ kết nối ({@code remoteAddr}), không từ {@code X-Forwarded-For}: header đó ai cũng tự đặt được để né khóa
     * đăng nhập. Khi có Nginx phía trước thì chỉ tin header do Nginx đặt (ADR-0004).
     */
    @PostMapping("/login")
    UserResponse logIn(
            @Valid @RequestBody LogInRequest body, HttpServletRequest request, HttpServletResponse response) {
        // Use case đã commit lần sai vào database trước khi tới đây, nên ném lỗi lúc này không làm mất bộ đếm
        return switch (logIn.logIn(body.toCommand(request.getRemoteAddr()))) {
            case Success success -> {
                sessionLogin.start(success.user(), request, response);
                yield UserResponse.from(success.user());
            }
            case InvalidCredentials invalid -> throw new InvalidCredentialsException();
            case Locked locked -> throw new LoginLockedException(locked.retryAfter());
        };
    }
}
