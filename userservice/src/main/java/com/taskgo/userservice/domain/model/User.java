package com.taskgo.userservice.domain.model;

import com.taskgo.userservice.domain.model.command.*;
import com.taskgo.userservice.application.command.CreateAdminUserCommand;
import com.taskgo.userservice.domain.event.*;
import com.taskgo.userservice.domain.exception.*;
import com.taskgo.userservice.domain.service.PasswordValidator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class User {
    private final UserId id;
    private final Email email;
    private EncryptedPassword password;
    private UserProfile profile;
    private UserStatus status;
    private final List<Role> roles;
    private Long version;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private final List<DomainEvent> domainEvents;
    
    // Public constructor ONLY for reconstitution (e.g. from DB)
    public User(UserId id, Email email, EncryptedPassword password, 
                UserProfile profile, UserStatus status, List<Role> roles,
                Long version, LocalDateTime createdAt, LocalDateTime updatedAt, 
                LocalDateTime deletedAt) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.profile = profile;
        this.status = status;
        this.roles = new ArrayList<>(roles);
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
        this.domainEvents = new ArrayList<>();
    }
    
    public static User create(CreateUserCommand command) {
        User user = new User(
            UserId.generate(),
            command.email(),
            command.password(),
            command.profile(),
            UserStatus.ACTIVE,
            new ArrayList<>(List.of(Role.USER)),
            0L,
            LocalDateTime.now(),
            LocalDateTime.now(),
            null
        );
        
        user.addDomainEvent(new UserCreatedEvent(
            user.getId(),
            user.getEmail(),
            user.getProfile(),
            user.getRoles(),
            user.getVersion()
        ));
        
        return user;
    }
    
    public static User createAdmin(CreateAdminUserCommand command, PasswordValidator passwordValidator) {
        passwordValidator.validate(command.password());
        
        User user = new User(
            UserId.generate(),
            command.email(),
            EncryptedPassword.fromHash(command.password()), // Will be encrypted in infrastructure
            command.profile(),
            UserStatus.ACTIVE,
            new ArrayList<>(command.roles()),
            0L,
            LocalDateTime.now(),
            LocalDateTime.now(),
            null
        );
        
        user.addDomainEvent(new UserCreatedEvent(
            user.getId(),
            user.getEmail(),
            user.getProfile(),
            user.getRoles(),
            user.getVersion()
        ));
        
        return user;
    }
    
    public UserAuthenticated authenticate(String rawPassword, String clientIp, String userAgent) {
        if (status != UserStatus.ACTIVE) {
            throw new UserSuspendedException("User account is not active");
        }
        
        // Password verification must be done at infrastructure level
        // This domain method should not handle password verification directly
        throw new UnsupportedOperationException(
            "Authentication must be handled at infrastructure level using InfrastructureAuthenticationService"
        );
    }
    
    public void updateProfile(UpdateUserCommand command) {
        this.profile = command.profile();
        this.updatedAt = LocalDateTime.now();
        this.incrementVersion();
        
        UserUpdatedEvent event = new UserUpdatedEvent(
            this.id,
            this.email,
            this.profile,
            this.status,
            this.roles,
            this.version
        );
        
        this.addDomainEvent(event);
    }
    
    public void changePassword(String newPassword, com.taskgo.userservice.infrastructure.security.service.PasswordEncoder passwordEncoder, boolean wasForced) {        
        this.password = EncryptedPassword.of(passwordEncoder.encode(newPassword));
        this.updatedAt = LocalDateTime.now();
        this.incrementVersion();
        
        PasswordChangedEvent event = new PasswordChangedEvent(
            this.id,
            this.email,
            wasForced,
            this.version
        );
        
        this.addDomainEvent(event);
    }
    
    public void suspend() {
        this.status = UserStatus.SUSPENDED;
        this.updatedAt = LocalDateTime.now();
        this.incrementVersion();
        
        UserStatusChangedEvent event = new UserStatusChangedEvent(
            this.id,
            this.email,
            UserStatus.ACTIVE,
            UserStatus.SUSPENDED,
            this.version
        );
        
        this.addDomainEvent(event);
    }
    
    public void activate() {
        this.status = UserStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
        this.incrementVersion();
        
        UserStatusChangedEvent event = new UserStatusChangedEvent(
            this.id,
            this.email,
            UserStatus.SUSPENDED,
            UserStatus.ACTIVE,
            this.version
        );
        
        this.addDomainEvent(event);
    }
    
    public void delete(String reason) {
        this.status = UserStatus.DELETED;
        this.deletedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.incrementVersion();
        
        UserDeletedEvent event = new UserDeletedEvent(
            this.id,
            this.email,
            reason,
            this.version
        );
        
        this.addDomainEvent(event);
    }
    
    private void addDomainEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }
    
    private void incrementVersion() {
        this.version++;
    }
    
    public UserId getId() { return id; }
    public Email getEmail() { return email; }
    public EncryptedPassword getPassword() { return password; }
    public UserProfile getProfile() { return profile; }
    public UserStatus getStatus() { return status; }
    public List<Role> getRoles() { return new ArrayList<>(roles); }
    public Long getVersion() { return version; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public List<DomainEvent> getDomainEvents() { return new ArrayList<>(domainEvents); }
    
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
}