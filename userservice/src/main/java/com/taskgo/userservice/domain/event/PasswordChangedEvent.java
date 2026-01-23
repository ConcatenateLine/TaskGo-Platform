package com.taskgo.userservice.domain.event;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import java.util.Map;

public class PasswordChangedEvent extends DomainEvent {
    private final UserId userId;
    private final Email email;
    private final boolean wasForced;
    
    public PasswordChangedEvent(UserId userId, Email email, boolean wasForced, Long aggregateVersion) {
        super("PasswordChangedEvent", userId.toString(), "User", aggregateVersion);
        this.userId = userId;
        this.email = email;
        this.wasForced = wasForced;
    }
    
    public UserId getUserId() {
        return userId;
    }
    
    public Email getEmail() {
        return email;
    }
    
    public boolean wasForced() {
        return wasForced;
    }
    
    public Map<String, Object> getMetadata() {
        return Map.of(
            "wasForced", wasForced,
            "occurredAt", getOccurredAt()
        );
    }
}