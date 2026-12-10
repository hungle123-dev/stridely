package com.stridely.users.application.port.in;

import com.stridely.users.application.command.RegisterUserCommand;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.UserId;

public interface RegisterUserUseCase {

    /** @throws EmailAlreadyUsedException email đã có tài khoản, kể cả khi hai người đăng ký cùng lúc */
    UserId register(RegisterUserCommand command);
}
