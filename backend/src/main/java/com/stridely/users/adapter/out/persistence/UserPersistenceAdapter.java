package com.stridely.users.adapter.out.persistence;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.impl.TimeBasedEpochGenerator;
import com.stridely.users.application.port.out.UserRepository;
import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.User;
import com.stridely.users.domain.model.UserId;
import java.time.Clock;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
class UserPersistenceAdapter implements UserRepository {

    private static final String EMAIL_UNIQUE_CONSTRAINT = "users_email_uk";
    private static final TimeBasedEpochGenerator UUID_V7 = Generators.timeBasedEpochGenerator();

    private final UserJpaRepository jpa;
    private final Clock clock;

    UserPersistenceAdapter(UserJpaRepository jpa, Clock clock) {
        this.jpa = jpa;
        this.clock = clock;
    }

    @Override
    public UserId nextIdentity() {
        return new UserId(UUID_V7.generate());
    }

    @Override
    public Optional<User> findById(UserId id) {
        return jpa.findById(id.value()).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jpa.findByEmail(email.value()).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public void save(User user) {
        try {
            jpa.saveAndFlush(UserPersistenceMapper.toEntity(user, clock.instant()));
        } catch (DataIntegrityViolationException e) {
            // Dịch lỗi của database sang ngôn ngữ của domain; lỗi ràng buộc khác vẫn là lỗi bất ngờ
            if (violates(e, EMAIL_UNIQUE_CONSTRAINT)) {
                throw new EmailAlreadyUsedException();
            }
            throw e;
        }
    }

    private static boolean violates(DataIntegrityViolationException e, String constraint) {
        for (Throwable cause = e; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                return constraint.equalsIgnoreCase(violation.getConstraintName());
            }
        }
        return false;
    }
}
