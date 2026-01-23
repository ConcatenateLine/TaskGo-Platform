package com.taskgo.userservice.application.service;

import com.taskgo.userservice.domain.port.event.UserEventPublisher;
import com.taskgo.userservice.domain.port.repository.OutboxRepository;
import com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class OutboxReplayService {
    private static final Logger log = LoggerFactory.getLogger(OutboxReplayService.class);
    
    private final UserEventPublisher eventPublisher;
    private final OutboxRepository outboxRepository;
    
    public OutboxReplayService(UserEventPublisher eventPublisher, 
                              OutboxRepository outboxRepository) {
        this.eventPublisher = eventPublisher;
        this.outboxRepository = outboxRepository;
    }
    
    @Transactional
    public void replayFailedEvents() {
        log.info("Starting replay of failed outbox events");
        
        List<OutboxEntity> failedEvents = outboxRepository.findFailedEvents();
        
        int replayedCount = 0;
        int failedCount = 0;
        
        for (OutboxEntity event : failedEvents) {
            try {
                replayEvent(event.getId().toString());
                replayedCount++;
            } catch (Exception e) {
                log.error("Failed to replay event: {}", event.getId(), e);
                failedCount++;
            }
        }
        
        log.info("Completed replay of failed events. Successful: {}, Failed: {}", replayedCount, failedCount);
    }
    
    @Transactional
    public void replayEvent(String eventId) {
        log.info("Replaying event: {}", eventId);
        
        UUID eventUuid = Objects.requireNonNull(UUID.fromString(eventId), "Event UUID cannot be null");
        OutboxEntity event = outboxRepository.findById(eventUuid);
        
        if (event == null) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }
        
        try {
            // Publish the event
            eventPublisher.publishRaw(event.getEventType(), event.getEventPayload());
            
            // Mark as processed
            outboxRepository.markAsProcessed(eventUuid);
            
            log.info("Successfully replayed event: {}", eventId);
        } catch (Exception e) {
            // Increment retry count
            outboxRepository.incrementRetryCount(eventUuid, e.getMessage());
            
            log.error("Failed to replay event: {}", eventId, e);
            throw new RuntimeException("Failed to replay event: " + eventId, e);
        }
    }
    
    @Transactional
    public void replayEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Replaying events in date range: {} to {}", startDate, endDate);
        
        List<OutboxEntity> events = outboxRepository.findEventsByDateRange(startDate, endDate);
        
        int replayedCount = 0;
        int failedCount = 0;
        
        for (OutboxEntity event : events) {
            try {
                replayEvent(event.getId().toString());
                replayedCount++;
            } catch (Exception e) {
                log.error("Failed to replay event: {}", event.getId(), e);
                failedCount++;
            }
        }
        
        log.info("Completed replay of events in date range. Successful: {}, Failed: {}", replayedCount, failedCount);
    }
    
    @Transactional(readOnly = true)
    public int getPendingEventCount() {
        return outboxRepository.countPendingEvents();
    }
    
    @Transactional(readOnly = true)
    public int getFailedEventCount() {
        return outboxRepository.countFailedEvents();
    }
    
    @Transactional(readOnly = true)
    public boolean isHealthy() {
        int pendingCount = getPendingEventCount();
        return pendingCount < 1000; // Consider healthy if less than 1000 pending events
    }
}