package com.taskgo.userservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "outbox")
public class OutboxEntity {
    @Id
    @Column(name = "id", updatable = false)
    private UUID id;
    
    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;
    
    @Column(name = "event_payload", nullable = false, columnDefinition = "TEXT")
    private String eventPayload;
    
    @Column(name = "aggregate_id", nullable = false, length = 36)
    private UUID aggregateId;
    
    @Column(name = "aggregate_type", nullable = false, length = 50)
    private String aggregateType;
    
    @Column(name = "aggregate_version", nullable = false)
    private Long aggregateVersion;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status;
    
    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;
    
    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries;
    
    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "processed_at")
    private LocalDateTime processedAt;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    public OutboxEntity() {}
    
    public OutboxEntity(String eventType, String eventPayload, UUID aggregateId, 
                       String aggregateType, Long aggregateVersion) {
        this.id = UUID.randomUUID();
        this.eventType = eventType;
        this.eventPayload = eventPayload;
        this.aggregateId = aggregateId;
        this.aggregateType = aggregateType;
        this.aggregateVersion = aggregateVersion;
        this.status = Status.PENDING;
        this.retryCount = 0;
        this.maxRetries = 3;
    }
    
    // Getters
    public UUID getId() { return id; }
    public String getEventType() { return eventType; }
    public String getEventPayload() { return eventPayload; }
    public UUID getAggregateId() { return aggregateId; }
    public String getAggregateType() { return aggregateType; }
    public Long getAggregateVersion() { return aggregateVersion; }
    public Status getStatus() { return status; }
    public Integer getRetryCount() { return retryCount; }
    public Integer getMaxRetries() { return maxRetries; }
    public LocalDateTime getNextRetryAt() { return nextRetryAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public String getErrorMessage() { return errorMessage; }
    
    // Setters
    public void setId(UUID id) { this.id = id; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public void setEventPayload(String eventPayload) { this.eventPayload = eventPayload; }
    public void setAggregateId(UUID aggregateId) { this.aggregateId = aggregateId; }
    public void setAggregateType(String aggregateType) { this.aggregateType = aggregateType; }
    public void setAggregateVersion(Long aggregateVersion) { this.aggregateVersion = aggregateVersion; }
    public void setStatus(Status status) { this.status = status; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }
    public void setMaxRetries(Integer maxRetries) { this.maxRetries = maxRetries; }
    public void setNextRetryAt(LocalDateTime nextRetryAt) { this.nextRetryAt = nextRetryAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public enum Status {
        PENDING, PROCESSED, FAILED
    }
}