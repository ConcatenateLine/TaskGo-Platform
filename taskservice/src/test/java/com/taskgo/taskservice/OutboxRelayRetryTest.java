package com.taskgo.taskservice;

import com.taskgo.taskservice.infrastructure.repository.JpaOutboxRepository;
import com.taskgo.taskservice.infrastructure.repository.entity.OutboxEntity;
import com.taskgo.taskservice.infrastructure.scheduler.OutboxRelay;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskgo.taskservice.domain.port.event.TaskCreatedPublisherPort;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxRelayRetryTest {

    @Mock
    private JpaOutboxRepository outboxRepository;
    
    @Mock
    private TaskCreatedPublisherPort createdPublisher;

    @InjectMocks
    private OutboxRelay outboxRelay;

    private OutboxEntity testEvent;

    @BeforeEach
    void setUp() {
        // Reset retry configuration to defaults for each test
        ReflectionTestUtils.setField(outboxRelay, "retryEnabled", true);
        ReflectionTestUtils.setField(outboxRelay, "maxRetryAttempts", 3);
        ReflectionTestUtils.setField(outboxRelay, "initialDelayMs", 1000L);
        ReflectionTestUtils.setField(outboxRelay, "maxDelayMs", 300000L);
        ReflectionTestUtils.setField(outboxRelay, "backoffMultiplier", 2.0);
        
        // Manually inject ObjectMapper since @InjectMocks isn't working
        ReflectionTestUtils.setField(outboxRelay, "objectMapper", new ObjectMapper());

        // Create test event with minimal payload
        testEvent = new OutboxEntity("task-1", "TASK_CREATED", "{\"taskId\":1,\"title\":\"Test\",\"userId\":100}");
        testEvent.setId(1L);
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

    @Test
    void testRetryLogicWithExponentialBackoff() throws Exception {
        // Create fresh test event to avoid state contamination
        OutboxEntity freshEvent = new OutboxEntity("task-1", "TASK_CREATED", "{\"taskId\":1,\"title\":\"Test\",\"userId\":100}");
        freshEvent.setId(1L);
        
        // Mock repository to return pending events
        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList(freshEvent));
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList());
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(testEvent);
        
        // Mock publisher to throw exception to trigger retry logic
        doThrow(new RuntimeException("Publisher failure")).when(createdPublisher).publish(any());

        // Process outbox (first attempt should fail and schedule retry)
        outboxRelay.processOutbox();

        // Verify retry count is incremented and next retry time is set
        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository, times(2)).save(eventCaptor.capture());
        
        List<OutboxEntity> savedEvents = eventCaptor.getAllValues();
        OutboxEntity finalEvent = savedEvents.get(1); // Get final state after failure
        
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
        // Create fresh event that has already been retried max attempts
        OutboxEntity freshEvent = new OutboxEntity("task-1", "TASK_CREATED", "{\"taskId\":1,\"title\":\"Test\",\"userId\":100}");
        freshEvent.setId(1L);
        freshEvent.setRetryCount(3);
        freshEvent.setStatus("FAILED");
        
        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList());
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(freshEvent));
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(testEvent);
        
        // Mock publisher to continue failing
        doThrow(new RuntimeException("Publisher failure")).when(createdPublisher).publish(any());

        // Process outbox (should exceed max attempts)
        outboxRelay.processOutbox();

        // Verify event remains failed with max retry count
        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository, times(2)).save(eventCaptor.capture());
        
        List<OutboxEntity> savedEvents = eventCaptor.getAllValues();
        OutboxEntity finalEvent = savedEvents.get(1); // Get final state after failure
        
        assertEquals("FAILED", finalEvent.getStatus());
        assertEquals(4, finalEvent.getRetryCount()); // Incremented from 3 to 4
        assertNull(finalEvent.getNextRetryAt()); // No next retry scheduled
    }

    @Test
    void testSuccessfulEventProcessing() throws Exception {
        // Create fresh test event to avoid state contamination
        OutboxEntity freshEvent = new OutboxEntity("task-1", "TASK_CREATED", "{\"taskId\":1,\"title\":\"Test\",\"userId\":100}");
        freshEvent.setId(1L);
        
        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList(freshEvent));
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
        verify(createdPublisher).publish(any());
    }

    @Test
    void testRetryDisabled() throws Exception {
        // Disable retry
        ReflectionTestUtils.setField(outboxRelay, "retryEnabled", false);
        
        // Create fresh test event to avoid state contamination
        OutboxEntity freshEvent = new OutboxEntity("task-1", "TASK_CREATED", "{\"taskId\":1,\"title\":\"Test\",\"userId\":100}");
        freshEvent.setId(1L);
        
        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList(freshEvent));
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList());
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(freshEvent);
        
        // Mock publisher to fail
        doThrow(new RuntimeException("Publisher failure")).when(createdPublisher).publish(any());

        // Process outbox with retry disabled
        outboxRelay.processOutbox();

        // Verify event is marked as failed but no retry scheduling
        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository, times(2)).save(eventCaptor.capture());
        
        List<OutboxEntity> savedEvents = eventCaptor.getAllValues();
        OutboxEntity finalEvent = savedEvents.get(1); // Get final state after failure
        
        assertEquals("FAILED", finalEvent.getStatus());
        assertEquals(0, finalEvent.getRetryCount()); // Retry count not incremented when retry disabled
        assertNull(finalEvent.getNextRetryAt()); // No retry scheduled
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

    @Test
    void testRetryableEventsProcessing() throws Exception {
        // Create retryable event
        OutboxEntity retryableEvent = new OutboxEntity("task-2", "TASK_CREATED", "{\"taskId\":2,\"title\":\"Test2\",\"userId\":200}");
        retryableEvent.setId(2L);
        retryableEvent.setStatus("FAILED");
        retryableEvent.setRetryCount(1); // Start with retry count of 1
        retryableEvent.setNextRetryAt(LocalDateTime.now().minusMinutes(1)); // Should be retryable

        // Create separate object for save return to avoid reference conflicts
        OutboxEntity savedEvent = new OutboxEntity("task-2", "TASK_CREATED", "{\"taskId\":2,\"title\":\"Test2\",\"userId\":200}");
        savedEvent.setId(2L);
        
        when(outboxRepository.findByStatus("PENDING")).thenReturn(Arrays.asList());
        when(outboxRepository.findByStatusAndNextRetryAtBefore(eq("FAILED"), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(retryableEvent));
        when(outboxRepository.save(any(OutboxEntity.class))).thenReturn(savedEvent);
        
        // Mock publisher to fail to trigger retry logic
        doThrow(new RuntimeException("Publisher failure")).when(createdPublisher).publish(any());

        // Process outbox with retryable events
        outboxRelay.processOutbox();

        // Verify retryable event was processed and scheduled for retry
        ArgumentCaptor<OutboxEntity> eventCaptor = ArgumentCaptor.forClass(OutboxEntity.class);
        verify(outboxRepository, times(2)).save(eventCaptor.capture());
        
        List<OutboxEntity> savedEvents = eventCaptor.getAllValues();
        OutboxEntity finalEvent = savedEvents.get(1); // Get final state after failure
        
        assertEquals("FAILED", finalEvent.getStatus());
        assertEquals(2, finalEvent.getRetryCount()); // Incremented from 1 to 2
        assertNotNull(finalEvent.getNextRetryAt());
        assertTrue(finalEvent.getNextRetryAt().isAfter(LocalDateTime.now()));
    }
}
