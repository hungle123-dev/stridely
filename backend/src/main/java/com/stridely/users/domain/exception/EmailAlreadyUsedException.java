package com.stridely.users.domain.exception;

/** Email đã có tài khoản. Log không ghi email: dữ liệu cá nhân (docs/architecture.md mục 5.5). */
public final class EmailAlreadyUsedException extends UsersException {

    public EmailAlreadyUsedException() {
        super("Email already used");
    }
}
