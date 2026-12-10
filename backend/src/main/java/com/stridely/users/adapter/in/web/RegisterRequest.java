package com.stridely.users.adapter.in.web;

import com.stridely.users.application.command.RegisterUserCommand;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record RegisterRequest(
        @NotBlank @jakarta.validation.constraints.Email @Size(max = Email.MAX_LENGTH)
        String email,

        @NotBlank @Size(min = RegisterUserCommand.MIN_PASSWORD_LENGTH, max = RegisterUserCommand.MAX_PASSWORD_LENGTH)
        String password,

        @NotBlank @Size(max = User.MAX_FULL_NAME_LENGTH) String fullName) {

    RegisterUserCommand toCommand() {
        return new RegisterUserCommand(new Email(email), password, fullName);
    }

    /** Record tự sinh toString có cả mật khẩu; ghi đè để mật khẩu không bao giờ lọt vào log. */
    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + ", fullName=" + fullName + ", password=***]";
    }
}
