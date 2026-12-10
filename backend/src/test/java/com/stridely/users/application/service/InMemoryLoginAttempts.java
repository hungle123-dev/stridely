package com.stridely.users.application.service;

import com.stridely.users.application.port.out.LoginAttemptRepository;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.LoginAttempts;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Cài đặt thật dùng {@code SELECT ... FOR UPDATE}; ở đây một luồng nên không cần khóa. */
class InMemoryLoginAttempts implements LoginAttemptRepository {

    private record Key(Email email, String clientIp) {}

    private final Map<Key, LoginAttempts> rows = new HashMap<>();

    @Override
    public LoginAttempts lockFor(Email email, String clientIp, Instant now) {
        return rows.computeIfAbsent(new Key(email, clientIp), k -> LoginAttempts.none(email, clientIp, now));
    }

    @Override
    public void save(LoginAttempts attempts) {
        rows.put(new Key(attempts.email(), attempts.clientIp()), attempts);
    }

    @Override
    public void delete(Email email, String clientIp) {
        rows.remove(new Key(email, clientIp));
    }

    Optional<LoginAttempts> find(Email email, String clientIp) {
        return Optional.ofNullable(rows.get(new Key(email, clientIp)));
    }
}
