package com.taskgo.taskservice.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskgo.taskservice.domain.event.VersionedDomainEvent;
import com.taskgo.taskservice.domain.event.TaskCreatedEvent;
import com.taskgo.taskservice.domain.event.TaskUpdatedEvent;
import com.taskgo.taskservice.domain.event.TaskDeletedEvent;

import org.springframework.stereotype.Service;

@Service
public class EventVersioningService {
    private final ObjectMapper objectMapper;

    public EventVersioningService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public VersionedDomainEvent toVersionedEvent(Object legacyEvent) {
        if (legacyEvent instanceof TaskCreatedEvent created) {
            return new com.taskgo.taskservice.domain.event.TaskCreatedEventV1(
                created.taskId(), 
                created.title(), 
                created.userId()
            );
        }
        
        if (legacyEvent instanceof TaskUpdatedEvent updated) {
            return new com.taskgo.taskservice.domain.event.TaskUpdatedEventV1(
                updated.taskId(),
                updated.title(),
                updated.status(),
                updated.priority(),
                updated.project(),
                updated.userId()
            );
        }
        
        if (legacyEvent instanceof TaskDeletedEvent deleted) {
            return new com.taskgo.taskservice.domain.event.TaskDeletedEventV1(
                deleted.taskId(),
                deleted.userId()
            );
        }
        
        throw new IllegalArgumentException("Unsupported event type: " + legacyEvent.getClass().getSimpleName());
    }

    public String serializeEvent(VersionedDomainEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize event", e);
        }
    }

    public VersionedDomainEvent deserializeEvent(String eventJson, String eventType) {
        try {
            Class<? extends VersionedDomainEvent> eventClass = getEventClass(eventType);
            return objectMapper.readValue(eventJson, eventClass);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize event: " + eventType, e);
        }
    }

    private Class<? extends VersionedDomainEvent> getEventClass(String eventType) {
        return switch (eventType) {
            case "TASK_CREATED_V1" -> com.taskgo.taskservice.domain.event.TaskCreatedEventV1.class;
            case "TASK_UPDATED_V1" -> com.taskgo.taskservice.domain.event.TaskUpdatedEventV1.class;
            case "TASK_DELETED_V1" -> com.taskgo.taskservice.domain.event.TaskDeletedEventV1.class;
            default -> throw new IllegalArgumentException("Unknown event type: " + eventType);
        };
    }

    public boolean isVersionSupported(String version) {
        return "1.0".equals(version);
    }
}
