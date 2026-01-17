package com.taskgo.taskservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskgo.taskservice.domain.event.TaskCreatedEvent;
import com.taskgo.taskservice.domain.port.event.TaskCreatedPublisherPort;
import com.taskgo.taskservice.infrastructure.repository.JpaOutboxRepository;
import com.taskgo.taskservice.infrastructure.repository.entity.OutboxEntity;
import com.taskgo.taskservice.infrastructure.scheduler.OutboxRelay;
import com.taskgo.taskservice.infrastructure.service.OutboxReplayService;
import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxRetryMechanismTest {

    @Mock
    private JpaOutboxRepository outboxRepository;

    private ObjectMapper objectMapper;

    @Mock
    private TaskCreatedPublisherPort createdPublisher;

    @InjectMocks
    private OutboxRelay outboxRelay;

    @InjectMocks
    private OutboxReplayService replayService;

    private OutboxEntity testEvent;

    @BeforeEach
    void setUp() throws Exception {
        objectMapper = new ObjectMapper();

        // Reset retry configuration to defaults for each test
        ReflectionTestUtils.setField(outboxRelay, "retryEnabled", true);
        ReflectionTestUtils.setField(outboxRelay, "maxRetryAttempts", 3);
        ReflectionTestUtils.setField(outboxRelay, "initialDelayMs", 1000L);
        ReflectionTestUtils.setField(outboxRelay, "maxDelayMs", 300000L);
        ReflectionTestUtils.setField(outboxRelay, "backoffMultiplier", 2.0);

        // Manually inject ObjectMapper since @InjectMocks isn't working
        ReflectionTestUtils.setField(outboxRelay, "objectMapper", objectMapper);
        ReflectionTestUtils.setField(replayService, "objectMapper", objectMapper);

        // Create test event
        TaskCreatedEvent domainEvent = new TaskCreatedEvent(new TaskId(1L), "Test Task", new UserId(100L));
        String payload = objectMapper.writeValueAsString(domainEvent);

        testEvent = new OutboxEntity("task-1", "TASK_CREATED", payload);
        testEvent.setId(1L);
    }

    @Test
    void testRetryLogicWithExponentialBackoff() throws Exception {
        // Mock repository to return pending events
        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList(testEvent));
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList());
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(testEvent);

        // Mock publisher to throw exception to trigger retry logic
        doThrow(new RuntimeException("Publisher failure")).when(createdPublisher).publish(any(TaskCreatedEvent.class));

        // Process outbox (first attempt should fail and schedule retry)
        outboxRelay.processOutbox();

        // Verify retry count is incremented and next retry time is set
        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository, times(2)).save(eventCaptor.capture());

        List<OutboxEntity> savedEvents = eventCaptor.getAllValues();
        OutboxEntity finalEvent = savedEvents.get(1); // Get the final state after failure

        assertEquals("FAILED", finalEvent.getStatus());
        assertEquals(1, finalEvent.getRetryCount());
        assertNotNull(finalEvent.getNextRetryAt());
        assertNotNull(finalEvent.getLastRetryAt());

        // Verify exponential backoff calculation (1 second for first retry)
        LocalDateTime expectedNextRetry = LocalDateTime.now().plusSeconds(1);
        assertTrue(finalEvent.getNextRetryAt().isAfter(expectedNextRetry.minusSeconds(1)));
        assertTrue(finalEvent.getNextRetryAt().isBefore(expectedNextRetry.plusSeconds(1)));
    }

    @Test
    void testMaxRetryAttemptsExceeded() throws Exception {
        // Create event that has already been retried max attempts
        testEvent.setRetryCount(3);
        testEvent.setStatus("FAILED");

        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList());
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(testEvent));
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(testEvent);

        // Mock publisher to continue failing
        doThrow(new RuntimeException("Publisher failure")).when(createdPublisher).publish(any(TaskCreatedEvent.class));

        // Process outbox (should exceed max attempts)
        outboxRelay.processOutbox();

        // Verify event remains failed with max retry count
        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository, times(2)).save(eventCaptor.capture());

        List<OutboxEntity> savedEvents = eventCaptor.getAllValues();
        OutboxEntity finalEvent = savedEvents.get(1); // Get the final state after failure

        assertEquals("FAILED", finalEvent.getStatus());
        assertEquals(4, finalEvent.getRetryCount()); // Incremented from 3 to 4
        assertNull(finalEvent.getNextRetryAt()); // No next retry scheduled
    }

    @Test
    void testSuccessfulEventProcessing() throws Exception {
        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList(testEvent));
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList());
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(testEvent);

        // Process outbox successfully
        outboxRelay.processOutbox();

        // Verify event is marked as success
        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository, times(2)).save(eventCaptor.capture());

        List<OutboxEntity> savedEvents = eventCaptor.getAllValues();
        OutboxEntity finalEvent = savedEvents.get(1); // Get final SUCCESS state

        assertEquals("SUCCESS", finalEvent.getStatus());
        assertTrue(finalEvent.isProcessed());
        assertEquals(0, finalEvent.getRetryCount());

        // Verify publisher was called
        verify(createdPublisher).publish(any(TaskCreatedEvent.class));
    }

    @Test
    void testReplayFailedEvents() throws Exception {
        // Create failed events
        OutboxEntity failedEvent1 = createFailedEvent(1L);
        OutboxEntity failedEvent2 = createFailedEvent(2L);

        when(outboxRepository.findByStatus("FAILED")).thenReturn(Arrays.asList(failedEvent1, failedEvent2));
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(testEvent);

        // Mock publisher to succeed for replay
        doNothing().when(createdPublisher).publish(any(TaskCreatedEvent.class));

        // Replay failed events
        int successCount = replayService.replayFailedEvents();

        // Verify both events were replayed
        assertEquals(2, successCount);
        verify(createdPublisher, times(2)).publish(any(TaskCreatedEvent.class));
        verify(outboxRepository, times(2)).save(any(OutboxEntity.class));
    }

    @Test
    void testReplaySingleEvent() throws Exception {
        OutboxEntity failedEvent = createFailedEvent(1L);

        when(outboxRepository.findById(1L)).thenReturn(Optional.of(failedEvent));
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(testEvent);

        // Mock publisher to succeed for replay
        doNothing().when(createdPublisher).publish(any(TaskCreatedEvent.class));

        // Replay single event
        boolean success = replayService.replayEventById(1L);

        // Verify event was replayed
        assertTrue(success);
        verify(createdPublisher).publish(any(TaskCreatedEvent.class));
        verify(outboxRepository).save(any(OutboxEntity.class));
    }

    @Test
    void testResetRetryCount() throws Exception {
        OutboxEntity failedEvent = createFailedEvent(1L);
        failedEvent.setRetryCount(2);
        failedEvent.setNextRetryAt(LocalDateTime.now().plusHours(1));

        when(outboxRepository.findById(1L)).thenReturn(Optional.of(failedEvent));
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(testEvent);

        // Reset retry count
        boolean success = replayService.resetRetryCount(1L);

        // Verify retry count was reset
        assertTrue(success);
        verify(outboxRepository).save(any(OutboxEntity.class));

        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository).save(eventCaptor.capture());

        OutboxEntity resetEvent = eventCaptor.getValue();
        assertEquals(0, resetEvent.getRetryCount());
        assertEquals("PENDING", resetEvent.getStatus());
        assertNull(resetEvent.getNextRetryAt());
        assertNull(resetEvent.getLastRetryAt());
        assertFalse(resetEvent.isProcessed());
    }

    @Test
    void testRetryDisabled() throws Exception {
        // Disable retry
        ReflectionTestUtils.setField(outboxRelay, "retryEnabled", false);

        // Create fresh test event to avoid state contamination
        OutboxEntity freshEvent = new OutboxEntity("task-1", "TASK_CREATED", testEvent.getPayload());
        freshEvent.setId(1L);

        // Create separate object for save return to avoid reference conflicts
        OutboxEntity savedEvent = new OutboxEntity("task-1", "TASK_CREATED", testEvent.getPayload());
        savedEvent.setId(1L);

        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList(freshEvent));
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList());
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(savedEvent);

        // Mock publisher to fail
        doThrow(new RuntimeException("Publisher failure")).when(createdPublisher).publish(any(TaskCreatedEvent.class));

        // Process outbox with retry disabled
        outboxRelay.processOutbox();

        // Verify event is marked as failed but no retry scheduling
        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository, times(2)).save(eventCaptor.capture());

        List<OutboxEntity> savedEvents = eventCaptor.getAllValues();
        OutboxEntity failedEvent = savedEvents.get(1); // Get final state after failure

        assertEquals("FAILED", failedEvent.getStatus());
        assertEquals(0, failedEvent.getRetryCount()); // Retry count not incremented when retry disabled
        assertNull(failedEvent.getNextRetryAt()); // No retry scheduled
    }

    @Test
    void testExponentialBackoffCalculation() {
        // Test exponential backoff calculation through reflection
        long delay1 = (Long) ReflectionTestUtils.invokeMethod(outboxRelay, "calculateNextRetryDelay", 1);
        long delay2 = (Long) ReflectionTestUtils.invokeMethod(outboxRelay, "calculateNextRetryDelay", 2);
        long delay3 = (Long) ReflectionTestUtils.invokeMethod(outboxRelay, "calculateNextRetryDelay", 3);

        // Verify exponential growth (1s, 2s, 4s)
        assertEquals(1000, delay1);
        assertEquals(2000, delay2);
        assertEquals(4000, delay3);

        // Test max delay cap
        long largeDelay = (Long) ReflectionTestUtils.invokeMethod(outboxRelay, "calculateNextRetryDelay", 20);
        assertEquals(300000, largeDelay); // Should be capped at max delay
    }

    private OutboxEntity createFailedEvent(Long id) throws Exception {
        TaskCreatedEvent domainEvent = new TaskCreatedEvent(new TaskId(id), "Test Task", new UserId(100L));
        String payload = objectMapper.writeValueAsString(domainEvent);

        OutboxEntity event = new OutboxEntity("task-" + id, "TASK_CREATED", payload);
        event.setId(id);
        event.setStatus("FAILED");
        event.setRetryCount(1);
        event.setLastRetryAt(LocalDateTime.now().minusMinutes(5));

        return event;
    }

    @Test
    void testNoEventsToProcess() {
        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList());
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList());

        // Process outbox with no events
        outboxRelay.processOutbox();

        // Verify no save operations
        verify(outboxRepository, never()).save(any(OutboxEntity.class));
    }
}
