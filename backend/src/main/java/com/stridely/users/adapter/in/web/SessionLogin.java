package com.stridely.users.adapter.in.web;

import com.stridely.shared.adapter.in.web.AuthenticatedUser;
import com.stridely.users.application.view.UserView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

/**
 * Gắn người dùng vào session sau khi đăng ký hoặc đăng nhập thành công (ADR-0003).
 *
 * <p>Đổi session ID trước khi lưu: chống session fixation, khi kẻ tấn công cài sẵn một session ID cho nạn nhân rồi chờ
 * nạn nhân đăng nhập vào chính session đó (G8.02 mục 4.3).
 */
@Component
class SessionLogin {

    private final SecurityContextRepository securityContextRepository;
    private final SecurityContextHolderStrategy holder = SecurityContextHolder.getContextHolderStrategy();

    SessionLogin(SecurityContextRepository securityContextRepository) {
        this.securityContextRepository = securityContextRepository;
    }

    void start(UserView user, HttpServletRequest request, HttpServletResponse response) {
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        var principal = new AuthenticatedUser(user.id(), user.role());
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + user.role())));
        var context = holder.createEmptyContext();
        context.setAuthentication(authentication);
        holder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
