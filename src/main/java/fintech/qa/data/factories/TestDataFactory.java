package fintech.qa.data.factories;

import fintech.qa.api.models.order.Order;
import fintech.qa.data.builders.OrderBuilder;
import fintech.qa.data.builders.UserBuilder;
import fintech.qa.data.builders.UserBuilder.User;
import net.datafaker.Faker;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Factory for creating test data.
 * Centralizes test data creation for consistency.
 *
 * Implements Factory pattern for test data generation.
 */
public final class TestDataFactory {

    private static final Faker faker = new Faker();

    private TestDataFactory() {
    }

    // ==================== USERS ====================

    /**
     * Create standard test user.
     */
    public static User createStandardUser() {
        return UserBuilder.randomUser()
                .verified()
                .build();
    }

    /**
     * Create verified trader user.
     */
    public static User createTrader() {
        return UserBuilder.randomUser()
                .asTrader()
                .verified()
                .kycCompleted()
                .build();
    }

    /**
     * Create admin user.
     */
    public static User createAdmin() {
        return UserBuilder.randomUser()
                .asAdmin()
                .verified()
                .kycCompleted()
                .build();
    }

    /**
     * Create unverified user.
     */
    public static User createUnverifiedUser() {
        return UserBuilder.randomUser()
                .verified(false)
                .build();
    }

    /**
     * Create multiple users.
     */
    public static List<User> createUsers(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> createStandardUser())
                .collect(Collectors.toList());
    }

    // ==================== ORDERS ====================

    /**
     * Create BTC buy order.
     */
    public static Order createBtcBuyOrder(String quantity, String price) {
        return OrderBuilder.buy()
                .btcUsdt()
                .quantity(quantity)
                .limitPrice(price)
                .withIdempotencyKey()
                .build();
    }

    /**
     * Create BTC sell order.
     */
    public static Order createBtcSellOrder(String quantity, String price) {
        return OrderBuilder.sell()
                .btcUsdt()
                .quantity(quantity)
                .limitPrice(price)
                .withIdempotencyKey()
                .build();
    }

    /**
     * Create ETH buy order.
     */
    public static Order createEthBuyOrder(String quantity, String price) {
        return OrderBuilder.buy()
                .ethUsdt()
                .quantity(quantity)
                .limitPrice(price)
                .withIdempotencyKey()
                .build();
    }

    /**
     * Create market buy order.
     */
    public static Order createMarketBuyOrder(String symbol, String quantity) {
        return OrderBuilder.buy()
                .symbol(symbol)
                .quantity(quantity)
                .market()
                .withIdempotencyKey()
                .build();
    }

    /**
     * Create market sell order.
     */
    public static Order createMarketSellOrder(String symbol, String quantity) {
        return OrderBuilder.sell()
                .symbol(symbol)
                .quantity(quantity)
                .market()
                .withIdempotencyKey()
                .build();
    }

    /**
     * Create random order for testing.
     */
    public static Order createRandomOrder() {
        String[] symbols = {"BTCUSDT", "ETHUSDT", "BNBUSDT", "XRPUSDT"};
        String symbol = symbols[faker.random().nextInt(symbols.length)];

        return OrderBuilder.anOrder()
                .symbol(symbol)
                .side(faker.random().nextBoolean() ? Order.OrderSide.BUY : Order.OrderSide.SELL)
                .quantity(String.valueOf(faker.number().randomDouble(4, 0, 1)))
                .price(String.valueOf(faker.number().randomDouble(2, 100, 50000)))
                .withIdempotencyKey()
                .build();
    }

    // ==================== AMOUNTS ====================

    /**
     * Create random crypto amount.
     */
    public static BigDecimal randomCryptoAmount() {
        return BigDecimal.valueOf(faker.number().randomDouble(8, 0, 10));
    }

    /**
     * Create random fiat amount.
     */
    public static BigDecimal randomFiatAmount() {
        return BigDecimal.valueOf(faker.number().randomDouble(2, 10, 10000));
    }

    /**
     * Create random price.
     */
    public static BigDecimal randomPrice(int min, int max) {
        return BigDecimal.valueOf(faker.number().randomDouble(2, min, max));
    }

    // ==================== STRINGS ====================

    /**
     * Generate random email.
     */
    public static String randomEmail() {
        return faker.internet().emailAddress();
    }

    /**
     * Generate random wallet address (mock).
     */
    public static String randomWalletAddress() {
        return "0x" + faker.regexify("[a-fA-F0-9]{40}");
    }

    /**
     * Generate random transaction hash (mock).
     */
    public static String randomTxHash() {
        return "0x" + faker.regexify("[a-fA-F0-9]{64}");
    }

    /**
     * Generate random idempotency key.
     */
    public static String randomIdempotencyKey() {
        return Order.generateIdempotencyKey();
    }
}