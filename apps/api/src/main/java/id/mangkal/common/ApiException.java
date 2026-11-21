package id.mangkal.common;

public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ErrorCode code;

    public ApiException(ErrorCode code) {
        super(code.name());
        this.code = code;
    }

    public static ApiException notImplemented() {
        return new ApiException(ErrorCode.NOT_IMPLEMENTED);
    }

    public ErrorCode code() {
        return code;
    }
}
