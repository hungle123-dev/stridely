package com.stridely.users.application.service;

import com.stridely.users.application.port.out.PasswordHasher;
import com.stridely.users.domain.model.PasswordHash;

/** Băm giả, đủ để kiểm luồng; Argon2id thật chạy trong AuthApiIT. */
class FakePasswordHasher implements PasswordHasher {

    int matchCalls;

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
}
