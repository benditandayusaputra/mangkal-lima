package id.mangkal.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

class RateLimitFilter extends OncePerRequestFilter {

    private static final String API_PREFIX = "/api/";
    private static final List<PathRule> IP_RULES = List.of(
            new PathRule("/api/v1/auth/login", RateLimitPolicy.LOGIN_PER_IP),
            new PathRule("/api/v1/auth/register", RateLimitPolicy.REGISTER_PER_IP),
            new PathRule("/api/v1/sim/sessions", RateLimitPolicy.SIMULATOR_PER_IP),
            new PathRule("/webauthn/authenticate/options", RateLimitPolicy.PASSKEY_PER_IP),
            new PathRule("/login/webauthn", RateLimitPolicy.PASSKEY_PER_IP),
            new PathRule("/webauthn/register", RateLimitPolicy.PASSKEY_PER_IP));

    private final Problems problems;
    private final RateLimiter limiter;

    RateLimitFilter(Problems problems, RateLimiter limiter) {
        this.problems = problems;
        this.limiter = limiter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith(API_PREFIX) && IP_RULES.stream().noneMatch(rule -> rule.matches(request));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Optional<Duration> wait = specificLimit(request).or(() -> generalLimit(request));
        if (wait.isEmpty()) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader(
                HttpHeaders.RETRY_AFTER, Long.toString(Math.max(1, wait.get().toSeconds())));
        problems.write(response, ErrorCode.RATE_LIMITED);
    }

    private Optional<Duration> specificLimit(HttpServletRequest request) {
        return IP_RULES.stream()
                .filter(rule -> rule.matches(request))
                .findFirst()
                .flatMap(rule -> limiter.tryConsume(rule.policy(), request.getRemoteAddr()));
    }

    private Optional<Duration> generalLimit(HttpServletRequest request) {
        if (!request.getRequestURI().startsWith(API_PREFIX)) {
            return Optional.empty();
        }
        HttpSession session = request.getSession(false);
        String key = session != null ? "session:" + session.getId() : "ip:" + request.getRemoteAddr();
        return limiter.tryConsume(RateLimitPolicy.GENERAL, key);
    }

    private record PathRule(String path, RateLimitPolicy policy) {

        boolean matches(HttpServletRequest request) {
            return "POST".equals(request.getMethod()) && path.equals(request.getRequestURI());
        }
    }
}
