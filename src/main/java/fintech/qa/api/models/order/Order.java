package fintech.qa.api.models.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Order model for trading operations.
 * Demonstrates fintech domain modeling.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Order {

    @JsonProperty("orderId")
    private String orderId;

    @JsonProperty("clientOrderId")
    private String clientOrderId;

    @JsonProperty("idempotencyKey")
    private String idempotencyKey;

    @JsonProperty("symbol")
    private String symbol;

    @JsonProperty("side")
    private OrderSide side;

    @JsonProperty("type")
    private OrderType type;

    @JsonProperty("status")
    private OrderStatus status;

    @JsonProperty("quantity")
    private BigDecimal quantity;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("executedQty")
    private BigDecimal executedQty;

    @JsonProperty("cumulativeQuoteQty")
    private BigDecimal cumulativeQuoteQty;

    @JsonProperty("fee")
    private BigDecimal fee;

    @JsonProperty("feeCurrency")
    private String feeCurrency;

    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("updatedAt")
    private Instant updatedAt;

    /**
     * Calculate total order value.
     */
    public BigDecimal getTotalValue() {
        if (quantity != null && price != null) {
            return quantity.multiply(price);
        }
        return BigDecimal.ZERO;
    }

    /**
     * Check if order is fully filled.
     */
    public boolean isFullyFilled() {
        return status == OrderStatus.FILLED;
    }

    /**
     * Check if order is active.
     */
    public boolean isActive() {
        return status == OrderStatus.NEW || status == OrderStatus.PARTIALLY_FILLED;
    }

    /**
     * Check if order is terminal (completed/cancelled/rejected).
     */
    public boolean isTerminal() {
        return status == OrderStatus.FILLED ||
                status == OrderStatus.CANCELLED ||
                status == OrderStatus.REJECTED;
    }

    /**
     * Generate new idempotency key.
     */
    public static String generateIdempotencyKey() {
        return UUID.randomUUID().toString();
    }

    public enum OrderSide {
        BUY, SELL
    }

    public enum OrderType {
        MARKET, LIMIT, STOP_LOSS, STOP_LOSS_LIMIT, TAKE_PROFIT, TAKE_PROFIT_LIMIT
    }

    public enum OrderStatus {
        NEW, PARTIALLY_FILLED, FILLED, CANCELLED, PENDING_CANCEL, REJECTED, EXPIRED
    }
}