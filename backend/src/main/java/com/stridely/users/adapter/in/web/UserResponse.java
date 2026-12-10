package com.stridely.users.adapter.in.web;

import com.stridely.users.application.view.UserView;
import java.util.UUID;

record UserResponse(UUID id, String email, String fullName, String role) {

    static UserResponse from(UserView view) {
        return new UserResponse(view.id(), view.email(), view.fullName(), view.role());
    }
}
