package com.stridely.users.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.users.application.command.LogInCommand;
import com.stridely.users.application.port.in.LogInUseCase.InvalidCredentials;
import com.stridely.users.application.port.in.LogInUseCase.Locked;
import com.stridely.users.application.port.in.LogInUseCase.Success;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.LoginAttempts;
import com.stridely.users.domain.model.User;
import com.stridely.users.domain.model.UserId;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LogInServiceTest {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00Z");
    static final Email EMAIL = new Email("an@example.com");
    static final String IP = "203.0.113.7";

    final InMemoryUsers users = new InMemoryUsers();
    final InMemoryLoginAttempts attempts = new InMemoryLoginAttempts();
    final FakePasswordHasher hasher = new FakePasswordHasher();
    LogInService service;

    @BeforeEach
    void setUp() {
        service = new LogInService(users, attempts, hasher, Clock.fixed(NOW, ZoneOffset.UTC));
        users.add(User.register(new UserId(UUID.randomUUID()), EMAIL, hasher.hash("dung-mat-khau"), "An", NOW));
    }

    @Test
    void correct_password_succeeds_and_clears_failures() {
        service.logIn(command("sai-mat-khau"));

        var result = service.logIn(command("dung-mat-khau"));

        assertThat(result)
                .isInstanceOfSatisfying(
                        Success.class, s -> assertThat(s.user().email()).isEqualTo("an@example.com"));
        assertThat(attempts.find(EMAIL, IP)).isEmpty();
    }

    @Test
    void wrong_password_and_unknown_email_look_the_same() {
        var wrongPassword = service.logIn(command("sai-mat-khau"));
        var unknownEmail = service.logIn(new LogInCommand(new Email("ai-do@example.com"), "x", IP));

        assertThat(wrongPassword).isInstanceOf(InvalidCredentials.class);
        assertThat(unknownEmail).isInstanceOf(InvalidCredentials.class);
        // Email không có thật vẫn tốn một lần so khớp mật khẩu (với hash giả)
        assertThat(hasher.matchCalls).isEqualTo(2);
    }

    @Test
    void fifth_failure_locks_and_even_the_right_password_is_refused_while_locked() {
        for (int i = 0; i < 4; i++) {
            assertThat(service.logIn(command("sai-mat-khau"))).isInstanceOf(InvalidCredentials.class);
        }

        assertThat(service.logIn(command("sai-mat-khau"))).isEqualTo(new Locked(LoginAttempts.LOCK));
        assertThat(service.logIn(command("dung-mat-khau"))).isEqualTo(new Locked(LoginAttempts.LOCK));
    }

    @Test
    void locked_attempt_does_not_check_the_password() {
        var locked = LoginAttempts.none(EMAIL, IP, NOW.minusSeconds(60));
        for (int i = 0; i < 5; i++) {
            locked.recordFailure(NOW.minusSeconds(60));
        }
        attempts.save(locked);

        assertThat(service.logIn(command("dung-mat-khau"))).isEqualTo(new Locked(Duration.ofMinutes(14)));
        assertThat(hasher.matchCalls).isZero();
    }

    @Test
    void lock_applies_to_the_email_and_ip_pair_only() {
        for (int i = 0; i < 5; i++) {
            service.logIn(command("sai-mat-khau"));
        }

        var fromAnotherIp = service.logIn(new LogInCommand(EMAIL, "dung-mat-khau", "198.51.100.1"));

        assertThat(fromAnotherIp).isInstanceOf(Success.class);
    }

    private static LogInCommand command(String password) {
        return new LogInCommand(EMAIL, password, IP);
    }
}
