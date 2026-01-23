package com.taskgo.userservice.infrastructure.messaging.publisher;

import java.time.LocalDateTime;

public record DeadLetterEvent(String eventType, String eventPayload, String errorMessage, LocalDateTime failedAt) {}
