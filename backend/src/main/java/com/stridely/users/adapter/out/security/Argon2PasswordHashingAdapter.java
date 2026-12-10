package com.stridely.users.adapter.out.security;

import com.stridely.users.application.port.out.PasswordHashingPort;
import com.stridely.users.domain.model.PasswordHash;
import java.util.UUID;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Băm mật khẩu bằng Argon2id, lựa chọn đầu tiên của OWASP Password Storage Cheat Sheet (NFR-03, G8.02 mục 3.1).
 *
 * <p>Tham số theo mức tối thiểu của OWASP: 19 MiB bộ nhớ, 2 vòng, 1 luồng. Chuỗi hash tự ghi lại các tham số này
 * ({@code $argon2id$v=19$m=19456,t=2,p=1$...}), nên sau này tăng tham số thì hash cũ vẫn kiểm được.
 */
@Component
class Argon2PasswordHashingAdapter implements PasswordHashingPort {

    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final int PARALLELISM = 1;
    private static final int MEMORY_KIB = 19 * 1024;
    private static final int ITERATIONS = 2;

    private final Argon2PasswordEncoder encoder =
            new Argon2PasswordEncoder(SALT_BYTES, HASH_BYTES, PARALLELISM, MEMORY_KIB, ITERATIONS);

    // Băm một lần lúc khởi động một mật khẩu ngẫu nhiên không ai biết
    private final PasswordHash dummy = hash(UUID.randomUUID().toString());

    @Override
    public PasswordHash hash(String rawPassword) {
        return new PasswordHash(encoder.encode(rawPassword));
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash hash) {
        return encoder.matches(rawPassword, hash.value());
    }

    @Override
    public PasswordHash dummy() {
        return dummy;
    }
}
