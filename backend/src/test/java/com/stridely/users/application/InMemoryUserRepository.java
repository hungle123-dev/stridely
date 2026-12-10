package com.stridely.users.application;

import com.stridely.users.application.port.out.UserRepository;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.User;
import com.stridely.users.domain.model.UserId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Fake dùng chung cho test tầng application. */
public class InMemoryUserRepository implements UserRepository {

    private final Map<UserId, User> users = new LinkedHashMap<>();

    @Override
    public UserId nextIdentity() {
        return new UserId(UUID.randomUUID());
    }

    @Override
    public Optional<User> findById(UserId id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return users.values().stream().filter(u -> u.email().equals(email)).findFirst();
    }

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }
}
