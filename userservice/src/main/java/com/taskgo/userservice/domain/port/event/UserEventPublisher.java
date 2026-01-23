package com.taskgo.userservice.domain.port.event;

import com.taskgo.userservice.domain.event.*;

public interface UserEventPublisher {
    void publishUserCreated(UserCreatedEvent event);
    void publishUserUpdated(UserUpdatedEvent event);
    void publishUserDeleted(UserDeletedEvent event);
    void publishUserAuthenticated(UserAuthenticatedEvent event);
    void publishPasswordChanged(PasswordChangedEvent event);
    void publishUserStatusChanged(UserStatusChangedEvent event);
    void publishRaw(String eventType, String eventPayload);
    void publish(DomainEvent event);
}