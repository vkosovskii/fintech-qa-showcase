package fintech.qa.core.utils;

import fintech.qa.core.exceptions.RetryExhaustedException;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

/**
 * Retry utility with exponential backoff for handling rate limits.
 *
 * FINTECH: Essential for API calls to exchanges with strict rate limits.
 */
@Slf4j
public final class RetryUtils {

    private RetryUtils() {
    }

    public static final RetryConfig DEFAULT_CONFIG = RetryConfig.builder()
            .maxAttempts(3)
            .initialDelay(Duration.ofMillis(1000))
            .maxDelay(Duration.ofSeconds(30))
            .multiplier(2.0)
            .jitterFactor(0.1)
            .build();

    public static final RetryConfig RATE_LIMIT_CONFIG = RetryConfig.builder()
            .maxAttempts(5)
            .initialDelay(Duration.ofSeconds(1))
            .maxDelay(Duration.ofMinutes(2))
            .multiplier(2.0)
            .jitterFactor(0.2)
            .build();

    /**
     * Execute action with default retry configuration.
     */
    public static <T> T execute(Callable<T> action) {
        return execute(action, DEFAULT_CONFIG, e -> true);
    }

    /**
     * Execute action with custom retry configuration.
     */
    public static <T> T execute(Callable<T> action, RetryConfig config) {
        return execute(action, config, e -> true);
    }

    /**
     * Execute action with custom config and exception filter.
     */
    public static <T> T execute(Callable<T> action, RetryConfig config,
                                Predicate<Exception> shouldRetry) {

        int attempt = 0;
        Exception lastException = null;
        long delay = config.getInitialDelay().toMillis();

        while (attempt < config.getMaxAttempts()) {
            attempt++;

            try {
                log.debug("Executing action, attempt {} of {}", attempt, config.getMaxAttempts());
                return action.call();

            } catch (Exception e) {
                lastException = e;

                if (!shouldRetry.test(e)) {
                    log.warn("Non-retryable exception: {}", e.getMessage());
                    throw new RuntimeException(e);
                }

                if (attempt >= config.getMaxAttempts()) {
                    log.error("All {} attempts exhausted", config.getMaxAttempts());
                    break;
                }

                long jitter = (long) (delay * config.getJitterFactor() * (Math.random() - 0.5) * 2);
                long sleepTime = Math.min(delay + jitter, config.getMaxDelay().toMillis());

                log.warn("Attempt {} failed: {}. Retrying in {} ms...",
                        attempt, e.getMessage(), sleepTime);

                sleep(sleepTime);
                delay = (long) (delay * config.getMultiplier());
            }
        }

        throw new RetryExhaustedException(
                String.format("Action failed after %d attempts", config.getMaxAttempts()),
                lastException
        );
    }

    /**
     * Execute runnable action (void return).
     */
    public static void executeVoid(Runnable action) {
        execute(() -> {
            action.run();
            return null;
        }, DEFAULT_CONFIG, e -> true);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Retry interrupted", e);
        }
    }

    @Data
    @Builder
    public static class RetryConfig {
        @Builder.Default
        private int maxAttempts = 3;

        @Builder.Default
        private Duration initialDelay = Duration.ofMillis(1000);

        @Builder.Default
        private Duration maxDelay = Duration.ofSeconds(30);

        @Builder.Default
        private double multiplier = 2.0;

        @Builder.Default
        private double jitterFactor = 0.1;
    }
}