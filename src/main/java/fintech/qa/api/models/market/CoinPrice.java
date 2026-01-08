package fintech.qa.api.models.market;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * CoinGecko coin info model.
 * Represents basic coin information from /coins/list endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoinPrice {

    @JsonProperty("id")
    private String id;

    @JsonProperty("symbol")
    private String symbol;

    @JsonProperty("name")
    private String name;

    /**
     * Check if this is Bitcoin.
     */
    public boolean isBitcoin() {
        return "bitcoin".equalsIgnoreCase(id);
    }

    /**
     * Check if this is Ethereum.
     */
    public boolean isEthereum() {
        return "ethereum".equalsIgnoreCase(id);
    }

    /**
     * Check if symbol matches (case-insensitive).
     */
    public boolean hasSymbol(String symbol) {
        return this.symbol != null && this.symbol.equalsIgnoreCase(symbol);
    }
}