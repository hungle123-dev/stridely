package com.stridely.users.application;

import com.stridely.users.application.port.out.LoginAttemptsRepository;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.LoginAttempts;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Fake dùng chung cho test tầng application. Bản thật khóa dòng bằng {@code SELECT ... FOR UPDATE}; ở đây một luồng. */
public class InMemoryLoginAttemptsRepository implements LoginAttemptsRepository {

    private record Key(Email email, String clientIp) {}

    private final Map<Key, LoginAttempts> rows = new HashMap<>();

    @Override
    public LoginAttempts lockFor(Email email, String clientIp, Instant now) {
        return rows.computeIfAbsent(new Key(email, clientIp), k -> LoginAttempts.create(email, clientIp, now));
    }

    @Override
    public void save(LoginAttempts attempts) {
        rows.put(new Key(attempts.email(), attempts.clientIp()), attempts);
    }

    @Override
    public void delete(Email email, String clientIp) {
        rows.remove(new Key(email, clientIp));
    }

    public Optional<LoginAttempts> find(Email email, String clientIp) {
        return Optional.ofNullable(rows.get(new Key(email, clientIp)));
    }
}
