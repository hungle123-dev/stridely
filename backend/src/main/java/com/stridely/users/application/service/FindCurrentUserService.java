package com.stridely.users.application.service;

import com.stridely.shared.application.ReadOnlyUseCase;
import com.stridely.users.application.port.in.FindCurrentUserQuery;
import com.stridely.users.application.port.out.UserRepository;
import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.model.UserId;
import java.util.Optional;
import java.util.UUID;

@ReadOnlyUseCase
class FindCurrentUserService implements FindCurrentUserQuery {

    private final UserRepository users;

    FindCurrentUserService(UserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<UserView> byId(UUID userId) {
        return users.findById(new UserId(userId)).map(UserView::from);
    }
}
