package com.taskgo.taskservice.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class RateLimitMetrics {

    private final Counter rateLimitHits;
    private final Counter rateLimitPasses;
    private final Timer rateLimitCheckTimer;

    public RateLimitMetrics(MeterRegistry meterRegistry) {
        this.rateLimitHits = Counter.builder("rate.limit.hits")
                .description("Number of times rate limit was exceeded")
                .register(meterRegistry);
        
        this.rateLimitPasses = Counter.builder("rate.limit.passes")
                .description("Number of requests that passed rate limiting")
                .register(meterRegistry);
        
        this.rateLimitCheckTimer = Timer.builder("rate.limit.check.duration")
                .description("Time taken to check rate limits")
                .register(meterRegistry);
    }

    public void recordRateLimitHit() {
        rateLimitHits.increment();
    }

    public void recordRateLimitPass() {
        rateLimitPasses.increment();
    }

    public Timer.Sample startTimer() {
        return Timer.start();
    }

    public void recordTimer(Timer.Sample sample) {
        sample.stop(rateLimitCheckTimer);
    }
}
