package com.stridely.users.adapter.in.web;

import com.stridely.users.application.command.LogInCommand;
import com.stridely.users.application.command.RegisterUserCommand;
import com.stridely.users.domain.model.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record LogInRequest(
        @NotBlank @jakarta.validation.constraints.Email @Size(max = Email.MAX_LENGTH)
        String email,

        @NotBlank @Size(max = RegisterUserCommand.MAX_PASSWORD_LENGTH)
        String password) {

    LogInCommand toCommand(String clientIp) {
        return new LogInCommand(new Email(email), password, clientIp);
    }

    /** Record tự sinh toString có cả mật khẩu; ghi đè để mật khẩu không bao giờ lọt vào log. */
    @Override
    public String toString() {
        return "LogInRequest[email=" + email + ", password=***]";
    }
}
