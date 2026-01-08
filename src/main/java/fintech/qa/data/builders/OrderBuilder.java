package fintech.qa.data.builders;

import fintech.qa.api.models.order.Order;
import fintech.qa.api.models.order.Order.OrderSide;
import fintech.qa.api.models.order.Order.OrderStatus;
import fintech.qa.api.models.order.Order.OrderType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Builder for Order objects with fluent API.
 * Demonstrates Builder pattern for test data creation.
 *
 * Usage:
 *   Order order = OrderBuilder.buy()
 *       .symbol("BTCUSDT")
 *       .quantity("0.001")
 *       .limitPrice("45000.00")
 *       .withIdempotencyKey()
 *       .build();
 */
public class OrderBuilder {

    private String orderId;
    private String clientOrderId;
    private String idempotencyKey;
    private String symbol = "BTCUSDT";
    private OrderSide side = OrderSide.BUY;
    private OrderType type = OrderType.LIMIT;
    private OrderStatus status = OrderStatus.NEW;
    private BigDecimal quantity = new BigDecimal("0.001");
    private BigDecimal price;
    private BigDecimal executedQty = BigDecimal.ZERO;
    private BigDecimal fee;
    private String feeCurrency;
    private Instant createdAt;
    private Instant updatedAt;

    private OrderBuilder() {
    }

    /**
     * Create builder for BUY order.
     */
    public static OrderBuilder buy() {
        return new OrderBuilder().side(OrderSide.BUY);
    }

    /**
     * Create builder for SELL order.
     */
    public static OrderBuilder sell() {
        return new OrderBuilder().side(OrderSide.SELL);
    }

    /**
     * Create builder with default values.
     */
    public static OrderBuilder anOrder() {
        return new OrderBuilder();
    }

    public OrderBuilder orderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public OrderBuilder clientOrderId(String clientOrderId) {
        this.clientOrderId = clientOrderId;
        return this;
    }

    public OrderBuilder idempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
        return this;
    }

    /**
     * Generate random idempotency key.
     */
    public OrderBuilder withIdempotencyKey() {
        this.idempotencyKey = UUID.randomUUID().toString();
        return this;
    }

    public OrderBuilder symbol(String symbol) {
        this.symbol = symbol;
        return this;
    }

    /**
     * Set symbol to BTC/USDT.
     */
    public OrderBuilder btcUsdt() {
        this.symbol = "BTCUSDT";
        return this;
    }

    /**
     * Set symbol to ETH/USDT.
     */
    public OrderBuilder ethUsdt() {
        this.symbol = "ETHUSDT";
        return this;
    }

    public OrderBuilder side(OrderSide side) {
        this.side = side;
        return this;
    }

    public OrderBuilder type(OrderType type) {
        this.type = type;
        return this;
    }

    /**
     * Set as MARKET order.
     */
    public OrderBuilder market() {
        this.type = OrderType.MARKET;
        return this;
    }

    /**
     * Set as LIMIT order.
     */
    public OrderBuilder limit() {
        this.type = OrderType.LIMIT;
        return this;
    }

    public OrderBuilder status(OrderStatus status) {
        this.status = status;
        return this;
    }

    public OrderBuilder quantity(String quantity) {
        this.quantity = new BigDecimal(quantity);
        return this;
    }

    public OrderBuilder quantity(BigDecimal quantity) {
        this.quantity = quantity;
        return this;
    }

    public OrderBuilder price(String price) {
        this.price = new BigDecimal(price);
        return this;
    }

    public OrderBuilder price(BigDecimal price) {
        this.price = price;
        return this;
    }

    /**
     * Alias for limit price.
     */
    public OrderBuilder limitPrice(String price) {
        return price(price);
    }

    public OrderBuilder executedQty(BigDecimal executedQty) {
        this.executedQty = executedQty;
        return this;
    }

    public OrderBuilder fee(String fee, String currency) {
        this.fee = new BigDecimal(fee);
        this.feeCurrency = currency;
        return this;
    }

    public OrderBuilder createdAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public OrderBuilder createdNow() {
        this.createdAt = Instant.now();
        return this;
    }

    /**
     * Build the Order object.
     */
    public Order build() {
        return Order.builder()
                .orderId(orderId != null ? orderId : UUID.randomUUID().toString())
                .clientOrderId(clientOrderId)
                .idempotencyKey(idempotencyKey)
                .symbol(symbol)
                .side(side)
                .type(type)
                .status(status)
                .quantity(quantity)
                .price(price)
                .executedQty(executedQty)
                .fee(fee)
                .feeCurrency(feeCurrency)
                .createdAt(createdAt != null ? createdAt : Instant.now())
                .updatedAt(updatedAt)
                .build();
    }
}