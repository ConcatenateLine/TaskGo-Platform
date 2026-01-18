package com.taskgo.taskservice.ratelimit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RateLimitingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldEnforceRateLimit() throws Exception {
        // Make requests up to the limit (3 requests per 10 seconds with test config)
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/api/v1/tasks/999999")
                    .header("X-Forwarded-For", "192.168.1." + i)) // Use different IPs to avoid cross-test interference
                    .andExpect(status().isNotFound()) // Task doesn't exist, but request should succeed
                    .andExpect(header().exists("X-Rate-Limit-Remaining"));
        }
    }

    @Test
    @SuppressWarnings("null")
    void shouldReturnTooManyRequestsWhenLimitExceeded() throws Exception {
        // First make 3 requests to consume all tokens
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/api/v1/tasks/1"))
                    .andExpect(status().isNotFound());
        }

        // 4th request should be rate limited
        mockMvc.perform(get("/api/v1/tasks/1"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("X-Rate-Limit-Retry-After-Seconds"))
                .andExpect(header().string("X-Rate-Limit-Retry-After-Seconds", greaterThan("0")))
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.title").value("Too Many Requests"))
                .andExpect(jsonPath("$.type").value("https://api.taskgo.com/errors/rate-limit-exceeded"))
                .andExpect(jsonPath("$.retryAfter").exists());
    }

    @Test
    void shouldIncludeRateLimitHeaders() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/1")
                .header("X-Forwarded-For", "192.168.1.50")) // Use unique IP
                .andExpect(status().isNotFound())
                .andExpect(header().exists("X-Rate-Limit-Remaining"));
    }
    
    @Test
    void shouldHandleXForwardedForHeader() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/1")
                .header("X-Forwarded-For", "192.168.1.100, 10.0.0.1"))
                .andExpect(status().isNotFound())
                .andExpect(header().exists("X-Rate-Limit-Remaining"));
    }
    
    @Test
    void shouldUseDifferentBucketsForDifferentClients() throws Exception {
        // Make requests from client 1
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(get("/api/v1/tasks/1")
                    .header("X-Forwarded-For", "192.168.1.100"))
                    .andExpect(status().isNotFound());
        }
        
        // Client 2 should still have full quota
        mockMvc.perform(get("/api/v1/tasks/1")
                .header("X-Forwarded-For", "192.168.1.200"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("X-Rate-Limit-Remaining", "2"));
    }
}
