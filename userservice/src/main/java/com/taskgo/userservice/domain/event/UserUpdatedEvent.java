package com.taskgo.userservice.domain.event;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.domain.model.UserStatus;
import com.taskgo.userservice.domain.model.Role;
import java.util.List;
import java.util.Map;

public class UserUpdatedEvent extends DomainEvent {
    private final UserId userId;
    private final Email email;
    private final UserProfile profile;
    private final UserStatus status;
    private final List<Role> roles;
    
    public UserUpdatedEvent(UserId userId, Email email, UserProfile profile,
                          UserStatus status, List<Role> roles, Long aggregateVersion) {
        super("UserUpdatedEvent", userId.toString(), "User", aggregateVersion);
        this.userId = userId;
        this.email = email;
        this.profile = profile;
        this.status = status;
        this.roles = List.copyOf(roles);
    }
    
    public UserId getUserId() {
        return userId;
    }
    
    public Email getEmail() {
        return email;
    }
    
    public UserProfile getProfile() {
        return profile;
    }
    
    public UserStatus getStatus() {
        return status;
    }
    
    public List<Role> getRoles() {
        return List.copyOf(roles);
    }
    
    public Map<String, Object> getMetadata() {
        return Map.of(
            "firstName", profile.getFirstName(),
            "lastName", profile.getLastName(),
            "status", status.getValue(),
            "occurredAt", getOccurredAt()
        );
    }
}