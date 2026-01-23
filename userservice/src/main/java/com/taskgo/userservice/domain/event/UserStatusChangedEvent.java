package com.taskgo.userservice.domain.event;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserStatus;
import java.util.Map;

public class UserStatusChangedEvent extends DomainEvent {
    private final UserId userId;
    private final Email email;
    private final UserStatus previousStatus;
    private final UserStatus newStatus;
    
    public UserStatusChangedEvent(UserId userId, Email email, UserStatus previousStatus,
                                UserStatus newStatus, Long aggregateVersion) {
        super("UserStatusChangedEvent", userId.toString(), "User", aggregateVersion);
        this.userId = userId;
        this.email = email;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
    }
    
    public UserId getUserId() {
        return userId;
    }
    
    public Email getEmail() {
        return email;
    }
    
    public UserStatus getPreviousStatus() {
        return previousStatus;
    }
    
    public UserStatus getNewStatus() {
        return newStatus;
    }
    
    public Map<String, Object> getMetadata() {
        return Map.of(
            "previousStatus", previousStatus.getValue(),
            "newStatus", newStatus.getValue(),
            "occurredAt", getOccurredAt()
        );
    }
}