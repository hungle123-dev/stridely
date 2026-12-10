package com.stridely.users.application.port.in;

import com.stridely.users.application.command.LogInCommand;
import com.stridely.users.application.view.UserView;
import java.time.Duration;

public interface LogInUseCase {

    /**
     * Trả kết quả thay vì ném lỗi khi sai mật khẩu: ném lỗi sẽ rollback transaction và mất luôn lần sai vừa đếm, khiến
     * khóa đăng nhập không bao giờ xảy ra.
     */
    LogInResult logIn(LogInCommand command);

    sealed interface LogInResult {}

    record Success(UserView user) implements LogInResult {}

    record InvalidCredentials() implements LogInResult {}

    record Locked(Duration retryAfter) implements LogInResult {}
}
