package com.taskgo.taskservice.ratelimit;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.PropertySource;

@TestConfiguration
@PropertySource("classpath:application-test.properties")
public class RateLimitTestConfiguration {
    // Configuration is now handled through properties
    // The RateLimitingFilter is automatically created as a Spring component
}
