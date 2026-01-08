package fintech.qa.api.matchers;

import fintech.qa.core.utils.BigDecimalUtils;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;

import java.math.BigDecimal;

/**
 * Custom Hamcrest matchers for financial assertions.
 *
 * FINTECH CRITICAL: Standard assertEquals fails for BigDecimal
 * due to scale differences (1.00 != 1.0). Use these matchers instead.
 */
public final class FinancialMatchers {

    private FinancialMatchers() {
    }

    /**
     * Match BigDecimal with epsilon tolerance.
     *
     * Usage: assertThat(actual, closeTo(expected, "0.00000001"));
     */
    public static Matcher<BigDecimal> closeTo(BigDecimal expected, String epsilon) {
        return closeTo(expected, new BigDecimal(epsilon));
    }

    /**
     * Match BigDecimal with epsilon tolerance.
     */
    public static Matcher<BigDecimal> closeTo(BigDecimal expected, BigDecimal epsilon) {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(BigDecimal actual) {
                return BigDecimalUtils.isCloseTo(actual, expected, epsilon);
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("a BigDecimal within ")
                        .appendValue(epsilon)
                        .appendText(" of ")
                        .appendValue(expected);
            }

            @Override
            protected void describeMismatchSafely(BigDecimal actual, Description description) {
                description.appendText("was ").appendValue(actual)
                        .appendText(" (difference: ")
                        .appendValue(actual.subtract(expected).abs())
                        .appendText(")");
            }
        };
    }

    /**
     * Match BigDecimal with default crypto precision (8 decimals).
     */
    public static Matcher<BigDecimal> closeToCrypto(BigDecimal expected) {
        return closeTo(expected, BigDecimalUtils.DEFAULT_EPSILON);
    }

    /**
     * Match BigDecimal with fiat precision (0.01).
     */
    public static Matcher<BigDecimal> closeToFiat(BigDecimal expected) {
        return closeTo(expected, new BigDecimal("0.01"));
    }

    /**
     * Match positive BigDecimal.
     */
    public static Matcher<BigDecimal> isPositive() {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(BigDecimal value) {
                return BigDecimalUtils.isPositive(value);
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("a positive BigDecimal");
            }

            @Override
            protected void describeMismatchSafely(BigDecimal value, Description description) {
                description.appendText("was ").appendValue(value);
            }
        };
    }

    /**
     * Match negative BigDecimal.
     */
    public static Matcher<BigDecimal> isNegative() {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(BigDecimal value) {
                return value != null && value.compareTo(BigDecimal.ZERO) < 0;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("a negative BigDecimal");
            }
        };
    }

    /**
     * Match zero BigDecimal.
     */
    public static Matcher<BigDecimal> isZero() {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(BigDecimal value) {
                return value != null && value.compareTo(BigDecimal.ZERO) == 0;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("zero");
            }
        };
    }

    /**
     * Match BigDecimal greater than value.
     */
    public static Matcher<BigDecimal> greaterThan(BigDecimal expected) {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(BigDecimal actual) {
                return actual != null && actual.compareTo(expected) > 0;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("a BigDecimal greater than ").appendValue(expected);
            }
        };
    }

    /**
     * Match BigDecimal less than value.
     */
    public static Matcher<BigDecimal> lessThan(BigDecimal expected) {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(BigDecimal actual) {
                return actual != null && actual.compareTo(expected) < 0;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("a BigDecimal less than ").appendValue(expected);
            }
        };
    }

    /**
     * Match BigDecimal in range [min, max] inclusive.
     */
    public static Matcher<BigDecimal> inRange(BigDecimal min, BigDecimal max) {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(BigDecimal actual) {
                return actual != null &&
                        actual.compareTo(min) >= 0 &&
                        actual.compareTo(max) <= 0;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("a BigDecimal between ")
                        .appendValue(min)
                        .appendText(" and ")
                        .appendValue(max);
            }
        };
    }

    /**
     * Match percentage change within tolerance.
     * Useful for price change assertions.
     */
    public static Matcher<BigDecimal> percentageChangeWithin(
            BigDecimal oldValue, BigDecimal expectedPercent, BigDecimal tolerancePercent) {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(BigDecimal newValue) {
                BigDecimal actualChange = BigDecimalUtils.percentageChange(oldValue, newValue);
                BigDecimal diff = actualChange.subtract(expectedPercent).abs();
                return diff.compareTo(tolerancePercent) <= 0;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("percentage change of ")
                        .appendValue(expectedPercent)
                        .appendText("% (±")
                        .appendValue(tolerancePercent)
                        .appendText("%) from ")
                        .appendValue(oldValue);
            }
        };
    }
}