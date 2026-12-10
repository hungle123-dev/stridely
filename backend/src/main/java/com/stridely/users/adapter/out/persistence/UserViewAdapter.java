package com.stridely.users.adapter.out.persistence;

import com.stridely.users.application.port.out.UserViewPort;
import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.model.UserId;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Phía đọc của users: SQL thẳng ra view, như {@code ProductViewAdapter} của catalog. */
@Component
class UserViewAdapter implements UserViewPort {

    private final JdbcClient jdbc;

    UserViewAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<UserView> findById(UserId id) {
        return jdbc.sql("SELECT id, email, full_name, role FROM users WHERE id = :id")
                .param("id", id.value())
                .query((rs, row) -> new UserView(
                        rs.getObject("id", UUID.class),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getString("role")))
                .optional();
    }
}
