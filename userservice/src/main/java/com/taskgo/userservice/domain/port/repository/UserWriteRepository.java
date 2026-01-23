package com.taskgo.userservice.domain.port.repository;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;

public interface UserWriteRepository {
    void save(User user);
    boolean existsByEmail(Email email);
    User findById(UserId id);
    void delete(UserId id);
    long count();
}