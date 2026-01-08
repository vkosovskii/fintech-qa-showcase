package fintech.qa.core.utils;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utility class for financial calculations with BigDecimal.
 *
 * FINTECH CRITICAL: Always use BigDecimal for monetary values.
 * Never use double/float for financial calculations due to precision issues.
 */
public final class BigDecimalUtils {

    private BigDecimalUtils() {
    }

    /** Standard precision for crypto trading (8 decimal places). */
    public static final int CRYPTO_PRECISION = 8;

    /** Standard precision for fiat currency (2 decimal places). */
    public static final int FIAT_PRECISION = 2;

    /** Math context for high-precision calculations. */
    public static final MathContext HIGH_PRECISION = new MathContext(16, RoundingMode.HALF_UP);

    /** Default epsilon for comparison operations. */
    public static final BigDecimal DEFAULT_EPSILON = new BigDecimal("0.00000001");

    /**
     * Create BigDecimal from string with validation.
     */
    public static BigDecimal fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Value cannot be null or empty");
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid decimal value: " + value, e);
        }
    }

    /**
     * Safely convert double to BigDecimal using string representation.
     */
    public static BigDecimal fromDouble(double value) {
        return BigDecimal.valueOf(value);
    }

    /**
     * Compare two BigDecimals with epsilon tolerance.
     */
    public static boolean isCloseTo(BigDecimal a, BigDecimal b, BigDecimal epsilon) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.subtract(b).abs().compareTo(epsilon) <= 0;
    }

    /**
     * Compare two BigDecimals with default crypto precision epsilon.
     */
    public static boolean isCloseTo(BigDecimal a, BigDecimal b) {
        return isCloseTo(a, b, DEFAULT_EPSILON);
    }

    /**
     * Round to crypto precision (8 decimal places).
     */
    public static BigDecimal roundCrypto(BigDecimal value) {
        return round(value, CRYPTO_PRECISION);
    }

    /**
     * Round to fiat precision (2 decimal places).
     */
    public static BigDecimal roundFiat(BigDecimal value) {
        return round(value, FIAT_PRECISION);
    }

    /**
     * Round to specified precision with HALF_UP rounding.
     */
    public static BigDecimal round(BigDecimal value, int precision) {
        if (value == null) {
            return null;
        }
        return value.setScale(precision, RoundingMode.HALF_UP);
    }

    /**
     * Calculate percentage change between two values.
     * Formula: ((new - old) / old) * 100
     */
    public static BigDecimal percentageChange(BigDecimal oldValue, BigDecimal newValue) {
        if (oldValue == null || newValue == null || oldValue.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return newValue.subtract(oldValue)
                .divide(oldValue, HIGH_PRECISION)
                .multiply(BigDecimal.valueOf(100));
    }

    /**
     * Calculate total value from quantity and price.
     */
    public static BigDecimal calculateTotal(BigDecimal quantity, BigDecimal price) {
        return quantity.multiply(price, HIGH_PRECISION);
    }

    /**
     * Calculate fee amount.
     */
    public static BigDecimal calculateFee(BigDecimal amount, BigDecimal feeRate) {
        return amount.multiply(feeRate, HIGH_PRECISION)
                .setScale(CRYPTO_PRECISION, RoundingMode.UP);
    }

    /**
     * Check if value is positive.
     */
    public static boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if value is zero or null.
     */
    public static boolean isZeroOrNull(BigDecimal value) {
        return value == null || value.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Format as crypto value (8 decimals, strip trailing zeros).
     */
    public static String formatCrypto(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return value.setScale(CRYPTO_PRECISION, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }

    /**
     * Format as fiat value (2 decimals with thousands separator).
     */
    public static String formatFiat(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        return df.format(value);
    }

    /**
     * Get minimum of two values.
     */
    public static BigDecimal min(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) <= 0 ? a : b;
    }

    /**
     * Get maximum of two values.
     */
    public static BigDecimal max(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) >= 0 ? a : b;
    }
}