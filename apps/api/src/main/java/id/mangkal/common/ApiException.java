package id.mangkal.common;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ErrorCode code;
    private final @Nullable Duration retryAfter;
    private final List<FieldError> fieldErrors;

    public ApiException(ErrorCode code) {
        this(code, null, List.of());
    }

    private ApiException(ErrorCode code, @Nullable Duration retryAfter, List<FieldError> fieldErrors) {
        super(code.name());
        this.code = code;
        this.retryAfter = retryAfter;
        this.fieldErrors = List.copyOf(fieldErrors);
    }

    public static ApiException invalid(String field, String message) {
        return new ApiException(ErrorCode.VALIDATION_FAILED, null, List.of(new FieldError(field, message)));
    }

    public static ApiException notFound() {
        return new ApiException(ErrorCode.NOT_FOUND);
    }

    public static ApiException conflict() {
        return new ApiException(ErrorCode.CONFLICT);
    }

    public static ApiException rateLimited(Duration retryAfter) {
        return new ApiException(ErrorCode.RATE_LIMITED, retryAfter, List.of());
    }

    public ErrorCode code() {
        return code;
    }

    public Optional<Duration> retryAfter() {
        return Optional.ofNullable(retryAfter);
    }

    public List<FieldError> fieldErrors() {
        return fieldErrors;
    }

    public record FieldError(String field, String message) {}
}
