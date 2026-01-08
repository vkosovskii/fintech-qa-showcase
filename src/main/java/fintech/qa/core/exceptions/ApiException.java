package fintech.qa.core.exceptions;

import lombok.Getter;

/**
 * Exception for API-related errors.
 * Fintech-specific: includes rate limiting detection.
 */
@Getter
public class ApiException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public ApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = null;
    }

    public ApiException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public ApiException(String message, int statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.responseBody = null;
    }

    public boolean isRateLimited() {
        return statusCode == 429;
    }

    public boolean isServerError() {
        return statusCode >= 500;
    }

    public boolean isClientError() {
        return statusCode >= 400 && statusCode < 500;
    }

    public boolean isRetryable() {
        return isRateLimited() || isServerError();
    }
}