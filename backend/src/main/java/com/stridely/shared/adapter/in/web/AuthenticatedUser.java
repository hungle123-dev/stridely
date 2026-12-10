package com.stridely.shared.adapter.in.web;

import java.io.Serializable;
import java.util.UUID;
import org.springframework.security.core.AuthenticatedPrincipal;

/**
 * Người đang đăng nhập, như controller của mọi module nhận qua {@code @AuthenticationPrincipal}. Nằm trong session
 * (ADR-0003) nên phải {@link Serializable} và giữ thật nhỏ, ổn định: đổi trường là session cũ đọc không được nữa.
 *
 * <p>{@link #getName()} là ID: Spring Session ghi nó vào cột {@code principal_name}, để sau này tìm và xóa mọi session
 * của một người ("đăng xuất mọi thiết bị").
 *
 * @param role {@code CUSTOMER} hoặc {@code ADMIN}; chụp lúc đăng nhập
 */
public record AuthenticatedUser(UUID id, String role) implements AuthenticatedPrincipal, Serializable {

    @Override
    public String getName() {
        return id.toString();
    }
}
