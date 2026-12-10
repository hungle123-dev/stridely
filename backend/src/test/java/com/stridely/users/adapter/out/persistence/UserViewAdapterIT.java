package com.stridely.users.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.TestcontainersConfiguration;
import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.model.UserId;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

/** Phía đọc của users trên PostgreSQL thật; mỗi test rollback sau khi chạy. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, UserViewAdapter.class})
class UserViewAdapterIT {

    @Autowired
    UserViewAdapter adapter;

    @Autowired
    JdbcClient jdbc;

    @Test
    @DisplayName("đọc tài khoản theo ID, không có mật khẩu trong view")
    void finds_user_by_id() {
        var id = UUID.randomUUID();
        jdbc.sql("""
                        INSERT INTO users (id, email, password_hash, full_name, role)
                        VALUES (:id, 'an@example.com', 'hash', 'Nguyễn An', 'ADMIN')
                        """).param("id", id).update();

        assertThat(adapter.findById(new UserId(id))).contains(new UserView(id, "an@example.com", "Nguyễn An", "ADMIN"));
    }

    @Test
    @DisplayName("ID không có thì rỗng")
    void unknown_id_is_empty() {
        assertThat(adapter.findById(new UserId(UUID.randomUUID()))).isEmpty();
    }
}
