# Distributed Rate Limiting Considerations

## Current Implementation
The current rate limiting implementation uses an in-memory Caffeine cache, which is suitable for:
- Single-instance deployments
- Development and testing environments
- Small-scale production applications

## Production Scaling Considerations

### When to Consider Distributed Rate Limiting
- **Multiple instances**: When running multiple application instances behind a load balancer
- **High availability**: When rate limiting must survive instance restarts
- **Shared state**: When multiple services need to enforce the same rate limits

### Distributed Rate Limiting Options

#### 1. Redis-based Rate Limiting
```java
// Example: Using Redis with Bucket4j
RedisBucketConfiguration configuration = RedisBucketConfiguration.builder()
    .key("rate-limit:" + clientId)
    .bandwidth(Bandwidth.classic(100, Refill.intervally(100, Duration.ofMinutes(1))))
    .build();

Bucket bucket = Bucket4j.extension(redis()).proxyManager(redisProxyManager)
    .builder()
    .build(clientId, configuration);
```

#### 2. Hazelcast-based Rate Limiting
```java
// Example: Using Hazelcast distributed map
IMap<String, Bucket> distributedBuckets = hazelcastInstance.getMap("rate-limit-buckets");
Bucket bucket = distributedBuckets.computeIfAbsent(clientId, key -> createNewBucket());
```

#### 3. Database-backed Rate Limiting
```java
// Example: Using database for rate limit storage
@Scheduled(fixedRate = 60000) // Every minute
public void resetCounters() {
    // Reset rate limit counters in database
    rateLimitRepository.resetExpiredCounters();
}
```

### Implementation Recommendations

#### Phase 1: Add Redis Support
1. Add Redis dependency to `build.gradle`:
   ```gradle
   implementation 'org.springframework.boot:spring-boot-starter-data-redis'
   implementation 'com.bucket4j:bucket4j-redis:8.7.0'
   ```

2. Create Redis configuration:
   ```java
   @Configuration
   @EnableCaching
   public class RedisRateLimitConfiguration {
       @Bean
       public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory connectionFactory) {
           // Configure Redis template
       }
   }
   ```

#### Phase 2: Configuration-based Switch
```java
@Value("${rate.limit.strategy:memory}")
private String rateLimitStrategy; // "memory" or "redis"

@Bean
public FilterRegistrationBean<RateLimitingFilter> rateLimitingFilter() {
    FilterRegistrationBean<RateLimitingFilter> registrationBean = new FilterRegistrationBean<>();
    
    if ("redis".equals(rateLimitStrategy)) {
        registrationBean.setFilter(new RedisRateLimitingFilter(...));
    } else {
        registrationBean.setFilter(new InMemoryRateLimitingFilter(...));
    }
    
    return registrationBean;
}
```

### Performance Considerations

| Approach | Pros | Cons | Best For |
|-----------|-------|-------|-----------|
| In-Memory | Fastest, No external dependencies | Not distributed, Lost on restart | Single instances |
| Redis | Distributed, Persistent, Fast | External dependency, Network latency | Multi-instance |
| Hazelcast | Distributed, No external deps | More complex setup | Clustered apps |
| Database | Persistent, ACID compliance | Slowest, Database load | Low traffic apps |

### Monitoring Distributed Rate Limiting
Add metrics for distributed operations:
- Redis connection failures
- Cache miss rates
- Synchronization delays
- Cross-instance consistency

### Configuration Example
```properties
# Rate limiting strategy
rate.limit.strategy=redis

# Redis configuration
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.timeout=2000ms

# Rate limits
rate.limit.capacity=100
rate.limit.refill.tokens=100
rate.limit.refill.duration=1
rate.limit.refill.unit=MINUTES
```
