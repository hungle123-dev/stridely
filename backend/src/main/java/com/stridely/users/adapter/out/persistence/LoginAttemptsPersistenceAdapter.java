package com.stridely.users.adapter.out.persistence;

import com.stridely.users.application.port.out.LoginAttemptsRepository;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.LoginAttempts;
import java.sql.Timestamp;
import java.time.Instant;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * SQL thẳng thay vì JPA: cần {@code INSERT ... ON CONFLICT DO NOTHING} rồi {@code SELECT ... FOR UPDATE}, để hai lần
 * đăng nhập đồng thời của cùng một cặp (email, IP) không cùng tạo dòng mới và không ghi đè bộ đếm của nhau.
 */
@Component
class LoginAttemptsPersistenceAdapter implements LoginAttemptsRepository {

    private final JdbcClient jdbc;

    LoginAttemptsPersistenceAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public LoginAttempts lockFor(Email email, String clientIp, Instant now) {
        jdbc.sql("""
                        INSERT INTO login_attempts (email, client_ip, failures, window_started_at)
                        VALUES (:email, :clientIp, 0, :now)
                        ON CONFLICT (email, client_ip) DO NOTHING
                        """)
                .param("email", email.value())
                .param("clientIp", clientIp)
                .param("now", Timestamp.from(now))
                .update();
        return jdbc.sql("""
                        SELECT failures, window_started_at, locked_until
                        FROM login_attempts
                        WHERE email = :email AND client_ip = :clientIp
                        FOR UPDATE
                        """)
                .param("email", email.value())
                .param("clientIp", clientIp)
                .query((rs, row) -> LoginAttempts.restore(
                        email,
                        clientIp,
                        rs.getInt("failures"),
                        rs.getTimestamp("window_started_at").toInstant(),
                        toInstant(rs.getTimestamp("locked_until"))))
                .single();
    }

    @Override
    public void save(LoginAttempts attempts) {
        jdbc.sql("""
                        UPDATE login_attempts
                        SET failures = :failures, window_started_at = :windowStartedAt, locked_until = :lockedUntil
                        WHERE email = :email AND client_ip = :clientIp
                        """)
                .param("failures", attempts.failures())
                .param("windowStartedAt", Timestamp.from(attempts.windowStartedAt()))
                .param(
                        "lockedUntil",
                        attempts.lockedUntil().map(Timestamp::from).orElse(null))
                .param("email", attempts.email().value())
                .param("clientIp", attempts.clientIp())
                .update();
    }

    @Override
    public void delete(Email email, String clientIp) {
        jdbc.sql("DELETE FROM login_attempts WHERE email = :email AND client_ip = :clientIp")
                .param("email", email.value())
                .param("clientIp", clientIp)
                .update();
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
