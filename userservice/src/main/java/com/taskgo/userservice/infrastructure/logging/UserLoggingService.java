package com.taskgo.userservice.infrastructure.logging;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class UserLoggingService {


    public UserLoggingService() {
        // Constructor implementation
    }

    public void logUserRegistration(String userId, String email, String clientIp, String requestId) {
        MDC.put("event_type", "user_registration");
        MDC.put("user_id", userId);
        MDC.put("email", email);
        MDC.put("client_ip", clientIp);
        MDC.put("request_id", requestId);
        MDC.put("timestamp", Instant.now().toString());
        
        // Log using SLF4J with structured context
        org.slf4j.LoggerFactory.getLogger(UserLoggingService.class)
                .info("User registered successfully");
        
        clearMdc();
    }

    public void logAuthenticationAttempt(String email, boolean success, String clientIp, String requestId, String reason) {
        MDC.put("event_type", "user_authentication");
        MDC.put("email", email);
        MDC.put("success", String.valueOf(success));
        MDC.put("client_ip", clientIp);
        MDC.put("request_id", requestId);
        MDC.put("timestamp", Instant.now().toString());
        
        if (reason != null) {
            MDC.put("failure_reason", reason);
        }
        
        org.slf4j.LoggerFactory.getLogger(UserLoggingService.class)
                .info("User authentication {}", success ? "successful" : "failed");
        
        clearMdc();
    }

    public void logUserUpdate(String userId, String operation, String requestId) {
        MDC.put("event_type", "user_update");
        MDC.put("user_id", userId);
        MDC.put("operation", operation);
        MDC.put("request_id", requestId);
        MDC.put("timestamp", Instant.now().toString());
        
        org.slf4j.LoggerFactory.getLogger(UserLoggingService.class)
                .info("User profile updated: {}", operation);
        
        clearMdc();
    }

    public void logUserDeletion(String userId, String email, String requestId) {
        MDC.put("event_type", "user_deletion");
        MDC.put("user_id", userId);
        MDC.put("email", email);
        MDC.put("request_id", requestId);
        MDC.put("timestamp", Instant.now().toString());
        
        org.slf4j.LoggerFactory.getLogger(UserLoggingService.class)
                .info("User account deleted");
        
        clearMdc();
    }

    public void logPasswordChange(String userId, String email, String requestId) {
        MDC.put("event_type", "password_change");
        MDC.put("user_id", userId);
        MDC.put("email", email);
        MDC.put("request_id", requestId);
        MDC.put("timestamp", Instant.now().toString());
        
        org.slf4j.LoggerFactory.getLogger(UserLoggingService.class)
                .info("User password changed");
        
        clearMdc();
    }

    public void logDomainEvent(String eventId, String eventType, String aggregateId, String operation) {
        MDC.put("event_type", "domain_event");
        MDC.put("event_id", eventId);
        MDC.put("domain_event_type", eventType);
        MDC.put("aggregate_id", aggregateId);
        MDC.put("operation", operation);
        MDC.put("timestamp", Instant.now().toString());
        
        org.slf4j.LoggerFactory.getLogger(UserLoggingService.class)
                .info("Domain event generated");
        
        clearMdc();
    }

    public void logSecurityEvent(String eventType, String userId, String clientIp, String details) {
        MDC.put("event_type", "security_event");
        MDC.put("security_event_type", eventType);
        MDC.put("user_id", userId);
        MDC.put("client_ip", clientIp);
        MDC.put("details", details);
        MDC.put("timestamp", Instant.now().toString());
        
        org.slf4j.LoggerFactory.getLogger(UserLoggingService.class)
                .warn("Security event detected");
        
        clearMdc();
    }

    public String generateRequestId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private void clearMdc() {
        MDC.clear();
    }
}
