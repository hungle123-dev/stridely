package com.stridely.users.application;

import com.stridely.users.application.port.out.PasswordHashingPort;
import com.stridely.users.domain.model.PasswordHash;

/** Fake dùng chung cho test tầng application: băm giả để kiểm luồng; Argon2id thật chạy trong {@code AuthApiIT}. */
public class FakePasswordHashing implements PasswordHashingPort {

    private int matchCalls;

    @Override
    public PasswordHash hash(String rawPassword) {
        return new PasswordHash("fake:" + rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash hash) {
        matchCalls++;
        return hash.value().equals("fake:" + rawPassword);
    }

    @Override
    public PasswordHash dummy() {
        return new PasswordHash("fake:\u0000");
    }

    /** Số lần đã so mật khẩu: để kiểm email không tồn tại vẫn tốn một lần so. */
    public int matchCalls() {
        return matchCalls;
    }
}
