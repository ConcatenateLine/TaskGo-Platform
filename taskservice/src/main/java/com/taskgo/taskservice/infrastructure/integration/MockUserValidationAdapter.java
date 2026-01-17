package com.taskgo.taskservice.infrastructure.integration;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;

import com.taskgo.taskservice.domain.port.UserValidationPort;
import com.taskgo.taskservice.domain.model.UserId;

@Component
public class MockUserValidationAdapter implements UserValidationPort {

    @Override
    @CircuitBreaker(name = "userValidation")
    @Retry(name = "userValidation")
    public boolean userExists(UserId userId) {
        // Always return true for development purposes
        return true;
    }
}
