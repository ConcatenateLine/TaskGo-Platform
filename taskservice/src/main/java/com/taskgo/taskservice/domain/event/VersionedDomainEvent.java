package com.taskgo.taskservice.domain.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "eventType"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = TaskCreatedEventV1.class, name = "TASK_CREATED_V1"),
    @JsonSubTypes.Type(value = TaskUpdatedEventV1.class, name = "TASK_UPDATED_V1"),
    @JsonSubTypes.Type(value = TaskDeletedEventV1.class, name = "TASK_DELETED_V1")
})
public abstract class VersionedDomainEvent {
    private final String eventId;
    private final String eventType;
    private final long timestamp;
    private final String version;

    protected VersionedDomainEvent(String eventType, String version) {
        this.eventId = java.util.UUID.randomUUID().toString();
        this.eventType = eventType;
        this.version = version;
        this.timestamp = System.currentTimeMillis();
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getVersion() {
        return version;
    }
}
