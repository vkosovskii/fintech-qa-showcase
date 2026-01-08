package fintech.qa.api.clients;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fintech.qa.api.base.BaseApiClient;
import fintech.qa.api.models.market.CoinPrice;
import fintech.qa.config.TestConfig;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * CoinGecko API client for cryptocurrency market data.
 * Free API, no authentication required.
 *
 * Docs: https://www.coingecko.com/en/api/documentation
 */
@Slf4j
public class CoinGeckoClient extends BaseApiClient {

    public CoinGeckoClient(TestConfig testConfig, ObjectMapper objectMapper) {
        super(testConfig.getApi().getCoinGeckoBaseUrl(), objectMapper);
    }

    /**
     * Get simple price for coins.
     *
     * @param coinIds Comma-separated coin IDs (bitcoin,ethereum)
     * @param vsCurrencies Comma-separated currencies (usd,eur)
     * @return Map of coin prices
     */
    @Step("Get price for {coinIds} in {vsCurrencies}")
    public Map<String, Map<String, BigDecimal>> getSimplePrice(String coinIds, String vsCurrencies) {
        log.info("Getting price for {} in {}", coinIds, vsCurrencies);

        var response = get("/simple/price", Map.of(
                "ids", coinIds,
                "vs_currencies", vsCurrencies,
                "include_24hr_change", "true",
                "include_last_updated_at", "true"
        ));

        try {
            return objectMapper.readValue(
                    response.asString(),
                    new TypeReference<>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse price response", e);
        }
    }

    /**
     * Get Bitcoin price in USD.
     */
    @Step("Get Bitcoin price in USD")
    public BigDecimal getBitcoinPrice() {
        var prices = getSimplePrice("bitcoin", "usd");
        return prices.get("bitcoin").get("usd");
    }

    /**
     * Get Ethereum price in USD.
     */
    @Step("Get Ethereum price in USD")
    public BigDecimal getEthereumPrice() {
        var prices = getSimplePrice("ethereum", "usd");
        return prices.get("ethereum").get("usd");
    }

    /**
     * Get list of all supported coins.
     */
    @Step("Get coins list")
    public List<CoinPrice> getCoinsList() {
        log.info("Getting coins list");

        var response = get("/coins/list");

        try {
            return objectMapper.readValue(
                    response.asString(),
                    new TypeReference<>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse coins list", e);
        }
    }

    /**
     * Get market data for top coins.
     *
     * @param vsCurrency Target currency
     * @param perPage Number of results
     * @param page Page number
     */
    @Step("Get markets data")
    public List<Map<String, Object>> getMarkets(String vsCurrency, int perPage, int page) {
        log.info("Getting markets data for {} (page {}, perPage {})", vsCurrency, page, perPage);

        var response = get("/coins/markets", Map.of(
                "vs_currency", vsCurrency,
                "order", "market_cap_desc",
                "per_page", perPage,
                "page", page,
                "sparkline", false
        ));

        try {
            return objectMapper.readValue(
                    response.asString(),
                    new TypeReference<>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse markets response", e);
        }
    }

    /**
     * Get top 10 coins by market cap.
     */
    @Step("Get top 10 coins")
    public List<Map<String, Object>> getTop10Coins() {
        return getMarkets("usd", 10, 1);
    }

    /**
     * Ping API to check availability.
     */
    @Step("Ping CoinGecko API")
    public boolean ping() {
        try {
            var response = get("/ping");
            return response.getStatusCode() == 200;
        } catch (Exception e) {
            log.warn("CoinGecko API ping failed: {}", e.getMessage());
            return false;
        }
    }
}