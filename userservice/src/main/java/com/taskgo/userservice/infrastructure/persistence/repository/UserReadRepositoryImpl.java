package com.taskgo.userservice.infrastructure.persistence.repository;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserStatus;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.model.UserCriteria;
import com.taskgo.userservice.infrastructure.persistence.entity.UserEntity;
import com.taskgo.userservice.infrastructure.persistence.mapper.UserMapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class UserReadRepositoryImpl implements UserReadRepository {
    private final UserJpaRepository userJpaRepository;

    public UserReadRepositoryImpl(UserJpaRepository userJpaRepository) {
        System.out.println("DEBUG: UserReadRepositoryImpl bean created!");
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(UserId id) {
        return userJpaRepository.findById(id.getValue())
                .map(UserMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(Email email) {
        System.out.println("DEBUG: Looking up user with email: " + email.getValue());
        Optional<UserEntity> entity = userJpaRepository.findByEmail(email.getValue());
        System.out.println("DEBUG: Found entity: " + (entity.isPresent() ? "YES" : "NO"));
        if (entity.isPresent()) {
            System.out.println("DEBUG: Entity email: " + entity.get().getEmail());
            System.out.println("DEBUG: Entity ID: " + entity.get().getId());
        }
        return entity.map(UserMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public Page<User> findByCriteria(UserCriteria criteria, Pageable pageable) {
        Specification<UserEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.email() != null) {
                predicates.add(cb.equal(root.get("email"), criteria.email().getValue()));
            }
            if (criteria.status() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.status().getValue()));
            }
            if (criteria.version() != null) {
                predicates.add(cb.equal(root.get("version"), criteria.version()));
            }
            if (criteria.roles() != null && !criteria.roles().isEmpty()) {
                predicates.add(root.get("roles").in(criteria.roles()));
            }
            // Add other criteria fields as needed

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<UserEntity> entities = userJpaRepository.findAll(spec, pageable);
        List<User> domainUsers = entities.getContent().stream()
                .map(UserMapper::toDomain)
                .toList();

        return new PageImpl<>(domainUsers, pageable, entities.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByStatus(UserStatus status) {
        return userJpaRepository.findByStatus(status.getValue())
                .stream()
                .map(UserMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UserId id) {
        return userJpaRepository.existsById(id.getValue());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(Email email) {
        return userJpaRepository.existsByEmail(email.getValue());
    }
}