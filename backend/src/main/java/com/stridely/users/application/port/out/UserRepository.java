package com.stridely.users.application.port.out;

import com.stridely.users.domain.exception.EmailAlreadyUsedException;
import com.stridely.users.domain.model.Email;
import com.stridely.users.domain.model.User;
import com.stridely.users.domain.model.UserId;
import java.util.Optional;

public interface UserRepository {

    /** ID mới, UUID v7 (docs/erd.md quyết định 1). */
    UserId nextIdentity();

    Optional<User> findById(UserId id);

    Optional<User> findByEmail(Email email);

    /**
     * Lưu tài khoản mới và ghi xuống database ngay, để trùng email lộ ra trong lời gọi này chứ không phải lúc commit.
     *
     * @throws EmailAlreadyUsedException ràng buộc {@code UNIQUE} bắt được: người khác vừa đăng ký cùng email
     */
    void add(User user);
}
