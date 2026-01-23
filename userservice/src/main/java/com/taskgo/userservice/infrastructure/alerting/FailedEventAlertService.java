package com.taskgo.userservice.infrastructure.alerting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class FailedEventAlertService {
    
    private static final Logger logger = LoggerFactory.getLogger(FailedEventAlertService.class);
    
    public void alertFailedEvent(String eventId, String eventType, String errorMessage, int retryCount) {
        String alertMessage = String.format(
            "CRITICAL: Event failed after %d retries - ID: %s, Type: %s, Error: %s, Time: %s",
            retryCount, eventId, eventType, errorMessage, LocalDateTime.now()
        );
        
        logger.error(alertMessage);
        
        // In a real implementation, you would send alerts to:
        // - Monitoring systems (Prometheus, Grafana)
        // - Alert managers (PagerDuty, OpsGenie)
        // - Email notifications
        // - Slack channels
        // For now, we'll just log the error
    }
    
    public void alertDeadLetterQueueFailure(String eventType, String errorMessage) {
        String alertMessage = String.format(
            "CRITICAL: Failed to publish event to dead letter queue - Type: %s, Error: %s, Time: %s",
            eventType, errorMessage, LocalDateTime.now()
        );
        
        logger.error(alertMessage);
    }
}
