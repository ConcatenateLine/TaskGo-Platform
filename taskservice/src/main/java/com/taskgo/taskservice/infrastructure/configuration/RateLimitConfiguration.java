package com.taskgo.taskservice.infrastructure.configuration;

import com.taskgo.taskservice.infrastructure.filter.RateLimitingFilter;
import com.taskgo.taskservice.infrastructure.metrics.RateLimitMetrics;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Configuration
public class RateLimitConfiguration {

    @Value("${rate.limit.enabled:true}")
    private boolean rateLimitEnabled;

    @Value("${rate.limit.capacity:100}")
    private int capacity;

    @Value("${rate.limit.refill.tokens:100}")
    private int refillTokens;

    @Value("${rate.limit.refill.duration:1}")
    private long refillDuration;

    @Value("${rate.limit.refill.unit:MINUTES}")
    private String refillUnit;

    @PostConstruct
    public void validateConfiguration() {
        if (rateLimitEnabled) {
            if (capacity <= 0) {
                throw new IllegalArgumentException("Rate limit capacity must be positive, got: " + capacity);
            }
            if (refillTokens <= 0) {
                throw new IllegalArgumentException("Rate limit refill tokens must be positive, got: " + refillTokens);
            }
            if (refillDuration <= 0) {
                throw new IllegalArgumentException("Rate limit refill duration must be positive, got: " + refillDuration);
            }
            
            try {
                ChronoUnit.valueOf(refillUnit);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid rate limit refill unit: " + refillUnit + 
                    ". Valid values: " + java.util.Arrays.toString(ChronoUnit.values()));
            }
        }
    }

    @Bean
    public FilterRegistrationBean<RateLimitingFilter> rateLimitingFilter(RateLimitMetrics rateLimitMetrics) {
        FilterRegistrationBean<RateLimitingFilter> registrationBean = new FilterRegistrationBean<>();

        if (rateLimitEnabled) {
            Duration duration = Duration.of(refillDuration, ChronoUnit.valueOf(refillUnit));
            RateLimitingFilter filter = new RateLimitingFilter(capacity, refillTokens, duration, rateLimitMetrics);

            registrationBean.setFilter(filter);
            registrationBean.addUrlPatterns("/api/*");
            registrationBean.setOrder(1); // High priority
        }

        return registrationBean;
    }
}
