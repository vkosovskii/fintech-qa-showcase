package fintech.qa.core.annotations;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom test annotations for categorization and filtering.
 */
public final class TestAnnotations {

    private TestAnnotations() {
    }

    /**
     * Marks test as API test.
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Tag("api")
    @Test
    public @interface ApiTest {
    }

    /**
     * Marks test as UI test.
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Tag("ui")
    @Test
    public @interface UiTest {
    }

    /**
     * Marks test as contract test.
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Tag("contract")
    @Test
    public @interface ContractTest {
    }

    /**
     * Marks test as smoke test (critical path).
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Tag("smoke")
    @Test
    public @interface SmokeTest {
    }

    /**
     * Marks test as regression test.
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Tag("regression")
    @Test
    public @interface RegressionTest {
    }

    /**
     * Marks test as e2e (end-to-end) test.
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Tag("e2e")
    @Test
    public @interface E2ETest {
    }

    /**
     * Marks test as mobile test.
     */
    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Tag("mobile")
    @Test
    public @interface MobileTest {
    }

    /**
     * Platform type enum.
     */
    public enum PlatformType {
        WEB, ANDROID, IOS, API
    }

    /**
     * Severity levels for Allure reporting.
     */
    public enum SeverityLevel {
        BLOCKER, CRITICAL, NORMAL, MINOR, TRIVIAL
    }
}