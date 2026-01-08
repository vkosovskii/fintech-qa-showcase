package fintech.qa.core.exceptions;

/**
 * Exception thrown when all retry attempts are exhausted.
 * Used for rate-limited API calls and transient failures.
 */
public class RetryExhaustedException extends RuntimeException {

    public RetryExhaustedException(String message) {
        super(message);
    }

    public RetryExhaustedException(String message, Throwable cause) {
        super(message, cause);
    }
}