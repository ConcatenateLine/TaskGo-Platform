package com.taskgo.userservice.infrastructure.service;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserStatus;
import com.taskgo.userservice.domain.model.UserCriteria;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CachedUserReadService implements UserReadRepository {
    
    private final UserReadRepository delegate;
    
    public CachedUserReadService(UserReadRepository delegate) {
        this.delegate = delegate;
    }
    
    @Override
    @Cacheable(value = "users", key = "#id.value()")
    @CircuitBreaker(name = "userService", fallbackMethod = "findByIdFallback")
    @Retry(name = "userService")
    public Optional<User> findById(UserId id) {
        return delegate.findById(id);
    }
    
    @Override
    @Cacheable(value = "users-by-email", key = "#email.value()")
    @CircuitBreaker(name = "userService", fallbackMethod = "findByEmailFallback")
    @Retry(name = "userService")
    public Optional<User> findByEmail(Email email) {
        return delegate.findByEmail(email);
    }
    
    @Override
    @CircuitBreaker(name = "userService", fallbackMethod = "findByCriteriaFallback")
    @Retry(name = "userService")
    public Page<User> findByCriteria(UserCriteria criteria, Pageable pageable) {
        // Don't cache complex queries with pagination
        return delegate.findByCriteria(criteria, pageable);
    }
    
    @Override
    @Cacheable(value = "users-by-status", key = "#status.value()")
    @CircuitBreaker(name = "userService", fallbackMethod = "findByStatusFallback")
    @Retry(name = "userService")
    public List<User> findByStatus(UserStatus status) {
        return delegate.findByStatus(status);
    }
    
    @Override
    @CircuitBreaker(name = "userService", fallbackMethod = "existsByIdFallback")
    @Retry(name = "userService")
    public boolean existsById(UserId id) {
        return delegate.existsById(id);
    }
    
    @Override
    @CircuitBreaker(name = "userService", fallbackMethod = "existsByEmailFallback")
    @Retry(name = "userService")
    public boolean existsByEmail(Email email) {
        return delegate.existsByEmail(email);
    }
    
    // Cache eviction methods (called when users are updated)
    @CacheEvict(value = {"users", "users-by-email"}, key = "#user.id.value()")
    public void evictUserCache(User user) {
        // This method is used to evict cache when user is updated
    }
    
    @CacheEvict(value = {"users", "users-by-email"}, key = "#userId.value()")
    public void evictUserCache(UserId userId) {
        // This method is used to evict cache when user is deleted
    }
    
    @CacheEvict(value = "users-by-status", allEntries = true)
    public void evictStatusCache() {
        // This method is used to evict status cache when user status changes
    }
    
    // Fallback methods
    public Optional<User> findByIdFallback(UserId id, Exception ex) {
        return Optional.empty();
    }
    
    public Optional<User> findByEmailFallback(Email email, Exception ex) {
        return Optional.empty();
    }
    
    public Page<User> findByCriteriaFallback(UserCriteria criteria, Pageable pageable, Exception ex) {
        return Page.empty();
    }
    
    public List<User> findByStatusFallback(UserStatus status, Exception ex) {
        return List.of();
    }
    
    public boolean existsByIdFallback(UserId id, Exception ex) {
        return false;
    }
    
    public boolean existsByEmailFallback(Email email, Exception ex) {
        return false;
    }
}