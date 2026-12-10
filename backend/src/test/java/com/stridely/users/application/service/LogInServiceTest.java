package com.stridely.users.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.stridely.users.application.FakePasswordHashing;
import com.stridely.users.application.InMemoryLoginAttemptsRepository;
import com.stridely.users.application.InMemoryUserRepository;
import com.stridely.users.application.command.LogInCommand;
import com.stridely.users.application.port.in.LogInUseCase.InvalidCredentials;
import com.stridely.users.application.port.in.LogInUseCase.Locked;
import com.stridely.users.application.port.in.LogInUseCase.Success;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.LoginAttempts;
import com.stridely.users.domain.model.User;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tầng application: port out thay bằng fake trong bộ nhớ, không Spring, không database. */
class LogInServiceTest {

    static final Instant NOW = Instant.parse("2026-12-10T08:00:00Z");
    static final Email EMAIL = new Email("an@example.com");
    static final String IP = "203.0.113.7";

    final InMemoryUserRepository users = new InMemoryUserRepository();
    final InMemoryLoginAttemptsRepository attempts = new InMemoryLoginAttemptsRepository();
    final FakePasswordHashing passwordHashing = new FakePasswordHashing();
    final LogInService service = new LogInService(users, attempts, passwordHashing, Clock.fixed(NOW, ZoneOffset.UTC));

    User an;

    @BeforeEach
    void registerAn() {
        an = User.register(users.nextIdentity(), EMAIL, passwordHashing.hash("dung-mat-khau"), "An", NOW);
        users.save(an);
    }

    @Test
    @DisplayName("US-03: mật khẩu đúng thì đăng nhập được và xóa các lần sai trước đó")
    void correct_password_succeeds_and_clears_failures() {
        service.logIn(command("sai-mat-khau"));

        var result = service.logIn(command("dung-mat-khau"));

        assertThat(result).isEqualTo(new Success(an.id()));
        assertThat(attempts.find(EMAIL, IP)).isEmpty();
    }

    @Test
    @DisplayName("sai mật khẩu và email không tồn tại cho cùng kết quả, cùng tốn một lần so mật khẩu")
    void wrong_password_and_unknown_email_look_the_same() {
        var wrongPassword = service.logIn(command("sai-mat-khau"));
        var unknownEmail = service.logIn(new LogInCommand(new Email("ai-do@example.com"), "x", IP));

        assertThat(wrongPassword).isInstanceOf(InvalidCredentials.class);
        assertThat(unknownEmail).isInstanceOf(InvalidCredentials.class);
        assertThat(passwordHashing.matchCalls()).isEqualTo(2);
    }

    @Test
    @DisplayName("US-03: sai lần thứ 5 thì khóa, mật khẩu đúng cũng bị từ chối khi đang khóa")
    void fifth_failure_locks_and_even_the_right_password_is_refused() {
        for (int i = 0; i < 4; i++) {
            assertThat(service.logIn(command("sai-mat-khau"))).isInstanceOf(InvalidCredentials.class);
        }

        assertThat(service.logIn(command("sai-mat-khau"))).isEqualTo(new Locked(LoginAttempts.LOCK));
        assertThat(service.logIn(command("dung-mat-khau"))).isEqualTo(new Locked(LoginAttempts.LOCK));
    }

    @Test
    @DisplayName("đang khóa thì không so mật khẩu")
    void locked_attempt_does_not_check_the_password() {
        var locked = LoginAttempts.create(EMAIL, IP, NOW.minusSeconds(60));
        for (int i = 0; i < LoginAttempts.MAX_FAILURES; i++) {
            locked.recordFailure(NOW.minusSeconds(60));
        }
        attempts.save(locked);

        assertThat(service.logIn(command("dung-mat-khau"))).isEqualTo(new Locked(Duration.ofMinutes(14)));
        assertThat(passwordHashing.matchCalls()).isZero();
    }

    @Test
    @DisplayName("US-03: khóa theo cặp (email, IP): từ IP khác vẫn đăng nhập được")
    void lock_applies_to_the_email_and_ip_pair_only() {
        for (int i = 0; i < LoginAttempts.MAX_FAILURES; i++) {
            service.logIn(command("sai-mat-khau"));
        }

        var fromAnotherIp = service.logIn(new LogInCommand(EMAIL, "dung-mat-khau", "198.51.100.1"));

        assertThat(fromAnotherIp).isEqualTo(new Success(an.id()));
    }

    private static LogInCommand command(String password) {
        return new LogInCommand(EMAIL, password, IP);
    }
}
