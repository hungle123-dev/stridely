package com.stridely.users.application.view;

import com.stridely.users.domain.model.User;
import java.util.UUID;

public record UserView(UUID id, String email, String fullName, String role) {

    public static UserView from(User user) {
        return new UserView(
                user.id().value(),
                user.email().value(),
                user.fullName(),
                user.role().name());
    }
}
