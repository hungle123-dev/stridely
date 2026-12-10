package com.stridely.users.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.stridely.users.application.port.out.UserViewPort;
import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.exception.UserNotFoundException;
import com.stridely.users.domain.model.UserId;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake trong bộ nhớ, không Spring, không database. */
class FindUsersServiceTest {

    private static final UserView AN = new UserView(UUID.randomUUID(), "an@example.com", "An", "CUSTOMER");

    private final UserViewPort onlyAn = id -> id.value().equals(AN.id()) ? Optional.of(AN) : Optional.empty();
    private final FindUsersService service = new FindUsersService(onlyAn);

    @Test
    @DisplayName("trả tài khoản theo ID")
    void returns_the_user() {
        assertThat(service.byId(new UserId(AN.id()))).isEqualTo(AN);
    }

    @Test
    @DisplayName("không có tài khoản thì báo UserNotFoundException kèm ID")
    void unknown_id_is_not_found() {
        var missing = new UserId(UUID.randomUUID());

        assertThatThrownBy(() -> service.byId(missing))
                .isInstanceOfSatisfying(
                        UserNotFoundException.class, e -> assertThat(e.id()).isEqualTo(missing));
    }
}
