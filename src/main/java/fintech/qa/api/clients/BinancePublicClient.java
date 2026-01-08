package fintech.qa.api.clients;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fintech.qa.api.base.BaseApiClient;
import fintech.qa.api.models.market.Ticker;
import fintech.qa.config.TestConfig;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Binance Public API client.
 * No authentication required for public endpoints.
 *
 * Docs: https://binance-docs.github.io/apidocs/spot/en/
 */
@Slf4j
public class BinancePublicClient extends BaseApiClient {

    public BinancePublicClient(TestConfig testConfig, ObjectMapper objectMapper) {
        super(testConfig.getApi().getBinanceBaseUrl(), objectMapper);
    }

    /**
     * Get 24hr ticker price change statistics.
     *
     * @param symbol Trading pair (e.g., BTCUSDT)
     */
    @Step("Get 24hr ticker for {symbol}")
    public Ticker get24hrTicker(String symbol) {
        log.info("Getting 24hr ticker for {}", symbol);

        var response = get("/ticker/24hr", Map.of("symbol", symbol));
        return parseResponse(response, Ticker.class);
    }

    /**
     * Get current price for a symbol.
     *
     * @param symbol Trading pair (e.g., BTCUSDT)
     */
    @Step("Get price for {symbol}")
    public BigDecimal getPrice(String symbol) {
        log.info("Getting price for {}", symbol);

        var response = get("/ticker/price", Map.of("symbol", symbol));
        Map<String, String> result = parseResponse(response, new TypeReference<>() {});

        return new BigDecimal(result.get("price"));
    }

    /**
     * Get all prices.
     */
    @Step("Get all prices")
    public List<Map<String, String>> getAllPrices() {
        log.info("Getting all prices");

        var response = get("/ticker/price");

        try {
            return objectMapper.readValue(
                    response.asString(),
                    new TypeReference<>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse prices", e);
        }
    }

    /**
     * Get order book depth.
     *
     * @param symbol Trading pair
     * @param limit Number of entries (5, 10, 20, 50, 100, 500, 1000)
     */
    @Step("Get order book for {symbol}")
    public Map<String, Object> getOrderBook(String symbol, int limit) {
        log.info("Getting order book for {} with limit {}", symbol, limit);

        var response = get("/depth", Map.of(
                "symbol", symbol,
                "limit", limit
        ));

        try {
            return objectMapper.readValue(
                    response.asString(),
                    new TypeReference<>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse order book", e);
        }
    }

    /**
     * Get recent trades.
     *
     * @param symbol Trading pair
     * @param limit Number of trades (max 1000)
     */
    @Step("Get recent trades for {symbol}")
    public List<Map<String, Object>> getRecentTrades(String symbol, int limit) {
        log.info("Getting recent trades for {} with limit {}", symbol, limit);

        var response = get("/trades", Map.of(
                "symbol", symbol,
                "limit", limit
        ));

        try {
            return objectMapper.readValue(
                    response.asString(),
                    new TypeReference<>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse trades", e);
        }
    }

    /**
     * Get exchange info.
     */
    @Step("Get exchange info")
    public Map<String, Object> getExchangeInfo() {
        log.info("Getting exchange info");

        var response = get("/exchangeInfo");

        try {
            return objectMapper.readValue(
                    response.asString(),
                    new TypeReference<>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse exchange info", e);
        }
    }

    /**
     * Get server time.
     */
    @Step("Get server time")
    public long getServerTime() {
        var response = get("/time");
        Map<String, Long> result = parseResponse(response, new TypeReference<>() {});
        return result.get("serverTime");
    }

    /**
     * Check API connectivity.
     */
    @Step("Ping Binance API")
    public boolean ping() {
        try {
            var response = get("/ping");
            return response.getStatusCode() == 200;
        } catch (Exception e) {
            log.warn("Binance API ping failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Helper method for TypeReference parsing.
     */
    private <T> T parseResponse(io.restassured.response.Response response, TypeReference<T> typeRef) {
        try {
            return objectMapper.readValue(response.asString(), typeRef);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse response", e);
        }
    }
}