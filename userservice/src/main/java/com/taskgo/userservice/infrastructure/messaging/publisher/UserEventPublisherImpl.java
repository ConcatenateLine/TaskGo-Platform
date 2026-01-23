package com.taskgo.userservice.infrastructure.messaging.publisher;

import com.taskgo.userservice.domain.event.*;
import com.taskgo.userservice.domain.port.event.UserEventPublisher;
import com.taskgo.userservice.infrastructure.messaging.configuration.RabbitMQConfiguration;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisherImpl implements UserEventPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(UserEventPublisherImpl.class);
    
    private final RabbitMQEventPublisher eventPublisher;
    
    public UserEventPublisherImpl(RabbitMQEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }
    
    @Override
    @CircuitBreaker(name = "userEventPublisher", fallbackMethod = "publishUserCreatedEventFallback")
    @Retry(name = "userEventPublisher")
    public void publishUserCreated(UserCreatedEvent event) {
        logger.info("Publishing UserCreatedEvent for user: {}", event.getUserId());
        eventPublisher.publishEvent(
            RabbitMQConfiguration.USER_EXCHANGE,
            RabbitMQConfiguration.USER_CREATED_ROUTING_KEY,
            event
        );
    }
    
    @Override
    @CircuitBreaker(name = "userEventPublisher", fallbackMethod = "publishUserUpdatedEventFallback")
    @Retry(name = "userEventPublisher")
    public void publishUserUpdated(UserUpdatedEvent event) {
        logger.info("Publishing UserUpdatedEvent for user: {}", event.getUserId());
        eventPublisher.publishEvent(
            RabbitMQConfiguration.USER_EXCHANGE,
            RabbitMQConfiguration.USER_UPDATED_ROUTING_KEY,
            event
        );
    }
    
    @Override
    @CircuitBreaker(name = "userEventPublisher", fallbackMethod = "publishUserDeletedEventFallback")
    @Retry(name = "userEventPublisher")
    public void publishUserDeleted(UserDeletedEvent event) {
        logger.info("Publishing UserDeletedEvent for user: {}", event.getUserId());
        eventPublisher.publishEvent(
            RabbitMQConfiguration.USER_EXCHANGE,
            RabbitMQConfiguration.USER_DELETED_ROUTING_KEY,
            event
        );
    }
    
    @Override
    @CircuitBreaker(name = "userEventPublisher", fallbackMethod = "publishUserAuthenticatedEventFallback")
    @Retry(name = "userEventPublisher")
    public void publishUserAuthenticated(UserAuthenticatedEvent event) {
        logger.info("Publishing UserAuthenticatedEvent for user: {}", event.getUserId());
        eventPublisher.publishEvent(
            RabbitMQConfiguration.USER_EXCHANGE,
            RabbitMQConfiguration.USER_AUTHENTICATED_ROUTING_KEY,
            event
        );
    }
    
    @Override
    @CircuitBreaker(name = "userEventPublisher", fallbackMethod = "publishPasswordChangedEventFallback")
    @Retry(name = "userEventPublisher")
    public void publishPasswordChanged(PasswordChangedEvent event) {
        logger.info("Publishing PasswordChangedEvent for user: {}", event.getUserId());
        eventPublisher.publishEvent(
            RabbitMQConfiguration.USER_EXCHANGE,
            RabbitMQConfiguration.PASSWORD_CHANGED_ROUTING_KEY,
            event
        );
    }
    
    @Override
    @CircuitBreaker(name = "userEventPublisher", fallbackMethod = "publishUserStatusChangedEventFallback")
    @Retry(name = "userEventPublisher")
    public void publishUserStatusChanged(UserStatusChangedEvent event) {
        logger.info("Publishing UserStatusChangedEvent for user: {}", event.getUserId());
        eventPublisher.publishEvent(
            RabbitMQConfiguration.USER_EXCHANGE,
            RabbitMQConfiguration.USER_STATUS_CHANGED_ROUTING_KEY,
            event
        );
    }
    
    // Fallback methods
    public void publishUserCreatedEventFallback(UserCreatedEvent event, Exception ex) {
        handlePublishFallback("UserCreatedEvent", event.getUserId(), ex);
    }
    
    public void publishUserUpdatedEventFallback(UserUpdatedEvent event, Exception ex) {
        handlePublishFallback("UserUpdatedEvent", event.getUserId(), ex);
    }
    
    public void publishUserDeletedEventFallback(UserDeletedEvent event, Exception ex) {
        handlePublishFallback("UserDeletedEvent", event.getUserId(), ex);
    }
    
    public void publishUserAuthenticatedEventFallback(UserAuthenticatedEvent event, Exception ex) {
        handlePublishFallback("UserAuthenticatedEvent", event.getUserId(), ex);
    }
    
    public void publishPasswordChangedEventFallback(PasswordChangedEvent event, Exception ex) {
        handlePublishFallback("PasswordChangedEvent", event.getUserId(), ex);
    }
    
    public void publishUserStatusChangedEventFallback(UserStatusChangedEvent event, Exception ex) {
        handlePublishFallback("UserStatusChangedEvent", event.getUserId(), ex);
    }
    
    @Override
    @CircuitBreaker(name = "userEventPublisher", fallbackMethod = "publishRawEventFallback")
    @Retry(name = "userEventPublisher")
    public void publishRaw(String eventType, String eventPayload) {
        logger.info("Publishing raw event of type: {}", eventType);
        eventPublisher.publishEvent(
            RabbitMQConfiguration.USER_EXCHANGE,
            "user.raw." + eventType.toLowerCase(),
            eventPayload
        );
    }
    
    @Override
    public void publish(DomainEvent event) {
        // Route to the appropriate specific method based on event type
        switch (event.getEventType()) {
            case "UserCreatedEvent" -> publishUserCreated((UserCreatedEvent) event);
            case "UserUpdatedEvent" -> publishUserUpdated((UserUpdatedEvent) event);
            case "UserDeletedEvent" -> publishUserDeleted((UserDeletedEvent) event);
            case "UserAuthenticatedEvent" -> publishUserAuthenticated((UserAuthenticatedEvent) event);
            case "PasswordChangedEvent" -> publishPasswordChanged((PasswordChangedEvent) event);
            case "UserStatusChangedEvent" -> publishUserStatusChanged((UserStatusChangedEvent) event);
            default -> publishRaw(event.getEventType(), event.toString());
        }
    }
    
    // Fallback method for raw events
    public void publishRawEventFallback(String eventType, String eventPayload, Exception ex) {
        logger.error("Circuit breaker activated - failed to publish raw event: {}", eventType, ex);
        throw new RuntimeException("Event publishing service temporarily unavailable", ex);
    }
    
    private void handlePublishFallback(String eventType, Object userId, Exception ex) {
        logger.error("Circuit breaker activated - failed to publish {} for user: {}", eventType, userId, ex);
        throw new RuntimeException("Event publishing service temporarily unavailable", ex);
    }
}