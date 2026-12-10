package com.stridely.users.adapter.in.web;

import com.stridely.shared.adapter.in.web.AuthenticatedUser;
import com.stridely.users.application.port.in.FindUsersQuery;
import com.stridely.users.application.port.in.LogInUseCase;
import com.stridely.users.application.port.in.LogInUseCase.InvalidCredentials;
import com.stridely.users.application.port.in.LogInUseCase.Locked;
import com.stridely.users.application.port.in.LogInUseCase.Success;
import com.stridely.users.application.port.in.RegisterUserUseCase;
import com.stridely.users.domain.exception.InvalidCredentialsException;
import com.stridely.users.domain.exception.LoginLockedException;
import com.stridely.users.domain.model.UserId;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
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
    private final FindUsersQuery findUsers;
    private final SecurityContextRepository securityContextRepository;

    AuthController(
            RegisterUserUseCase registerUser,
            LogInUseCase logIn,
            FindUsersQuery findUsers,
            SecurityContextRepository securityContextRepository) {
        this.registerUser = registerUser;
        this.logIn = logIn;
        this.findUsers = findUsers;
        this.securityContextRepository = securityContextRepository;
    }

    /** Đăng ký xong là đăng nhập luôn (US-03). */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    UserResponse register(
            @Valid @RequestBody RegisterRequest body, HttpServletRequest request, HttpServletResponse response) {
        var userId = registerUser.register(body.toCommand());
        return startSession(userId, request, response);
    }

    /**
     * IP lấy từ {@code remoteAddr}, không tự đọc {@code X-Forwarded-For}: header đó ai cũng tự đặt được để né khóa đăng
     * nhập. Sau Nginx, Tomcat chỉ thay {@code remoteAddr} bằng IP trong header khi kết nối đến từ proxy nội bộ (ADR-0004,
     * ADR-0005).
     */
    @PostMapping("/login")
    UserResponse logIn(
            @Valid @RequestBody LogInRequest body, HttpServletRequest request, HttpServletResponse response) {
        // Use case đã commit lần sai trước khi tới đây, nên ném exception lúc này không làm mất bộ đếm
        return switch (logIn.logIn(body.toCommand(request.getRemoteAddr()))) {
            case Success success -> startSession(success.userId(), request, response);
            case InvalidCredentials _ -> throw new InvalidCredentialsException();
            case Locked locked -> throw new LoginLockedException(locked.retryAfter());
        };
    }

    /**
     * Gắn người dùng vào session (ADR-0003). Đổi session ID trước: chống session fixation, khi kẻ tấn công cài sẵn một
     * session ID cho nạn nhân rồi chờ nạn nhân đăng nhập vào chính session đó (G8.02 mục 4.3).
     */
    private UserResponse startSession(UserId userId, HttpServletRequest request, HttpServletResponse response) {
        var user = findUsers.byId(userId);
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        var principal = new AuthenticatedUser(user.id(), user.role());
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + user.role())));
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        return UserResponse.from(user);
    }
}
