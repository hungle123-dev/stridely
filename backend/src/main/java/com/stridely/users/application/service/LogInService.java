package com.stridely.users.application.service;

import com.stridely.shared.application.UseCase;
import com.stridely.users.application.command.LogInCommand;
import com.stridely.users.application.port.in.LogInUseCase;
import com.stridely.users.application.port.out.LoginAttemptRepository;
import com.stridely.users.application.port.out.PasswordHasher;
import com.stridely.users.application.port.out.UserRepository;
import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.model.User;
import java.time.Clock;

/** Luồng đăng nhập theo G8.02 mục 3.3, kèm khóa theo cặp (email, IP) của ADR-0004. */
@UseCase
class LogInService implements LogInUseCase {

    private final UserRepository users;
    private final LoginAttemptRepository loginAttempts;
    private final PasswordHasher passwordHasher;
    private final Clock clock;

    LogInService(
            UserRepository users, LoginAttemptRepository loginAttempts, PasswordHasher passwordHasher, Clock clock) {
        this.users = users;
        this.loginAttempts = loginAttempts;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    @Override
    public LogInResult logIn(LogInCommand command) {
        var now = clock.instant();
        var attempts = loginAttempts.lockFor(command.email(), command.clientIp(), now);
        var lockRemaining = attempts.lockRemaining(now);
        if (lockRemaining.isPresent()) {
            return new Locked(lockRemaining.get());
        }

        var user = users.findByEmail(command.email());
        // Email không có tài khoản vẫn so với một hash giả, để hai trường hợp tốn thời gian như nhau
        var hash = user.map(User::passwordHash).orElseGet(passwordHasher::dummy);
        var passwordMatches = passwordHasher.matches(command.password(), hash);

        if (user.isPresent() && passwordMatches) {
            loginAttempts.delete(command.email(), command.clientIp());
            return new Success(UserView.from(user.get()));
        }
        attempts.recordFailure(now);
        loginAttempts.save(attempts);
        return attempts.lockRemaining(now).<LogInResult>map(Locked::new).orElseGet(InvalidCredentials::new);
    }
}
