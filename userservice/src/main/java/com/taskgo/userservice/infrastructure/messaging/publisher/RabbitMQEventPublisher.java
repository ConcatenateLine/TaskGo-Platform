package com.taskgo.userservice.infrastructure.messaging.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskgo.userservice.domain.event.DomainEvent;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class RabbitMQEventPublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(RabbitMQEventPublisher.class);
    
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    
    public RabbitMQEventPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }
    
    @CircuitBreaker(name = "eventPublisher", fallbackMethod = "publishEventFallback")
    @Retry(name = "eventPublisher")
    public void publishEvent(String exchange, String routingKey, DomainEvent event) {
        try {
            String eventPayload = objectMapper.writeValueAsString(event);
            rabbitTemplate.convertAndSend(exchange, routingKey, eventPayload);
            logger.info("Event published successfully: {} to routing key: {}", event.getEventType(), routingKey);
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize event: {}", event.getEventType(), e);
            throw new RuntimeException("Failed to serialize event", e);
        } catch (Exception e) {
            logger.error("Failed to publish event: {} to routing key: {}", event.getEventType(), routingKey, e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
    
    @CircuitBreaker(name = "eventPublisher", fallbackMethod = "publishRawEventFallback")
    @Retry(name = "eventPublisher")
    public void publishEvent(String exchange, String routingKey, String eventPayload) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, eventPayload);
            logger.info("Raw event published successfully to routing key: {}", routingKey);
        } catch (Exception e) {
            logger.error("Failed to publish raw event to routing key: {}", routingKey, e);
            throw new RuntimeException("Failed to publish raw event", e);
        }
    }
    
    @CircuitBreaker(name = "eventPublisher", fallbackMethod = "publishToDeadLetterQueueFallback")
    @Retry(name = "eventPublisher")
    public void publishToDeadLetterQueue(String eventType, String eventPayload, String errorMessage) {
        try {
            String deadLetterPayload = objectMapper.writeValueAsString(new DeadLetterEvent(eventType, eventPayload, errorMessage, LocalDateTime.now()));
            rabbitTemplate.convertAndSend("user-dead-letter-exchange", "dead.letter", deadLetterPayload);
            logger.info("Event published to dead letter queue: {}", eventType);
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize dead letter event: {}", eventType, e);
            throw new RuntimeException("Failed to serialize dead letter event", e);
        } catch (Exception e) {
            logger.error("Failed to publish event to dead letter queue: {}", eventType, e);
            throw new RuntimeException("Failed to publish event to dead letter queue", e);
        }
    }
    
    // Fallback method for circuit breaker
    public void publishEventFallback(String exchange, String routingKey, DomainEvent event, Exception ex) {
        logger.error("Circuit breaker activated - failed to publish event: {} to routing key: {}", 
                    event.getEventType(), routingKey, ex);
        // Event will be retried by the outbox relay service
        throw new RuntimeException("Event publishing service temporarily unavailable", ex);
    }
    
    // Fallback method for raw events
    public void publishRawEventFallback(String exchange, String routingKey, String eventPayload, Exception ex) {
        logger.error("Circuit breaker activated - failed to publish raw event to routing key: {}", routingKey, ex);
        throw new RuntimeException("Event publishing service temporarily unavailable", ex);
    }
    
    // Fallback method for dead letter queue
    public void publishToDeadLetterQueueFallback(String eventType, String eventPayload, String errorMessage, Exception ex) {
        logger.error("Circuit breaker activated - failed to publish event to dead letter queue: {}", eventType, ex);
        throw new RuntimeException("Dead letter queue service temporarily unavailable", ex);
    }
}