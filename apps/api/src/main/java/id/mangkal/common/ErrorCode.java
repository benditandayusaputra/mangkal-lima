package id.mangkal.common;

import java.util.Arrays;
import java.util.Locale;
import org.springframework.http.HttpStatus;

public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.UNPROCESSABLE_CONTENT),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED),
    FORBIDDEN(HttpStatus.FORBIDDEN),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    CONFLICT(HttpStatus.CONFLICT),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS),
    LINK_EXPIRED(HttpStatus.GONE),
    OUTSIDE_SERVICE_AREA(HttpStatus.UNPROCESSABLE_CONTENT),
    NO_FEASIBLE_PLAN(HttpStatus.CONFLICT),
    UPSTREAM_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
    PASSKEY_REQUIRED(HttpStatus.FORBIDDEN),
    REASON_WINDOW_CLOSED(HttpStatus.CONFLICT),
    NOT_IMPLEMENTED(HttpStatus.NOT_IMPLEMENTED),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private static final ErrorCode[] STATUS_DEFAULTS = {
        UNAUTHENTICATED, FORBIDDEN, NOT_FOUND, CONFLICT, RATE_LIMITED, NOT_IMPLEMENTED, UPSTREAM_UNAVAILABLE
    };

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }

    public String slug() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public static ErrorCode forStatus(int statusCode) {
        return Arrays.stream(STATUS_DEFAULTS)
                .filter(code -> code.status.value() == statusCode)
                .findFirst()
                .orElse(HttpStatus.valueOf(statusCode).is4xxClientError() ? VALIDATION_FAILED : INTERNAL_ERROR);
    }
}
