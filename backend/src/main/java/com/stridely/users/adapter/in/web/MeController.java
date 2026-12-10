package com.stridely.users.adapter.in.web;

import com.stridely.shared.adapter.in.web.AuthenticatedUser;
import com.stridely.users.application.port.in.FindUsersQuery;
import com.stridely.users.domain.model.UserId;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
class MeController {

    private final FindUsersQuery findUsers;

    MeController(FindUsersQuery findUsers) {
        this.findUsers = findUsers;
    }

    /** Frontend gọi khi tải trang để biết khách đã đăng nhập chưa: {@code 401} là chưa (SecurityConfig chặn trước). */
    @GetMapping
    UserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return UserResponse.from(findUsers.byId(new UserId(user.id())));
    }
}
