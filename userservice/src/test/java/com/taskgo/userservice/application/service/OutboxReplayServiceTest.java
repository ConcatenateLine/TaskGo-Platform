package com.taskgo.userservice.application.service;

import com.taskgo.userservice.domain.port.event.UserEventPublisher;
import com.taskgo.userservice.domain.port.repository.OutboxRepository;
import com.taskgo.userservice.infrastructure.persistence.entity.OutboxEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxReplayServiceTest {

    @Mock
    private UserEventPublisher eventPublisher;
    
    @Mock
    private OutboxRepository outboxRepository;
    
    private OutboxReplayService outboxReplayService;
    
    @BeforeEach
    void setUp() {
        outboxReplayService = new OutboxReplayService(eventPublisher, outboxRepository);
    }
    
    @Test
    @DisplayName("Should replay failed events successfully")
    void shouldReplayFailedEventsSuccessfully() {
        // Given
        OutboxEntity event1 = createMockOutboxEntity(UUID.randomUUID(), "UserCreatedEvent");
        OutboxEntity event2 = createMockOutboxEntity(UUID.randomUUID(), "UserUpdatedEvent");
        
        List<OutboxEntity> failedEvents = List.of(event1, event2);
        when(outboxRepository.findFailedEvents()).thenReturn(failedEvents);
        
        // When
        outboxReplayService.replayFailedEvents();
        
        // Then
        verify(eventPublisher, times(2)).publishRaw(anyString(), anyString());
        verify(outboxRepository, times(2)).markAsProcessed(any(UUID.class));
    }
    
    @Test
    @DisplayName("Should replay single event successfully")
    @SuppressWarnings("null")
    void shouldReplaySingleEventSuccessfully() {
        // Given
        UUID eventId = UUID.randomUUID();
        OutboxEntity event = createMockOutboxEntity(eventId, "UserCreatedEvent");
        
        when(outboxRepository.findById(eventId)).thenReturn(event);
        
        // When
        outboxReplayService.replayEvent(eventId.toString());
        
        // Then
        ArgumentCaptor<String> eventTypeCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(eventPublisher).publishRaw(eventTypeCaptor.capture(), payloadCaptor.capture());
        verify(outboxRepository).markAsProcessed(eventId);
        
        assertThat(eventTypeCaptor.getValue()).isEqualTo("UserCreatedEvent");
        assertThat(payloadCaptor.getValue()).isEqualTo("{\"test\": \"payload\"}");
    }
    
    @Test
    @DisplayName("Should handle event not found")
    @SuppressWarnings("null")
    void shouldHandleEventNotFound() {
        // Given
        UUID eventId = UUID.randomUUID();
        when(outboxRepository.findById(eventId)).thenReturn(null);
        
        // When & Then
        assertThatThrownBy(() -> outboxReplayService.replayEvent(eventId.toString()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Event not found: " + eventId);
    }
    
    @Test
    @DisplayName("Should handle publishing failure")
    @SuppressWarnings("null")
    void shouldHandlePublishingFailure() {
        // Given
        UUID eventId = UUID.randomUUID();
        OutboxEntity event = createMockOutboxEntity(eventId, "UserCreatedEvent");
        
        when(outboxRepository.findById(eventId)).thenReturn(event);
        doThrow(new RuntimeException("Publishing failed"))
            .when(eventPublisher).publishRaw(anyString(), anyString());
        
        // When & Then
        assertThatThrownBy(() -> outboxReplayService.replayEvent(eventId.toString()))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Failed to replay event: " + eventId);
        
        verify(outboxRepository).incrementRetryCount(eventId, "Publishing failed");
        verify(outboxRepository, never()).markAsProcessed(eventId);
    }
    
    @Test
    @DisplayName("Should replay events by date range")
    @SuppressWarnings("null")
    void shouldReplayEventsByDateRange() {
        // Given
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now();
        
        OutboxEntity event1 = createMockOutboxEntity(UUID.randomUUID(), "UserCreatedEvent");
        OutboxEntity event2 = createMockOutboxEntity(UUID.randomUUID(), "UserUpdatedEvent");
        
        List<OutboxEntity> events = List.of(event1, event2);
        when(outboxRepository.findEventsByDateRange(startDate, endDate)).thenReturn(events);
        when(outboxRepository.findById(any())).thenReturn(event1, event2);
        
        // When
        outboxReplayService.replayEventsByDateRange(startDate, endDate);
        
        // Then
        verify(eventPublisher, times(2)).publishRaw(anyString(), anyString());
        verify(outboxRepository, times(2)).markAsProcessed(any(UUID.class));
    }
    
    @Test
    @DisplayName("Should get pending event count")
    void shouldGetPendingEventCount() {
        // Given
        when(outboxRepository.countPendingEvents()).thenReturn(150);
        
        // When
        int count = outboxReplayService.getPendingEventCount();
        
        // Then
        assertThat(count).isEqualTo(150);
        verify(outboxRepository).countPendingEvents();
    }
    
    @Test
    @DisplayName("Should check service health")
    void shouldCheckServiceHealth() {
        // Given
        when(outboxRepository.countPendingEvents()).thenReturn(500);
        
        // When
        boolean healthy = outboxReplayService.isHealthy();
        
        // Then
        assertThat(healthy).isTrue();
        verify(outboxRepository).countPendingEvents();
    }
    
    @Test
    @DisplayName("Should be unhealthy when too many pending events")
    void shouldBeUnhealthyWhenTooManyPendingEvents() {
        // Given
        when(outboxRepository.countPendingEvents()).thenReturn(1500);
        
        // When
        boolean healthy = outboxReplayService.isHealthy();
        
        // Then
        assertThat(healthy).isFalse();
        verify(outboxRepository).countPendingEvents();
    }
    
    private OutboxEntity createMockOutboxEntity(UUID id, String eventType) {
        OutboxEntity entity = mock(OutboxEntity.class);
        when(entity.getId()).thenReturn(id);
        when(entity.getEventType()).thenReturn(eventType);
        when(entity.getEventPayload()).thenReturn("{\"test\": \"payload\"}");
        return entity;
    }
}