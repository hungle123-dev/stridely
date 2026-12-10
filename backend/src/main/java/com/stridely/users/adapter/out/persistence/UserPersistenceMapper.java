package com.stridely.users.adapter.out.persistence;

import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.PasswordHash;
import com.stridely.users.domain.model.Role;
import com.stridely.users.domain.model.User;
import com.stridely.users.domain.model.UserId;
import java.time.Instant;

/** Chuyển giữa aggregate và entity JPA; domain không biết JPA tồn tại (ADR-0001). */
final class UserPersistenceMapper {

    private UserPersistenceMapper() {}

    static UserJpaEntity toEntity(User user, Instant now) {
        return new UserJpaEntity(
                user.id().value(),
                user.email().value(),
                user.passwordHash().value(),
                user.fullName(),
                user.role().name(),
                user.version(),
                user.createdAt(),
                now);
    }

    static User toDomain(UserJpaEntity entity) {
        return User.restore(
                new UserId(entity.getId()),
                new Email(entity.getEmail()),
                new PasswordHash(entity.getPasswordHash()),
                entity.getFullName(),
                Role.valueOf(entity.getRole()),
                entity.getCreatedAt(),
                entity.getVersion());
    }
}
