package com.stridely.users.domain.exception;

import com.stridely.shared.domain.DomainException;

/**
 * Lỗi nghiệp vụ của module users. {@code sealed} để {@code UsersExceptionHandler} phải ánh xạ đủ mọi lỗi: thêm lỗi mới
 * mà quên ánh xạ là lỗi biên dịch (docs/architecture.md mục 5.1).
 */
public abstract sealed class UsersException extends DomainException
        permits EmailAlreadyUsedException, InvalidCredentialsException, LoginLockedException, UserNotFoundException {

    protected UsersException(String message) {
        super(message);
    }
}
