package com.taskgo.userservice.domain.port.repository;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserCriteria;
import com.taskgo.userservice.domain.model.UserStatus;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

public interface UserReadRepository {
    Optional<User> findById(UserId id);
    Optional<User> findByEmail(Email email);
    Page<User> findByCriteria(UserCriteria criteria, Pageable pageable);
    List<User> findByStatus(UserStatus status);
    boolean existsById(UserId id);
    boolean existsByEmail(Email email);
}