package com.stridely.users.adapter.in.web;

import com.stridely.shared.adapter.in.web.AuthenticatedUser;
import com.stridely.users.application.port.in.FindCurrentUserQuery;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
class MeController {

    private final FindCurrentUserQuery findCurrentUser;

    MeController(FindCurrentUserQuery findCurrentUser) {
        this.findCurrentUser = findCurrentUser;
    }

    /** Frontend gọi khi tải trang để biết khách đã đăng nhập chưa: {@code 401} là chưa. */
    @GetMapping
    UserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return findCurrentUser
                .byId(user.id())
                .map(UserResponse::from)
                // Session còn nhưng tài khoản không còn: coi như chưa đăng nhập
                .orElseThrow(() -> new InsufficientAuthenticationException("Account no longer exists"));
    }
}
