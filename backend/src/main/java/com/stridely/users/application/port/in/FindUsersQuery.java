package com.stridely.users.application.port.in;

import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.exception.UserNotFoundException;
import com.stridely.users.domain.model.UserId;

public interface FindUsersQuery {

    /** @throws UserNotFoundException không có tài khoản với ID này */
    UserView byId(UserId id);
}
