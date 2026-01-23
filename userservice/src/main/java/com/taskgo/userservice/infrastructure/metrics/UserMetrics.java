package com.taskgo.userservice.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class UserMetrics {

    private final Counter userRegistrationCounter;
    private final Counter userAuthenticationCounter;
    private final Counter userAuthenticationFailures;
    private final Timer userRegistrationTimer;
    private final Counter userUpdateCounter;
    private final Counter userDeletionCounter;
    private final Counter passwordChangeCounter;

    public UserMetrics(MeterRegistry meterRegistry) {
        this.userRegistrationCounter = Counter.builder("user.registrations.total")
                .description("Total number of user registrations")
                .tag("service", "user-service")
                .register(meterRegistry);

        this.userAuthenticationCounter = Counter.builder("user.authentications.total")
                .description("Total successful user authentications")
                .tag("service", "user-service")
                .tag("status", "success")
                .register(meterRegistry);

        this.userAuthenticationFailures = Counter.builder("user.authentications.total")
                .description("Total failed user authentications")
                .tag("service", "user-service")
                .tag("status", "failure")
                .register(meterRegistry);

        this.userRegistrationTimer = Timer.builder("user.registration.duration")
                .description("User registration processing time")
                .tag("service", "user-service")
                .register(meterRegistry);

        this.userUpdateCounter = Counter.builder("user.updates.total")
                .description("Total number of user profile updates")
                .tag("service", "user-service")
                .register(meterRegistry);

        this.userDeletionCounter = Counter.builder("user.deletions.total")
                .description("Total number of user deletions")
                .tag("service", "user-service")
                .register(meterRegistry);

        this.passwordChangeCounter = Counter.builder("user.password_changes.total")
                .description("Total number of password changes")
                .tag("service", "user-service")
                .register(meterRegistry);
    }

    public void recordUserRegistration() {
        userRegistrationCounter.increment();
    }

    public void recordAuthenticationSuccess() {
        userAuthenticationCounter.increment();
    }

    public void recordAuthenticationFailure(String reason) {
        userAuthenticationFailures.increment();
    }

    public Timer.Sample startRegistrationTimer() {
        return Timer.start();
    }

    public void stopRegistrationTimer(Timer.Sample sample) {
        sample.stop(userRegistrationTimer);
    }

    public void recordUserUpdate() {
        userUpdateCounter.increment();
    }

    public void recordUserDeletion() {
        userDeletionCounter.increment();
    }

    public void recordPasswordChange() {
        passwordChangeCounter.increment();
    }
}
