package fintech.qa.api.models.market;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;

/**
 * Binance 24hr ticker model.
 * Represents price change statistics for a trading pair.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Ticker {

    @JsonProperty("symbol")
    private String symbol;

    @JsonProperty("priceChange")
    private BigDecimal priceChange;

    @JsonProperty("priceChangePercent")
    private BigDecimal priceChangePercent;

    @JsonProperty("weightedAvgPrice")
    private BigDecimal weightedAvgPrice;

    @JsonProperty("prevClosePrice")
    private BigDecimal prevClosePrice;

    @JsonProperty("lastPrice")
    private BigDecimal lastPrice;

    @JsonProperty("bidPrice")
    private BigDecimal bidPrice;

    @JsonProperty("bidQty")
    private BigDecimal bidQty;

    @JsonProperty("askPrice")
    private BigDecimal askPrice;

    @JsonProperty("askQty")
    private BigDecimal askQty;

    @JsonProperty("openPrice")
    private BigDecimal openPrice;

    @JsonProperty("highPrice")
    private BigDecimal highPrice;

    @JsonProperty("lowPrice")
    private BigDecimal lowPrice;

    @JsonProperty("volume")
    private BigDecimal volume;

    @JsonProperty("quoteVolume")
    private BigDecimal quoteVolume;

    @JsonProperty("openTime")
    private Long openTime;

    @JsonProperty("closeTime")
    private Long closeTime;

    @JsonProperty("count")
    private Long tradeCount;

    /**
     * Check if price increased in last 24h.
     */
    public boolean isPriceUp() {
        return priceChange != null && priceChange.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if price decreased in last 24h.
     */
    public boolean isPriceDown() {
        return priceChange != null && priceChange.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Get spread between bid and ask.
     */
    public BigDecimal getSpread() {
        if (askPrice != null && bidPrice != null) {
            return askPrice.subtract(bidPrice);
        }
        return BigDecimal.ZERO;
    }
}