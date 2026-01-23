package com.taskgo.userservice.domain.event;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import java.util.Map;

public class UserAuthenticatedEvent extends DomainEvent {
    private final UserId userId;
    private final Email email;
    private final String authResult;
    private final String clientIp;
    private final String userAgent;
    
    public UserAuthenticatedEvent(UserId userId, Email email, String authResult, 
                              String clientIp, String userAgent, Long aggregateVersion) {
        super("UserAuthenticatedEvent", userId.toString(), "User", aggregateVersion);
        this.userId = userId;
        this.email = email;
        this.authResult = authResult;
        this.clientIp = clientIp;
        this.userAgent = userAgent;
    }
    
    public UserId getUserId() {
        return userId;
    }
    
    public Email getEmail() {
        return email;
    }
    
    public String getAuthResult() {
        return authResult;
    }
    
    public String getClientIp() {
        return clientIp;
    }
    
    public String getUserAgent() {
        return userAgent;
    }
    
    public Map<String, Object> getMetadata() {
        return Map.of(
            "authResult", authResult,
            "clientIp", clientIp != null ? clientIp : "unknown",
            "userAgent", userAgent != null ? userAgent : "unknown",
            "occurredAt", getOccurredAt()
        );
    }
}