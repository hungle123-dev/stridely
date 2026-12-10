package com.stridely.users.application.command;

import com.stridely.users.domain.model.Email;
import java.util.Objects;

/** @param clientIp địa chỉ kết nối tới server; không đọc từ header {@code X-Forwarded-For} (ADR-0004) */
public record LogInCommand(Email email, String password, String clientIp) {

    public LogInCommand {
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(password, "password");
        Objects.requireNonNull(clientIp, "clientIp");
    }

    @Override
    public String toString() {
        return "LogInCommand[email=" + email + ", clientIp=" + clientIp + ", password=***]";
    }
}
