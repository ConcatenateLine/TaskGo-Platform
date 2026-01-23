package com.taskgo.userservice.domain.event;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import java.util.Map;

public class UserDeletedEvent extends DomainEvent {
    private final UserId userId;
    private final Email email;
    private final String reason;
    
    public UserDeletedEvent(UserId userId, Email email, String reason, Long aggregateVersion) {
        super("UserDeletedEvent", userId.toString(), "User", aggregateVersion);
        this.userId = userId;
        this.email = email;
        this.reason = reason;
    }
    
    public UserId getUserId() {
        return userId;
    }
    
    public Email getEmail() {
        return email;
    }
    
    public String getReason() {
        return reason;
    }
    
    public Map<String, Object> getMetadata() {
        return Map.of(
            "reason", reason != null ? reason : "User initiated",
            "occurredAt", getOccurredAt()
        );
    }
}