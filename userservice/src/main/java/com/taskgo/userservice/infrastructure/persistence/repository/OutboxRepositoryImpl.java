package com.taskgo.userservice.infrastructure.persistence.repository;

import com.taskgo.userservice.domain.port.repository.OutboxRepository;
import com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public class OutboxRepositoryImpl implements OutboxRepository {
    
    private final OutboxJpaRepository outboxJpaRepository;
    
    public OutboxRepositoryImpl(OutboxJpaRepository outboxJpaRepository) {
        this.outboxJpaRepository = outboxJpaRepository;
    }
    
    @Override
    public List<OutboxEntity> findFailedEvents() {
        return outboxJpaRepository.findFailedEvents();
    }
    
    @Override
    public List<OutboxEntity> findEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return outboxJpaRepository.findEventsByDateRange(startDate, endDate);
    }
    
    @Override
    public List<OutboxEntity> findPendingEvents() {
        return outboxJpaRepository.findPendingEvents();
    }
    
    @Override
    public List<OutboxEntity> findEventsForRetry() {
        return outboxJpaRepository.findEventsForRetry(LocalDateTime.now());
    }
    
    @Override
    public OutboxEntity findById(@NonNull UUID id) {
        return outboxJpaRepository.findById(id).orElse(null);
    }
    
    @Override
    public void markAsProcessed(UUID eventId) {
        outboxJpaRepository.markAsProcessed(eventId, LocalDateTime.now());
    }
    
    @Override
    public void incrementRetryCount(UUID eventId, String errorMessage) {
        // Calculate next retry time with exponential backoff
        LocalDateTime nextRetryAt = LocalDateTime.now().plusMinutes(5); // Simple implementation
        outboxJpaRepository.incrementRetryCount(eventId, errorMessage, nextRetryAt);
    }
    
    @Override
    public void resetForRetry(UUID eventId) {
        outboxJpaRepository.resetForRetry(eventId);
    }
    
    @Override
    public int countPendingEvents() {
        return outboxJpaRepository.countPendingEvents();
    }
    
    @Override
    public int countFailedEvents() {
        return outboxJpaRepository.countFailedEvents();
    }
    
    @Override
    public void save(@NonNull OutboxEntity outboxEntity) {
        outboxJpaRepository.save(outboxEntity);
    }
    
    @Override
    public void saveAll(@NonNull List<OutboxEntity> outboxEntities) {
        outboxJpaRepository.saveAll(outboxEntities);
    }
    
    @Override
    public void markAsFailed(UUID eventId, String errorMessage) {
        outboxJpaRepository.markAsFailed(eventId, errorMessage, LocalDateTime.now());
    }
}