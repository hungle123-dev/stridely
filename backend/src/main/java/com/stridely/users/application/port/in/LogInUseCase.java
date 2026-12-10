package com.stridely.users.application.port.in;

import com.stridely.users.application.command.LogInCommand;
import com.stridely.users.domain.model.UserId;
import java.time.Duration;

public interface LogInUseCase {

    /**
     * Trả kết quả thay vì ném exception khi đăng nhập thất bại. Ném exception thì transaction rollback và mất luôn lần sai
     * vừa đếm, nên không bao giờ khóa được (ADR-0004). Adapter web đổi kết quả thành lỗi HTTP sau khi đã commit.
     */
    LogInResult logIn(LogInCommand command);

    /** Chỉ có ba kết quả; {@code switch} bên gọi thiếu trường hợp nào là lỗi biên dịch. */
    sealed interface LogInResult {}

    record Success(UserId userId) implements LogInResult {}

    record InvalidCredentials() implements LogInResult {}

    record Locked(Duration retryAfter) implements LogInResult {}
}
