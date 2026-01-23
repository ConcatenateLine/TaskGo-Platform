package com.taskgo.userservice.infrastructure.scheduler;

import com.taskgo.userservice.domain.event.DomainEvent;
import com.taskgo.userservice.infrastructure.messaging.publisher.RabbitMQEventPublisher;
import com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity;
import com.taskgo.userservice.domain.port.repository.OutboxRepository;
import com.taskgo.userservice.infrastructure.serializer.EventDeserializer;
import com.taskgo.userservice.infrastructure.alerting.FailedEventAlertService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxRelayScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(OutboxRelayScheduler.class);
    
    private final OutboxRepository outboxRepository;
    private final RabbitMQEventPublisher eventPublisher;
    private final EventDeserializer eventDeserializer;
    private final FailedEventAlertService alertService;
    
    public OutboxRelayScheduler(OutboxRepository outboxRepository, 
                              RabbitMQEventPublisher eventPublisher,
                              EventDeserializer eventDeserializer,
                              FailedEventAlertService alertService) {
        this.outboxRepository = outboxRepository;
        this.eventPublisher = eventPublisher;
        this.eventDeserializer = eventDeserializer;
        this.alertService = alertService;
    }
    
    @Scheduled(fixedDelay = 5000) // Process every 5 seconds
    @Transactional
    @CircuitBreaker(name = "outboxRelay", fallbackMethod = "processPendingEventsFallback")
    @Retry(name = "outboxRelay")
    public void processPendingEvents() {
        try {
            List<OutboxEntity> pendingEvents = outboxRepository.findPendingEvents();
            
            if (pendingEvents.isEmpty()) {
                return;
            }
            
            logger.info("Processing {} pending outbox events", pendingEvents.size());
            
            for (OutboxEntity outboxEvent : pendingEvents) {
                try {
                    // Deserialize the domain event
                    DomainEvent domainEvent = deserializeEvent(outboxEvent);
                    
                    // Determine routing key based on event type
                    String routingKey = getRoutingKeyForEventType(outboxEvent.getEventType());
                    
                    // Publish the event
                    eventPublisher.publishEvent("user-exchange", routingKey, domainEvent);
                    
                    // Mark as processed
                    outboxRepository.markAsProcessed(outboxEvent.getId());
                    
                    logger.debug("Successfully processed outbox event: {}", outboxEvent.getId());
                    
                } catch (Exception e) {
                    logger.error("Failed to process outbox event: {}", outboxEvent.getId(), e);
                    
                    // Increment retry count and update error message
                    outboxRepository.incrementRetryCount(outboxEvent.getId(), e.getMessage());
                    
                    // Check if max retries exceeded
                    if (outboxEvent.getRetryCount() >= outboxEvent.getMaxRetries()) {
                        logger.warn("Max retries exceeded for outbox event: {}", outboxEvent.getId());
                        
                        // Send alert about failed event
                        alertService.alertFailedEvent(
                            outboxEvent.getId().toString(),
                            outboxEvent.getEventType(),
                            e.getMessage(),
                            outboxEvent.getRetryCount()
                        );
                        
                        // Try to publish to dead letter queue
                        try {
                            eventPublisher.publishToDeadLetterQueue(
                                outboxEvent.getEventType(),
                                outboxEvent.getEventPayload(),
                                e.getMessage()
                            );
                            logger.info("Event {} published to dead letter queue", outboxEvent.getId());
                        } catch (Exception dlqException) {
                            logger.error("Failed to publish event {} to dead letter queue", outboxEvent.getId(), dlqException);
                            alertService.alertDeadLetterQueueFailure(
                                outboxEvent.getEventType(),
                                dlqException.getMessage()
                            );
                        }
                        
                        // Mark as failed in database
                        outboxRepository.markAsFailed(outboxEvent.getId(), e.getMessage());
                    }
                }
            }
            
        } catch (Exception e) {
            logger.error("Error in outbox relay scheduler", e);
            throw new RuntimeException("Outbox relay processing failed", e);
        }
    }
    
    @Scheduled(fixedDelay = 60000) // Check for retry events every minute
    @Transactional
    public void processRetryEvents() {
        try {
            List<OutboxEntity> retryEvents = outboxRepository.findEventsForRetry();
            
            if (retryEvents.isEmpty()) {
                return;
            }
            
            logger.info("Processing {} retry outbox events", retryEvents.size());
            
            for (OutboxEntity outboxEvent : retryEvents) {
                if (outboxEvent.getNextRetryAt() != null && outboxEvent.getNextRetryAt().isBefore(LocalDateTime.now())) {
                    try {
                        // Reset retry count and status for retry
                        outboxRepository.resetForRetry(outboxEvent.getId());
                        logger.debug("Reset outbox event for retry: {}", outboxEvent.getId());
                        
                    } catch (Exception e) {
                        logger.error("Failed to reset outbox event for retry: {}", outboxEvent.getId(), e);
                    }
                }
            }
            
        } catch (Exception e) {
            logger.error("Error in retry scheduler", e);
        }
    }
    
    private DomainEvent deserializeEvent(OutboxEntity outboxEvent) {
        try {
            return eventDeserializer.deserialize(outboxEvent.getEventType(), outboxEvent.getEventPayload());
        } catch (Exception e) {
            logger.error("Failed to deserialize event: {}", outboxEvent.getId(), e);
            throw new RuntimeException("Event deserialization failed", e);
        }
    }
    
    private String getRoutingKeyForEventType(String eventType) {
        return switch (eventType) {
            case "UserCreatedEvent" -> "user.created";
            case "UserUpdatedEvent" -> "user.updated";
            case "UserDeletedEvent" -> "user.deleted";
            case "UserAuthenticatedEvent" -> "user.authenticated";
            case "PasswordChangedEvent" -> "password.changed";
            case "UserStatusChangedEvent" -> "user.status.changed";
            default -> throw new IllegalArgumentException("Unknown event type: " + eventType);
        };
    }
    
    // Fallback method for circuit breaker
    public void processPendingEventsFallback(Exception ex) {
        logger.error("Circuit breaker activated - outbox relay processing temporarily unavailable", ex);
        // Events will remain in PENDING status and be retried later
    }
}