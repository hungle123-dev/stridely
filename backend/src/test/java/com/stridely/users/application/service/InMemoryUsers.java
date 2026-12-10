package com.stridely.users.application.service;

import com.stridely.users.application.port.out.UserRepository;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.User;
import com.stridely.users.domain.model.UserId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

class InMemoryUsers implements UserRepository {

    private final Map<UserId, User> byId = new LinkedHashMap<>();

    @Override
    public UserId nextIdentity() {
        return new UserId(UUID.randomUUID());
    }

    @Override
    public Optional<User> findById(UserId id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return byId.values().stream().filter(u -> u.email().equals(email)).findFirst();
    }

    @Override
    public void add(User user) {
        byId.put(user.id(), user);
    }
}
