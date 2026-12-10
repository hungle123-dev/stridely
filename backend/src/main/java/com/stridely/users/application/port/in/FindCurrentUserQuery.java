package com.stridely.users.application.port.in;

import com.stridely.users.application.view.UserView;
import java.util.Optional;
import java.util.UUID;

public interface FindCurrentUserQuery {

    /** Rỗng nếu tài khoản trong session không còn tồn tại. */
    Optional<UserView> byId(UUID userId);
}
