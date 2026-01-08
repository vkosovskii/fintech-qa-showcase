package fintech.qa.data.providers;

import lombok.Getter;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * Currency pair provider for parameterized tests.
 *
 * Usage:
 *   @ParameterizedTest
 *   @ArgumentsSource(CurrencyPairProvider.class)
 *   void testWithCurrencyPairs(CurrencyPair pair) { ... }
 */
public class CurrencyPairProvider implements ArgumentsProvider {

    @Override
    public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
        return CurrencyPair.getAllPairs().stream()
                .map(Arguments::of);
    }

    /**
     * Provide only major pairs.
     */
    public static class MajorPairsProvider implements ArgumentsProvider {
        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return CurrencyPair.getMajorPairs().stream()
                    .map(Arguments::of);
        }
    }

    /**
     * Provide only stablecoin pairs.
     */
    public static class StablecoinPairsProvider implements ArgumentsProvider {
        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return CurrencyPair.getStablecoinPairs().stream()
                    .map(Arguments::of);
        }
    }

    /**
     * Currency pair definition.
     */
    @Getter
    public enum CurrencyPair {

        // Major pairs
        BTC_USDT("BTCUSDT", "BTC", "USDT", true, false),
        ETH_USDT("ETHUSDT", "ETH", "USDT", true, false),
        BNB_USDT("BNBUSDT", "BNB", "USDT", true, false),
        XRP_USDT("XRPUSDT", "XRP", "USDT", true, false),
        SOL_USDT("SOLUSDT", "SOL", "USDT", true, false),
        ADA_USDT("ADAUSDT", "ADA", "USDT", true, false),

        // BTC pairs
        ETH_BTC("ETHBTC", "ETH", "BTC", true, false),
        BNB_BTC("BNBBTC", "BNB", "BTC", false, false),
        XRP_BTC("XRPBTC", "XRP", "BTC", false, false),

        // Stablecoin pairs
        USDC_USDT("USDCUSDT", "USDC", "USDT", false, true),
        BUSD_USDT("BUSDUSDT", "BUSD", "USDT", false, true),
        DAI_USDT("DAIUSDT", "DAI", "USDT", false, true);

        private final String symbol;
        private final String base;
        private final String quote;
        private final boolean major;
        private final boolean stablecoin;

        CurrencyPair(String symbol, String base, String quote, boolean major, boolean stablecoin) {
            this.symbol = symbol;
            this.base = base;
            this.quote = quote;
            this.major = major;
            this.stablecoin = stablecoin;
        }

        /**
         * Get all currency pairs.
         */
        public static List<CurrencyPair> getAllPairs() {
            return Arrays.asList(values());
        }

        /**
         * Get major trading pairs.
         */
        public static List<CurrencyPair> getMajorPairs() {
            return Arrays.stream(values())
                    .filter(CurrencyPair::isMajor)
                    .toList();
        }

        /**
         * Get stablecoin pairs.
         */
        public static List<CurrencyPair> getStablecoinPairs() {
            return Arrays.stream(values())
                    .filter(CurrencyPair::isStablecoin)
                    .toList();
        }

        /**
         * Get USDT pairs.
         */
        public static List<CurrencyPair> getUsdtPairs() {
            return Arrays.stream(values())
                    .filter(p -> "USDT".equals(p.getQuote()))
                    .toList();
        }

        /**
         * Get BTC pairs.
         */
        public static List<CurrencyPair> getBtcPairs() {
            return Arrays.stream(values())
                    .filter(p -> "BTC".equals(p.getQuote()))
                    .toList();
        }

        /**
         * Find pair by symbol.
         */
        public static CurrencyPair fromSymbol(String symbol) {
            return Arrays.stream(values())
                    .filter(p -> p.getSymbol().equals(symbol))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown pair: " + symbol));
        }

        @Override
        public String toString() {
            return symbol;
        }
    }
}