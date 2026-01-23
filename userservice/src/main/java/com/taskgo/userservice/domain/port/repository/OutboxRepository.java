package com.taskgo.userservice.domain.port.repository;

import com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.lang.NonNull;

public interface OutboxRepository {
    
    List<OutboxEntity> findFailedEvents();
    
    List<OutboxEntity> findEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    List<OutboxEntity> findPendingEvents();
    
    List<OutboxEntity> findEventsForRetry();
    
    OutboxEntity findById(@NonNull UUID id);
    
    void markAsProcessed(UUID eventId);
    
    void incrementRetryCount(UUID eventId, String errorMessage);
    
    void resetForRetry(UUID eventId);
    
    int countPendingEvents();
    
    int countFailedEvents();
    
    void save(@NonNull OutboxEntity outboxEntity);
    
    void saveAll(@NonNull List<OutboxEntity> outboxEntities);
    
    void markAsFailed(UUID eventId, String errorMessage);
}