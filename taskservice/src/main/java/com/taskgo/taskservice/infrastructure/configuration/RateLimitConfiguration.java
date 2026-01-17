package com.taskgo.taskservice.infrastructure.configuration;

import com.taskgo.taskservice.infrastructure.filter.RateLimitingFilter;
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

    @Bean
    public FilterRegistrationBean<RateLimitingFilter> rateLimitingFilter() {
        FilterRegistrationBean<RateLimitingFilter> registrationBean = new FilterRegistrationBean<>();

        if (rateLimitEnabled) {
            Duration duration = Duration.of(refillDuration, ChronoUnit.valueOf(refillUnit));
            RateLimitingFilter filter = new RateLimitingFilter(capacity, refillTokens, duration);

            registrationBean.setFilter(filter);
            registrationBean.addUrlPatterns("/api/*");
            registrationBean.setOrder(1); // High priority
        }

        return registrationBean;
    }
}
