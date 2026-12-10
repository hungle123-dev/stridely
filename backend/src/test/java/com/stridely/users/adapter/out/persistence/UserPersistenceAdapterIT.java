package com.stridely.users.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.stridely.TestcontainersConfiguration;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.PasswordHash;
import com.stridely.users.domain.model.Role;
import com.stridely.users.domain.model.User;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Round-trip aggregate {@code User} qua JPA trên PostgreSQL thật; mỗi test rollback sau khi chạy. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, UserPersistenceAdapter.class, UserPersistenceAdapterIT.Config.class})
class UserPersistenceAdapterIT {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00.123456Z");

    @TestConfiguration(proxyBeanMethods = false)
    static class Config {
        @Bean
        Clock clock() {
            return Clock.systemUTC();
        }
    }

    @Autowired
    UserPersistenceAdapter users;

    @Test
    @DisplayName("lưu rồi đọc lại ra đúng aggregate")
    void saves_and_loads_a_user() {
        var user = User.register(
                users.nextIdentity(), new Email("an@example.com"), new PasswordHash("hash"), "Nguyễn An", NOW);

        users.save(user);

        var loaded = users.findById(user.id()).orElseThrow();
        assertThat(loaded).isEqualTo(user);
        assertThat(loaded.email()).isEqualTo(user.email());
        assertThat(loaded.fullName()).isEqualTo("Nguyễn An");
        assertThat(loaded.role()).isEqualTo(Role.CUSTOMER);
        assertThat(loaded.passwordHash()).isEqualTo(user.passwordHash());
        assertThat(loaded.createdAt()).isEqualTo(NOW.truncatedTo(ChronoUnit.MICROS));
        assertThat(loaded.version()).isNotNull();
        assertThat(users.findByEmail(new Email("an@example.com"))).contains(loaded);
    }

    @Test
    @DisplayName("US-03: hai người đăng ký cùng email cùng lúc: ràng buộc UNIQUE chặn người thứ hai")
    void unique_constraint_violation_becomes_email_already_used() {
        var email = new Email("an@example.com");
        users.save(User.register(users.nextIdentity(), email, new PasswordHash("h1"), "An", NOW));
        var second = User.register(users.nextIdentity(), email, new PasswordHash("h2"), "Bình", NOW);

        assertThatExceptionOfType(EmailAlreadyUsedException.class).isThrownBy(() -> users.save(second));
    }

    @Test
    @DisplayName("ID mới là UUID v7")
    void new_ids_are_uuid_v7() {
        assertThat(users.nextIdentity().value().version()).isEqualTo(7);
    }
}
