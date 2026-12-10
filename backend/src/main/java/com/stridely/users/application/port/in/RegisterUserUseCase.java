package com.stridely.users.application.port.in;

import com.stridely.users.application.command.RegisterUserCommand;
import com.stridely.users.application.view.UserView;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;

public interface RegisterUserUseCase {

    /** @throws EmailAlreadyUsedException email đã có tài khoản, kể cả khi hai người đăng ký cùng lúc */
    UserView register(RegisterUserCommand command);
}
