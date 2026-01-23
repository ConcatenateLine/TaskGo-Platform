package com.taskgo.userservice.domain.event;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.domain.model.Role;
import java.util.List;
import java.util.Map;

public class UserCreatedEvent extends DomainEvent {
    private final UserId userId;
    private final Email email;
    private final UserProfile profile;
    private final List<Role> roles;
    private final Map<String, Object> metadata;
    
    public UserCreatedEvent(UserId userId, Email email, UserProfile profile, 
                          List<Role> roles, Long aggregateVersion) {
        super("UserCreatedEvent", userId.toString(), "User", aggregateVersion);
        this.userId = userId;
        this.email = email;
        this.profile = profile;
        this.roles = List.copyOf(roles);
        this.metadata = Map.of(
            "firstName", profile.getFirstName(),
            "lastName", profile.getLastName(),
            "occurredAt", getOccurredAt()
        );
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
    
    public List<Role> getRoles() {
        return List.copyOf(roles);
    }
    
    public Map<String, Object> getMetadata() {
        return Map.copyOf(metadata);
    }
}