package fintech.qa.api.market;

import fintech.qa.api.models.market.Ticker;
import fintech.qa.base.BaseApiTest;
import fintech.qa.core.annotations.TestAnnotations.ApiTest;
import fintech.qa.core.annotations.TestAnnotations.SmokeTest;
import fintech.qa.data.providers.CurrencyPairProvider;
import fintech.qa.data.providers.CurrencyPairProvider.CurrencyPair;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static fintech.qa.api.matchers.FinancialMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Market data API tests.
 * Tests CoinGecko and Binance public APIs.
 */
@Feature("Market Data")
@DisplayName("Market Data API Tests")
class MarketDataTest extends BaseApiTest {

    @ApiTest
    @SmokeTest
    @Story("CoinGecko API")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("CoinGecko API should be available")
    @Description("Verify CoinGecko API is responding")
    void coinGeckoApiShouldBeAvailable() {
        boolean isAvailable = coinGeckoClient.ping();

        assertThat(isAvailable)
                .as("CoinGecko API should be available")
                .isTrue();
    }

    @ApiTest
    @SmokeTest
    @Story("Binance API")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Binance API should be available")
    @Description("Verify Binance API is responding")
    void binanceApiShouldBeAvailable() {
        boolean isAvailable = binanceClient.ping();

        assertThat(isAvailable)
                .as("Binance API should be available")
                .isTrue();
    }

    @ApiTest
    @Story("CoinGecko API")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get Bitcoin price from CoinGecko")
    @Description("Verify Bitcoin price is returned and positive")
    void shouldGetBitcoinPrice() {
        BigDecimal btcPrice = coinGeckoClient.getBitcoinPrice();

        assertThat(btcPrice, isPositive());
        assertThat(btcPrice, greaterThan(new BigDecimal("1000")));
    }

    @ApiTest
    @Story("CoinGecko API")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get Ethereum price from CoinGecko")
    @Description("Verify Ethereum price is returned and positive")
    void shouldGetEthereumPrice() {
        BigDecimal ethPrice = coinGeckoClient.getEthereumPrice();

        assertThat(ethPrice, isPositive());
        assertThat(ethPrice, greaterThan(new BigDecimal("100")));
    }

    @ApiTest
    @Story("CoinGecko API")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get top 10 coins by market cap")
    @Description("Verify top 10 coins list is returned")
    void shouldGetTop10Coins() {
        List<Map<String, Object>> top10 = coinGeckoClient.getTop10Coins();

        assertThat(top10)
                .as("Should return 10 coins")
                .hasSize(10);

        assertThat(top10.get(0))
                .as("First coin should have required fields")
                .containsKeys("id", "symbol", "name", "current_price", "market_cap");
    }

    @ApiTest
    @Story("Binance API")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Should get BTC/USDT ticker from Binance")
    @Description("Verify BTC/USDT ticker contains valid data")
    void shouldGetBtcUsdtTicker() {
        Ticker ticker = binanceClient.get24hrTicker("BTCUSDT");

        assertThat(ticker.getSymbol()).isEqualTo("BTCUSDT");
        assertThat(ticker.getLastPrice(), isPositive());
        assertThat(ticker.getVolume(), isPositive());
        assertThat(ticker.getHighPrice(), greaterThan(ticker.getLowPrice()));
    }

    @ApiTest
    @Story("Binance API")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get current price for symbol")
    @Description("Verify price endpoint returns valid price")
    void shouldGetCurrentPrice() {
        BigDecimal price = binanceClient.getPrice("ETHUSDT");

        assertThat(price, isPositive());
        assertThat(price, greaterThan(new BigDecimal("100")));
    }

    @ApiTest
    @Story("Binance API")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get order book")
    @Description("Verify order book contains bids and asks")
    void shouldGetOrderBook() {
        Map<String, Object> orderBook = binanceClient.getOrderBook("BTCUSDT", 10);

        assertThat(orderBook)
                .containsKeys("bids", "asks", "lastUpdateId");

        List<?> bids = (List<?>) orderBook.get("bids");
        List<?> asks = (List<?>) orderBook.get("asks");

        assertThat(bids).isNotEmpty();
        assertThat(asks).isNotEmpty();
    }

    @ApiTest
    @Story("Binance API")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get recent trades")
    @Description("Verify recent trades are returned")
    void shouldGetRecentTrades() {
        List<Map<String, Object>> trades = binanceClient.getRecentTrades("BTCUSDT", 10);

        assertThat(trades)
                .as("Should return trades")
                .hasSize(10);

        assertThat(trades.get(0))
                .containsKeys("id", "price", "qty", "time");
    }

    @ParameterizedTest(name = "Ticker for {0}")
    @ArgumentsSource(CurrencyPairProvider.MajorPairsProvider.class)
    @Story("Binance API")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get ticker for major pairs")
    @Description("Verify ticker works for all major currency pairs")
    void shouldGetTickerForMajorPairs(CurrencyPair pair) {
        Ticker ticker = binanceClient.get24hrTicker(pair.getSymbol());

        assertThat(ticker.getSymbol()).isEqualTo(pair.getSymbol());
        assertThat(ticker.getLastPrice(), isPositive());
    }

    @ApiTest
    @Story("Binance API")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Should validate server time")
    @Description("Verify server time is within reasonable range")
    void shouldValidateServerTime() {
        long serverTime = binanceClient.getServerTime();
        long localTime = System.currentTimeMillis();
        long diff = Math.abs(serverTime - localTime);

        assertThat(diff)
                .as("Server time should be within 5 seconds of local time")
                .isLessThan(5000);
    }
}