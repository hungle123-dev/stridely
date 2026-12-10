package com.stridely.users.application.service;

import com.stridely.shared.application.ReadOnlyUseCase;
import com.stridely.users.application.port.in.FindUsersQuery;
import com.stridely.users.application.port.out.UserViewPort;
import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.exception.UserNotFoundException;
import com.stridely.users.domain.model.UserId;

@ReadOnlyUseCase
class FindUsersService implements FindUsersQuery {

    private final UserViewPort users;

    FindUsersService(UserViewPort users) {
        this.users = users;
    }

    @Override
    public UserView byId(UserId id) {
        return users.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }
}
