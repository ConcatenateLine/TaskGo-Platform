package com.taskgo.userservice.infrastructure.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class RateLimitingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);

    private final ConcurrentHashMap<String, ClientInfo> clients = new ConcurrentHashMap<>();
    private final int capacity;
    private final Duration refillDuration;

    public RateLimitingFilter(int capacity, int refillTokens, Duration refillDuration) {
        this.capacity = capacity;
        this.refillDuration = refillDuration;
                
        log.info("Rate limiting filter initialized with capacity: {}, refill duration: {}",
                capacity, refillDuration);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        try {
            String clientId = getClientId(httpRequest);
            
            if (isRateLimited(clientId)) {
                log.warn("Rate limit exceeded for client: {}", clientId);

                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
                httpResponse.addHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(refillDuration.toSeconds()));

                String jsonResponse = String.format(
                        "{\"type\":\"https://api.taskgo.com/errors/rate-limit-exceeded\"," +
                                "\"title\":\"Too Many Requests\"," +
                                "\"status\":429," +
                                "\"detail\":\"Rate limit exceeded. Please try again in %d seconds.\"}",
                        refillDuration.toSeconds());

                httpResponse.getWriter().write(jsonResponse);
            } else {
                chain.doFilter(request, response);
            }
        } catch (Exception e) {
            log.error("Error in rate limiting filter", e);
            chain.doFilter(request, response);
        }
    }

    private boolean isRateLimited(String clientId) {
        ClientInfo clientInfo = clients.computeIfAbsent(clientId, id -> new ClientInfo());
        return clientInfo.tryConsume();
    }

    private String getClientId(HttpServletRequest request) {
        // Try to get the real IP from X-Forwarded-For header (for proxies/load balancers)
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("Rate limiting filter initialized with capacity: {}, refill duration: {}",
                capacity, refillDuration);
    }

    @Override
    public void destroy() {
        clients.clear();
        log.info("Rate limiting filter destroyed");
    }

    private static class ClientInfo {
        private final AtomicLong counter = new AtomicLong(0);
        private volatile Instant windowStart = Instant.now();

        boolean tryConsume() {
            Instant now = Instant.now();
            
            // Reset window if elapsed
            if (ChronoUnit.MINUTES.between(windowStart, now) >= 1) {
                synchronized (this) {
                    if (ChronoUnit.MINUTES.between(windowStart, now) >= 1) {
                        counter.set(0);
                        windowStart = now;
                    }
                }
            }
            
            return counter.incrementAndGet() <= 100; // Default 100 requests per minute
        }
    }
}
