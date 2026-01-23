package com.taskgo.userservice.infrastructure.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class MessagingConfiguration {
    // Messaging configuration for user service events
    // RabbitMQ configuration is in RabbitMQConfiguration class
    // Scheduling is enabled for outbox relay processing
}