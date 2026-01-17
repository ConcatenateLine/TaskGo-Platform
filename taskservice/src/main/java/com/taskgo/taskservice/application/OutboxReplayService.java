package com.taskgo.taskservice.application;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OutboxReplayService {

    private static final Logger log = LoggerFactory.getLogger(OutboxReplayService.class);

    private final JpaOutboxRepository outboxRepository;
    private ObjectMapper objectMapper;
    private final TaskCreatedPublisherPort createdPublisher;
    private final TaskUpdatedPublisherPort updatedPublisher;
    private final TaskDeletedPublisherPort deletedPublisher;

    public OutboxReplayService(JpaOutboxRepository outboxRepository, ObjectMapper objectMapper,
            TaskCreatedPublisherPort createdPublisher, TaskUpdatedPublisherPort updatedPublisher,
            TaskDeletedPublisherPort deletedPublisher) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.createdPublisher = createdPublisher;
        this.updatedPublisher = updatedPublisher;
        this.deletedPublisher = deletedPublisher;
    }

    // Test configuration method
    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Transactional
    public int replayFailedEvents() {
        List<OutboxEntity> failedEvents = outboxRepository.findByStatus("FAILED");

        log.info("Replaying {} failed events", failedEvents.size());

        int successCount = 0;
        for (OutboxEntity event : failedEvents) {
            try {
                replaySingleEvent(event);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to replay event {}: {}", event.getId(), e.getMessage(), e);
            }
        }

        log.info("Successfully replayed {} out of {} failed events", successCount, failedEvents.size());
        return successCount;
    }

    @Transactional
    @SuppressWarnings("null")
    public boolean replayEventById(Long eventId) {
        OutboxEntity event = outboxRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        log.info("Replaying event {} with type {}", eventId, event.getEventType());

        try {
            replaySingleEvent(event);
            return true;
        } catch (Exception e) {
            log.error("Failed to replay event {}: {}", eventId, e.getMessage(), e);
            return false;
        }
    }

    @Transactional
    public int replayEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<OutboxEntity> eventsInDateRange = outboxRepository.findAll().stream()
                .filter(event -> event.getCreatedAt().isAfter(startDate) && event.getCreatedAt().isBefore(endDate))
                .filter(event -> "FAILED".equals(event.getStatus()) || "SUCCESS".equals(event.getStatus()))
                .toList();

        log.info("Replaying {} events in date range {} to {}", eventsInDateRange.size(), startDate, endDate);

        int successCount = 0;
        for (OutboxEntity event : eventsInDateRange) {
            try {
                replaySingleEvent(event);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to replay event {}: {}", event.getId(), e.getMessage(), e);
            }
        }

        return successCount;
    }

    @Transactional
    @SuppressWarnings("null")
    public boolean resetRetryCount(Long eventId) {
        OutboxEntity event = outboxRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        log.info("Resetting retry count for event {}", eventId);

        event.setRetryCount(0);
        event.setStatus("PENDING");
        event.setNextRetryAt(null);
        event.setLastRetryAt(null);
        event.setProcessed(false);

        outboxRepository.save(event);

        return true;
    }

    private void replaySingleEvent(OutboxEntity event) throws Exception {
        log.debug("Replaying event: [Type: {}, AggregateId: {}]", event.getEventType(), event.getAggregateId());

        switch (event.getEventType()) {
            case "TASK_CREATED":
                TaskCreatedEvent createdEvent = objectMapper.readValue(event.getPayload(), TaskCreatedEvent.class);
                createdPublisher.publish(createdEvent);
                break;
            case "TASK_UPDATED":
                TaskUpdatedEvent updatedEvent = objectMapper.readValue(event.getPayload(), TaskUpdatedEvent.class);
                updatedPublisher.publish(updatedEvent);
                break;
            case "TASK_DELETED":
                TaskDeletedEvent deletedEvent = objectMapper.readValue(event.getPayload(), TaskDeletedEvent.class);
                deletedPublisher.publish(deletedEvent);
                break;
            default:
                throw new IllegalArgumentException("Unknown event type: " + event.getEventType());
        }

        event.setProcessed(true);
        event.setStatus("SUCCESS");
        event.setRetryCount(0);
        event.setNextRetryAt(null);
        outboxRepository.save(event);

        log.info("Successfully replayed event {}", event.getId());
    }
}
