package com.stridely.users.application.command;

import com.stridely.users.domain.model.Email;
import java.util.Objects;

/** @param clientIp IP của người dùng, do adapter web xác định (ADR-0004, ADR-0005) */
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
