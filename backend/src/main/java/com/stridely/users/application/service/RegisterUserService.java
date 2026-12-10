package com.stridely.users.application.service;

import com.stridely.shared.application.UseCase;
import com.stridely.users.application.command.RegisterUserCommand;
import com.stridely.users.application.port.in.RegisterUserUseCase;
import com.stridely.users.application.port.out.PasswordHashingPort;
import com.stridely.users.application.port.out.UserRepository;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.User;
import com.stridely.users.domain.model.UserId;
import java.time.Clock;

@UseCase
class RegisterUserService implements RegisterUserUseCase {

    private final UserRepository users;
    private final PasswordHashingPort passwordHashing;
    private final Clock clock;

    RegisterUserService(UserRepository users, PasswordHashingPort passwordHashing, Clock clock) {
        this.users = users;
        this.passwordHashing = passwordHashing;
        this.clock = clock;
    }

    @Override
    public UserId register(RegisterUserCommand command) {
        // Kiểm trước để báo lỗi rõ trong trường hợp thường gặp. Hai người đăng ký cùng lúc thì cả hai đều qua bước này;
        // ràng buộc UNIQUE trong users.save chặn người thứ hai.
        if (users.findByEmail(command.email()).isPresent()) {
            throw new EmailAlreadyUsedException();
        }
        var user = User.register(
                users.nextIdentity(),
                command.email(),
                passwordHashing.hash(command.password()),
                command.fullName(),
                clock.instant());
        users.save(user);
        return user.id();
    }
}
