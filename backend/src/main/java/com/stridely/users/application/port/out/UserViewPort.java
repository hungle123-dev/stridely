package com.stridely.users.application.port.out;

import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.model.UserId;
import java.util.Optional;

/** Phía đọc: truy vấn thẳng ra view, không dựng aggregate. */
public interface UserViewPort {

    Optional<UserView> findById(UserId id);
}
