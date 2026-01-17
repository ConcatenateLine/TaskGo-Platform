package com.taskgo.taskservice.infrastructure.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskgo.taskservice.domain.event.TaskCreatedEvent;
import com.taskgo.taskservice.domain.event.TaskUpdatedEvent;
import com.taskgo.taskservice.domain.event.TaskDeletedEvent;
import com.taskgo.taskservice.domain.port.event.TaskCreatedPublisherPort;
import com.taskgo.taskservice.domain.port.event.TaskUpdatedPublisherPort;
import com.taskgo.taskservice.domain.port.event.TaskDeletedPublisherPort;
import com.taskgo.taskservice.infrastructure.repository.JpaOutboxRepository;
import com.taskgo.taskservice.infrastructure.repository.entity.OutboxEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private final JpaOutboxRepository outboxRepository;
    private ObjectMapper objectMapper;
    private final TaskCreatedPublisherPort createdPublisher;
    private final TaskUpdatedPublisherPort updatedPublisher;
    private final TaskDeletedPublisherPort deletedPublisher;

    @Value("${outbox.retry.enabled:true}")
    private boolean retryEnabled;

    @Value("${outbox.retry.max-attempts:3}")
    private int maxRetryAttempts;

    @Value("${outbox.retry.initial-delay:1000}")
    private long initialDelayMs;

    @Value("${outbox.retry.max-delay:300000}")
    private long maxDelayMs;

    @Value("${outbox.retry.backoff-multiplier:2.0}")
    private double backoffMultiplier;

    public OutboxRelay(JpaOutboxRepository outboxRepository, ObjectMapper objectMapper,
            TaskCreatedPublisherPort createdPublisher, TaskUpdatedPublisherPort updatedPublisher,
            TaskDeletedPublisherPort deletedPublisher) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.createdPublisher = createdPublisher;
        this.updatedPublisher = updatedPublisher;
        this.deletedPublisher = deletedPublisher;
    }

    // Test configuration methods
    public void setRetryConfiguration(boolean retryEnabled, int maxRetryAttempts,
            long initialDelayMs, long maxDelayMs, double backoffMultiplier) {
        this.retryEnabled = retryEnabled;
        this.maxRetryAttempts = maxRetryAttempts;
        this.initialDelayMs = initialDelayMs;
        this.maxDelayMs = maxDelayMs;
        this.backoffMultiplier = backoffMultiplier;
    }

    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // Test helper method to expose private calculateNextRetryDelay for testing
    public long calculateNextRetryDelayForTesting(int retryCount) {
        return calculateNextRetryDelay(retryCount);
    }

    @Scheduled(fixedDelayString = "${outbox.relay.fixed-delay:5000}")
    @Transactional
    public void processOutbox() {
        // Process pending events
        List<OutboxEntity> pendingEvents = outboxRepository.findByStatus("PENDING");

        // Process retryable events
        List<OutboxEntity> retryableEvents = outboxRepository.findByStatusAndNextRetryAtBefore("FAILED",
                LocalDateTime.now());

        List<OutboxEntity> eventsToProcess = new java.util.ArrayList<>();
        eventsToProcess.addAll(pendingEvents);
        eventsToProcess.addAll(retryableEvents);

        if (eventsToProcess.isEmpty()) {
            return;
        }

        log.info("Processing {} outbox events ({} pending, {} retryable)",
                eventsToProcess.size(), pendingEvents.size(), retryableEvents.size());

        for (OutboxEntity event : eventsToProcess) {
            try {
                event.setStatus("PROCESSING");
                outboxRepository.save(event);

                relayEvent(event);

                event.setProcessed(true);
                event.setStatus("SUCCESS");
                outboxRepository.save(event);

            } catch (Exception e) {
                handleEventFailure(event, e);
            }
        }
    }

    private void relayEvent(OutboxEntity event) throws Exception {
        log.debug("Relaying event: [Type: {}, AggregateId: {}]", event.getEventType(), event.getAggregateId());

        if ("TASK_CREATED".equals(event.getEventType())) {
            TaskCreatedEvent domainEvent = objectMapper.readValue(event.getPayload(), TaskCreatedEvent.class);
            createdPublisher.publish(domainEvent);
        } else if ("TASK_UPDATED".equals(event.getEventType())) {
            TaskUpdatedEvent domainEvent = objectMapper.readValue(event.getPayload(), TaskUpdatedEvent.class);
            updatedPublisher.publish(domainEvent);
        } else if ("TASK_DELETED".equals(event.getEventType())) {
            TaskDeletedEvent domainEvent = objectMapper.readValue(event.getPayload(), TaskDeletedEvent.class);
            deletedPublisher.publish(domainEvent);
        } else {
            log.warn("Unknown event type: {}", event.getEventType());
        }
    }

    private void handleEventFailure(OutboxEntity event, Exception e) {
        log.error("Failed to relay event {}: {}", event.getId(), e.getMessage(), e);

        if (!retryEnabled) {
            event.setStatus("FAILED");
            outboxRepository.save(event);
            return;
        }

        int newRetryCount = event.getRetryCount() + 1;
        event.setRetryCount(newRetryCount);
        event.setLastRetryAt(LocalDateTime.now());

        if (newRetryCount >= maxRetryAttempts) {
            event.setStatus("FAILED");
            log.warn("Event {} exceeded max retry attempts ({}), marking as permanently failed",
                    event.getId(), maxRetryAttempts);
        } else {
            long nextDelayMs = calculateNextRetryDelay(newRetryCount);
            LocalDateTime nextRetryAt = LocalDateTime.now().plusNanos(nextDelayMs * 1_000_000);
            event.setNextRetryAt(nextRetryAt);
            event.setStatus("FAILED");
            log.info("Event {} scheduled for retry #{} at {}", event.getId(), newRetryCount, nextRetryAt);
        }

        outboxRepository.save(event);
    }

    private long calculateNextRetryDelay(int retryCount) {
        long delay = (long) (initialDelayMs * Math.pow(backoffMultiplier, retryCount - 1));
        return Math.min(delay, maxDelayMs);
    }
}
