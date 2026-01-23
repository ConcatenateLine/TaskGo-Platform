package com.taskgo.userservice.infrastructure.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskgo.userservice.domain.event.DomainEvent;
import com.taskgo.userservice.domain.event.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class EventDeserializer {
    
    private final ObjectMapper objectMapper;
    private final Map<String, Function<String, DomainEvent>> eventDeserializers;
    
    public EventDeserializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.eventDeserializers = initializeDeserializers();
    }
    
    private Map<String, Function<String, DomainEvent>> initializeDeserializers() {
        Map<String, Function<String, DomainEvent>> deserializers = new HashMap<>();
        
        deserializers.put("UserCreatedEvent", this::deserializeUserCreatedEvent);
        deserializers.put("UserUpdatedEvent", this::deserializeUserUpdatedEvent);
        deserializers.put("UserDeletedEvent", this::deserializeUserDeletedEvent);
        deserializers.put("UserAuthenticatedEvent", this::deserializeUserAuthenticatedEvent);
        deserializers.put("PasswordChangedEvent", this::deserializePasswordChangedEvent);
        deserializers.put("UserStatusChangedEvent", this::deserializeUserStatusChangedEvent);
        
        return deserializers;
    }
    
    public DomainEvent deserialize(String eventType, String eventPayload) {
        Function<String, DomainEvent> deserializer = eventDeserializers.get(eventType);
        
        if (deserializer == null) {
            throw new IllegalArgumentException("Unknown event type: " + eventType);
        }
        
        try {
            return deserializer.apply(eventPayload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize event of type: " + eventType, e);
        }
    }
    
    private UserCreatedEvent deserializeUserCreatedEvent(String payload) {
        try {
            return objectMapper.readValue(payload, UserCreatedEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize UserCreatedEvent", e);
        }
    }
    
    private UserUpdatedEvent deserializeUserUpdatedEvent(String payload) {
        try {
            return objectMapper.readValue(payload, UserUpdatedEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize UserUpdatedEvent", e);
        }
    }
    
    private UserDeletedEvent deserializeUserDeletedEvent(String payload) {
        try {
            return objectMapper.readValue(payload, UserDeletedEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize UserDeletedEvent", e);
        }
    }
    
    private UserAuthenticatedEvent deserializeUserAuthenticatedEvent(String payload) {
        try {
            return objectMapper.readValue(payload, UserAuthenticatedEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize UserAuthenticatedEvent", e);
        }
    }
    
    private PasswordChangedEvent deserializePasswordChangedEvent(String payload) {
        try {
            return objectMapper.readValue(payload, PasswordChangedEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize PasswordChangedEvent", e);
        }
    }
    
    private UserStatusChangedEvent deserializeUserStatusChangedEvent(String payload) {
        try {
            return objectMapper.readValue(payload, UserStatusChangedEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize UserStatusChangedEvent", e);
        }
    }
}
