package com.stridely.users.domain.exception;

import com.stridely.shared.domain.DomainException;

/** Lỗi nghiệp vụ của module users; {@code UsersExceptionHandler} phải ánh xạ đủ (sealed). */
public abstract sealed class UsersException extends DomainException
        permits EmailAlreadyUsedException, InvalidCredentialsException, LoginLockedException {

    protected UsersException(String message) {
        super(message);
    }
}
