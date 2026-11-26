package id.mangkal.common;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RateLimiter {

    private static final Duration IDLE_EXPIRY = Duration.ofHours(2);

    private final int generalPerMinute;
    private final Cache<String, Bucket> buckets =
            Caffeine.newBuilder().expireAfterAccess(IDLE_EXPIRY).build();

    @Autowired
    public RateLimiter(MangkalProperties properties) {
        this(properties.rateLimit().generalPerMinute());
    }

    RateLimiter(int generalPerMinute) {
        this.generalPerMinute = generalPerMinute;
    }

    public void consume(RateLimitPolicy policy, String key) {
        tryConsume(policy, key).ifPresent(wait -> {
            throw ApiException.rateLimited(wait);
        });
    }

    public Optional<Duration> tryConsume(RateLimitPolicy policy, String key) {
        ConsumptionProbe probe = buckets.get(policy.name() + ":" + key, ignored -> newBucket(policy))
                .tryConsumeAndReturnRemaining(1);
        return probe.isConsumed() ? Optional.empty() : Optional.of(Duration.ofNanos(probe.getNanosToWaitForRefill()));
    }

    private Bucket newBucket(RateLimitPolicy policy) {
        int capacity = policy == RateLimitPolicy.GENERAL ? generalPerMinute : policy.capacity();
        return Bucket.builder()
                .addLimit(limit -> limit.capacity(capacity).refillGreedy(capacity, policy.window()))
                .build();
    }
}
