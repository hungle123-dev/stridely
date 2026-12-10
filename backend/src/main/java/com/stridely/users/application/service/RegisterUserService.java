package com.stridely.users.application.service;

import com.stridely.shared.application.UseCase;
import com.stridely.users.application.command.RegisterUserCommand;
import com.stridely.users.application.port.in.RegisterUserUseCase;
import com.stridely.users.application.port.out.PasswordHasher;
import com.stridely.users.application.port.out.UserRepository;
import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.User;
import java.time.Clock;

@UseCase
class RegisterUserService implements RegisterUserUseCase {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final Clock clock;

    RegisterUserService(UserRepository users, PasswordHasher passwordHasher, Clock clock) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    @Override
    public UserView register(RegisterUserCommand command) {
        // Kiểm trước để trả lỗi rõ trong trường hợp thường gặp; trường hợp hai người đăng ký cùng lúc do ràng buộc
        // UNIQUE trong users.add bắt
        if (users.findByEmail(command.email()).isPresent()) {
            throw new EmailAlreadyUsedException();
        }
        var user = User.register(
                users.nextIdentity(),
                command.email(),
                passwordHasher.hash(command.password()),
                command.fullName(),
                clock.instant());
        users.add(user);
        return UserView.from(user);
    }
}
