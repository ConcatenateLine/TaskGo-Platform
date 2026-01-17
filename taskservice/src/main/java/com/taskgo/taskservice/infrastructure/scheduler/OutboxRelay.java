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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private final JpaOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final TaskCreatedPublisherPort createdPublisher;
    private final TaskUpdatedPublisherPort updatedPublisher;
    private final TaskDeletedPublisherPort deletedPublisher;

    public OutboxRelay(JpaOutboxRepository outboxRepository, ObjectMapper objectMapper,
            TaskCreatedPublisherPort createdPublisher, TaskUpdatedPublisherPort updatedPublisher,
            TaskDeletedPublisherPort deletedPublisher) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.createdPublisher = createdPublisher;
        this.updatedPublisher = updatedPublisher;
        this.deletedPublisher = deletedPublisher;
    }

    @Scheduled(fixedDelayString = "${outbox.relay.fixed-delay:5000}")
    @Transactional
    public void processOutbox() {
        List<OutboxEntity> unprocessedEvents = outboxRepository.findByProcessedFalse();

        if (unprocessedEvents.isEmpty()) {
            return;
        }

        log.info("Processing {} outbox events", unprocessedEvents.size());

        for (OutboxEntity event : unprocessedEvents) {
            try {
                relayEvent(event);
                event.setProcessed(true);
                outboxRepository.save(event);
            } catch (Exception e) {
                log.error("Failed to relay event {}: {}", event.getId(), e.getMessage());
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
}
