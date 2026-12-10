package com.stridely.users.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.stridely.TestcontainersConfiguration;
import com.stridely.users.application.port.out.UserRepository;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.PasswordHash;
import com.stridely.users.domain.model.Role;
import com.stridely.users.domain.model.User;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class UserRepositoryAdapterIT {

    static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.MICROS);

    @Autowired
    UserRepository users;

    @Test
    void saves_and_loads_a_user() {
        var email = uniqueEmail();
        var user = User.register(users.nextIdentity(), email, new PasswordHash("hash"), "An", NOW);

        users.add(user);

        var loaded = users.findByEmail(email).orElseThrow();
        assertThat(loaded.id()).isEqualTo(user.id());
        assertThat(loaded.role()).isEqualTo(Role.CUSTOMER);
        assertThat(loaded.passwordHash()).isEqualTo(user.passwordHash());
        assertThat(loaded.createdAt()).isEqualTo(NOW);
        assertThat(loaded.version()).isNotNull();
        assertThat(users.findById(user.id())).isPresent();
    }

    /** Hai người đăng ký cùng email cùng lúc đều qua bước kiểm trước; ràng buộc UNIQUE chặn người thứ hai. */
    @Test
    void unique_constraint_violation_becomes_email_already_used() {
        var email = uniqueEmail();
        users.add(User.register(users.nextIdentity(), email, new PasswordHash("h1"), "An", NOW));
        var second = User.register(users.nextIdentity(), email, new PasswordHash("h2"), "Bình", NOW);

        assertThatExceptionOfType(EmailAlreadyUsedException.class).isThrownBy(() -> users.add(second));
    }

    @Test
    void new_ids_are_uuid_v7() {
        assertThat(users.nextIdentity().value().version()).isEqualTo(7);
    }

    private static Email uniqueEmail() {
        return new Email("u-" + UUID.randomUUID() + "@example.com");
    }
}
