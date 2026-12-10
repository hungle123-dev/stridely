package com.stridely.users.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.stridely.users.application.command.RegisterUserCommand;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.Role;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class RegisterUserServiceTest {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00Z");

    final InMemoryUsers users = new InMemoryUsers();
    final FakePasswordHasher hasher = new FakePasswordHasher();
    final RegisterUserService service = new RegisterUserService(users, hasher, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void creates_a_customer_with_a_hashed_password() {
        var view = service.register(new RegisterUserCommand(new Email("An@Example.com"), "mat-khau-dai", "  An  "));

        var saved = users.findByEmail(new Email("an@example.com")).orElseThrow();
        assertThat(view.email()).isEqualTo("an@example.com");
        assertThat(view.fullName()).isEqualTo("An");
        assertThat(view.role()).isEqualTo("CUSTOMER");
        assertThat(saved.role()).isEqualTo(Role.CUSTOMER);
        assertThat(saved.passwordHash().value()).isNotEqualTo("mat-khau-dai");
        assertThat(saved.createdAt()).isEqualTo(NOW);
    }

    @Test
    void same_email_in_another_case_is_already_used() {
        service.register(new RegisterUserCommand(new Email("an@example.com"), "mat-khau-dai", "An"));

        assertThatExceptionOfType(EmailAlreadyUsedException.class)
                .isThrownBy(() -> service.register(
                        new RegisterUserCommand(new Email("AN@example.com"), "mat-khau-khac", "An 2")));
    }

    @Test
    void command_never_prints_the_password() {
        var command = new RegisterUserCommand(new Email("an@example.com"), "bi-mat-123", "An");

        assertThat(command.toString()).doesNotContain("bi-mat-123");
    }
}
