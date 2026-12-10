package com.stridely.users.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.stridely.users.application.FakePasswordHashing;
import com.stridely.users.application.InMemoryUserRepository;
import com.stridely.users.application.command.RegisterUserCommand;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.Role;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake trong bộ nhớ, không Spring, không database. */
class RegisterUserServiceTest {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00Z");

    final InMemoryUserRepository users = new InMemoryUserRepository();
    final RegisterUserService service =
            new RegisterUserService(users, new FakePasswordHashing(), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    @DisplayName("US-03: đăng ký tạo tài khoản CUSTOMER, mật khẩu được băm")
    void creates_a_customer_with_a_hashed_password() {
        var id = service.register(new RegisterUserCommand(new Email("An@Example.com"), "mat-khau-dai", "  An  "));

        var saved = users.findById(id).orElseThrow();
        assertThat(saved.email()).isEqualTo(new Email("an@example.com"));
        assertThat(saved.fullName()).isEqualTo("An");
        assertThat(saved.role()).isEqualTo(Role.CUSTOMER);
        assertThat(saved.passwordHash().value()).isNotEqualTo("mat-khau-dai");
        assertThat(saved.createdAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("US-03: email đã có (khác hoa thường) thì báo lỗi, không tạo tài khoản mới")
    void same_email_in_another_case_is_already_used() {
        service.register(new RegisterUserCommand(new Email("an@example.com"), "mat-khau-dai", "An"));

        assertThatExceptionOfType(EmailAlreadyUsedException.class)
                .isThrownBy(() -> service.register(
                        new RegisterUserCommand(new Email("AN@example.com"), "mat-khau-khac", "An 2")));
    }

    @Test
    @DisplayName("command không bao giờ in mật khẩu ra log")
    void command_never_prints_the_password() {
        var command = new RegisterUserCommand(new Email("an@example.com"), "bi-mat-123", "An");

        assertThat(command.toString()).doesNotContain("bi-mat-123");
    }
}
