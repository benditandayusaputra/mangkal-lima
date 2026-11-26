package id.mangkal.common;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

class RateLimitFilterTest {

    private static final int LIMIT = 2;

    private final RateLimitFilter filter = new RateLimitFilter(
            new Problems(new StaticMessageSource(), JsonMapper.builder().build()), new RateLimiter(LIMIT));

    @Test
    void requestsWithinLimitPassThrough() throws ServletException, IOException {
        MockHttpServletResponse response = send("/api/v1/map/meta");

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    void requestOverLimitReturnsRateLimitedProblemWithRetryAfter() throws ServletException, IOException {
        send("/api/v1/map/meta");
        send("/api/v1/map/meta");

        MockHttpServletResponse response = send("/api/v1/map/meta");

        assertThat(response.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
        assertThat(response.getHeader("Retry-After")).isNotBlank();
        assertThat(response.getContentAsString()).contains("\"code\":\"RATE_LIMITED\"");
    }

    @Test
    void nonApiPathsAreNotLimited() throws ServletException, IOException {
        send("/peta");
        send("/peta");

        MockHttpServletResponse response = send("/peta");

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    private MockHttpServletResponse send(String path) throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        request.setRemoteAddr("203.0.113.7");
        request.addPreferredLocale(Locale.ROOT);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }
}
