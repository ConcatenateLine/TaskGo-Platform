package com.taskgo.userservice.infrastructure.health;

import com.taskgo.userservice.domain.port.repository.UserWriteRepository;
import com.taskgo.userservice.infrastructure.scheduler.OutboxRelayScheduler;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class UserDomainHealthIndicator {

    private final UserWriteRepository userWriteRepository;
    private final OutboxRelayScheduler outboxRelayScheduler;
    private final AtomicLong pendingEventCount = new AtomicLong(0);

    public UserDomainHealthIndicator(UserWriteRepository userWriteRepository,
                                  OutboxRelayScheduler outboxRelayScheduler,
                                  MeterRegistry meterRegistry) {
        this.userWriteRepository = userWriteRepository;
        this.outboxRelayScheduler = outboxRelayScheduler;
        
        // Register metrics
        Gauge.builder("users.domain.pending_events", this, UserDomainHealthIndicator::getPendingEventCount)
                .description("Number of pending outbox events")
                .register(meterRegistry);
    }

    public String getHealthStatus() {
        try {
            StringBuilder status = new StringBuilder();
            status.append("User Domain Health: UP\n");
            
            // Check database connectivity
            long userCount = userWriteRepository.count();
            status.append("  Database: UP (user_count=").append(userCount).append(")\n");

            // Check outbox relay health
            boolean relayHealthy = outboxRelayScheduler != null;
            status.append("  Outbox Relay: ").append(relayHealthy ? "UP" : "DOWN").append("\n");
            status.append("  Pending Events: ").append(pendingEventCount.get()).append("\n");

            // Check for warnings
            if (pendingEventCount.get() > 1000) {
                status.append("  WARNING: High number of pending outbox events\n");
            }

            return status.toString();

        } catch (Exception e) {
            return "User Domain Health: DOWN - Error: " + e.getMessage() + "\n  Database: DOWN";
        }
    }

    public double getPendingEventCount() {
        return pendingEventCount.get();
    }

    public void incrementPendingEventCount() {
        pendingEventCount.incrementAndGet();
    }

    public void decrementPendingEventCount() {
        pendingEventCount.updateAndGet(current -> Math.max(0, current - 1));
    }
}