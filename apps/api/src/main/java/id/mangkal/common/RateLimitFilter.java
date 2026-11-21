package id.mangkal.common;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

class RateLimitFilter extends OncePerRequestFilter {

    private static final String API_PREFIX = "/api/";
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private static final Duration IDLE_EXPIRY = Duration.ofMinutes(10);

    private final Problems problems;
    private final int requestsPerWindow;
    private final Cache<String, Bucket> buckets =
            Caffeine.newBuilder().expireAfterAccess(IDLE_EXPIRY).build();

    RateLimitFilter(Problems problems, int requestsPerWindow) {
        this.problems = problems;
        this.requestsPerWindow = requestsPerWindow;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith(API_PREFIX);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        ConsumptionProbe probe =
                buckets.get(clientKey(request), key -> newBucket()).tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            chain.doFilter(request, response);
            return;
        }
        long retryAfterSeconds = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()));
        response.setHeader(HttpHeaders.RETRY_AFTER, Long.toString(retryAfterSeconds));
        problems.write(response, ErrorCode.RATE_LIMITED);
    }

    private Bucket newBucket() {
        return Bucket.builder()
                .addLimit(limit -> limit.capacity(requestsPerWindow).refillGreedy(requestsPerWindow, WINDOW))
                .build();
    }

    private static String clientKey(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null ? "session:" + session.getId() : "ip:" + request.getRemoteAddr();
    }
}
