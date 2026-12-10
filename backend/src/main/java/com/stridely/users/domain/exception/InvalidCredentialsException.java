package com.stridely.users.domain.exception;

/** Email không có tài khoản hoặc sai mật khẩu: cố ý không phân biệt hai trường hợp (G8.02 mục 3.3). */
public final class InvalidCredentialsException extends UsersException {

    public InvalidCredentialsException() {
        super("Invalid credentials");
    }
}
