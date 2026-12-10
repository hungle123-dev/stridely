package com.stridely.users.domain.exception;

import com.stridely.users.domain.model.UserId;

/** Không có tài khoản với ID này. */
public final class UserNotFoundException extends UsersException {

    private final UserId id;

    public UserNotFoundException(UserId id) {
        super("User not found: " + id.value());
        this.id = id;
    }

    public UserId id() {
        return id;
    }
}
