package com.taskgo.userservice.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class EventMetrics {

    private final MeterRegistry meterRegistry;

    public EventMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordEventPublished(String eventType) {
        Counter.builder("events.published.total")
                .description("Total events published")
                .tags("service", "user-service", "event_type", eventType)
                .register(meterRegistry)
                .increment();
    }

    public void recordEventProcessed(String eventType) {
        Counter.builder("events.processed.total")
                .description("Total events processed successfully")
                .tags("service", "user-service", "event_type", eventType)
                .register(meterRegistry)
                .increment();
    }

    public void recordEventRetry(String eventType, int attemptNumber) {
        Counter.builder("events.retries.total")
                .description("Total event retry attempts")
                .tags("service", "user-service", "event_type", eventType, "attempt", String.valueOf(attemptNumber))
                .register(meterRegistry)
                .increment();
    }

    public void recordEventFailed(String eventType) {
        Counter.builder("events.failed.total")
                .description("Total events that failed after max retries")
                .tags("service", "user-service", "event_type", eventType)
                .register(meterRegistry)
                .increment();
    }

    public Timer.Sample startEventProcessingTimer() {
        return Timer.start();
    }

    public void stopEventProcessingTimer(Timer.Sample sample, String eventType) {
        sample.stop(Timer.builder("events.processing.duration")
                .description("Event processing time")
                .tags("service", "user-service", "event_type", eventType)
                .register(meterRegistry));
    }
}
