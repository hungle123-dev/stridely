package com.stridely.users.application.port.out;

import com.stridely.users.domain.model.PasswordHash;

public interface PasswordHashingPort {

    PasswordHash hash(String rawPassword);

    boolean matches(String rawPassword, PasswordHash hash);

    /**
     * Hash của một mật khẩu không ai biết. So khớp với nó khi email không có tài khoản, để hai trường hợp tốn thời gian
     * như nhau và kẻ dò không đo được email nào có thật (G8.02 mục 3.3).
     */
    PasswordHash dummy();
}
