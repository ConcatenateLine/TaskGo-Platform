package com.taskgo.userservice.infrastructure.persistence.repository;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;
import com.taskgo.userservice.infrastructure.persistence.entity.UserEntity;
import com.taskgo.userservice.infrastructure.persistence.mapper.UserMapper;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class UserWriteRepositoryImpl implements UserWriteRepository {
    private final UserJpaRepository userJpaRepository;
    private final UserMapper userMapper;

    public UserWriteRepositoryImpl(UserJpaRepository userJpaRepository, UserMapper userMapper) {
        this.userJpaRepository = userJpaRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public void save(User user) {
        UserEntity entity = userMapper.toEntity(user);
        if (entity != null) {
            userJpaRepository.save(entity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(Email email) {
        return userJpaRepository.existsByEmail(email.getValue());
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(UserId id) {
        Optional<UserEntity> entity = userJpaRepository.findById(id.getValue());
        return entity.map(UserMapper::toDomain).orElse(null);
    }

    @Override
    @Transactional
    public void delete(UserId id) {
        userJpaRepository.deleteById(id.getValue());
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return userJpaRepository.count();
    }
}
