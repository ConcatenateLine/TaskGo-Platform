package com.taskgo.taskservice.infrastructure.filter;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.taskgo.taskservice.infrastructure.metrics.RateLimitMetrics;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class RateLimitingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);

    private Cache<String, Bucket> cache;
    private final int capacity;
    private final int refillTokens;
    private final Duration refillDuration;
    private final RateLimitMetrics rateLimitMetrics;

    public RateLimitingFilter(int capacity, int refillTokens, Duration refillDuration, RateLimitMetrics rateLimitMetrics) {
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillDuration = refillDuration;
        this.rateLimitMetrics = rateLimitMetrics;
        
        // Initialize Caffeine cache with eviction policies
        this.cache = Caffeine.newBuilder()
                .maximumSize(10000) // Maximum number of clients to track
                .expireAfterAccess(1, TimeUnit.HOURS) // Remove inactive clients after 1 hour
                .recordStats() // Enable statistics for monitoring
                .build();
                
        log.info("Rate limiting filter initialized with capacity: {}, refill: {} tokens per {}",
                capacity, refillTokens, refillDuration);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        Timer.Sample timerSample = rateLimitMetrics.startTimer();
        
        try {
            String clientId = getClientId(httpRequest);
            Bucket bucket = resolveBucket(clientId);

            if (bucket.tryConsume(1)) {
                // Add rate limit headers
                long remainingTokens = bucket.getAvailableTokens();
                httpResponse.addHeader("X-Rate-Limit-Remaining", String.valueOf(remainingTokens));

                rateLimitMetrics.recordRateLimitPass();
                chain.doFilter(request, response);
            } else {
                // Rate limit exceeded
                log.warn("Rate limit exceeded for client: {}", clientId);
                rateLimitMetrics.recordRateLimitHit();

                long waitForRefill = bucket.estimateAbilityToConsume(1).getNanosToWaitForRefill() / 1_000_000_000;

                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
                httpResponse.addHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(waitForRefill));

                String jsonResponse = String.format(
                        "{\"type\":\"https://api.taskgo.com/errors/rate-limit-exceeded\"," +
                                "\"title\":\"Too Many Requests\"," +
                                "\"status\":429," +
                                "\"detail\":\"Rate limit exceeded. Please try again in %d seconds.\"," +
                                "\"retryAfter\":%d}",
                        waitForRefill, waitForRefill);

                httpResponse.getWriter().write(jsonResponse);
            }
        } finally {
            rateLimitMetrics.recordTimer(timerSample);
        }
    }

    private Bucket resolveBucket(String clientId) {
        return cache.get(clientId, key -> createNewBucket());
    }

    private Bucket createNewBucket() {
        if (capacity <= 0 || refillTokens <= 0 || refillDuration == null || refillDuration.isNegative()) {
            throw new IllegalStateException("Invalid rate limit configuration: capacity=" + capacity + 
                ", refillTokens=" + refillTokens + ", refillDuration=" + refillDuration);
        }
        
        // Use modern Bucket4j API (non-deprecated)
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillIntervally(refillTokens, refillDuration)
                .build();
                
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    private String getClientId(HttpServletRequest request) {
        // Try to get the real IP from X-Forwarded-For header (for proxies/load
        // balancers)
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("Rate limiting filter initialized with capacity: {}, refill: {} tokens per {}",
                capacity, refillTokens, refillDuration);
    }

    @Override
    public void destroy() {
        cache.invalidateAll();
        log.info("Rate limiting filter destroyed. Cache stats: {}", cache.stats());
        log.info("Final metrics - Hits: {}, Passes: {}", 
                rateLimitMetrics != null ? "recorded" : "unavailable",
                rateLimitMetrics != null ? "recorded" : "unavailable");
    }
}
