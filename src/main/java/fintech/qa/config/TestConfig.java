package fintech.qa.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Main test configuration properties.
 * Loaded from application.yml based on active profile.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "test")
public class TestConfig {

    private Ui ui = new Ui();
    private Api api = new Api();
    private Mobile mobile = new Mobile();
    private Retry retry = new Retry();

    @Data
    public static class Ui {
        private String baseUrl = "https://www.saucedemo.com";
        private boolean headless = true;
        private int timeout = 30000;
        private String browser = "chromium";
        private boolean screenshotOnFailure = true;
    }

    @Data
    public static class Api {
        private String coinGeckoBaseUrl = "https://api.coingecko.com/api/v3";
        private String binanceBaseUrl = "https://api.binance.com/api/v3";
        private String reqresBaseUrl = "https://reqres.in/api";
        private int connectTimeout = 10000;
        private int readTimeout = 30000;
    }

    @Data
    public static class Mobile {
        private Android android = new Android();
        private Ios ios = new Ios();

        @Data
        public static class Android {
            private String appiumServerUrl = "http://localhost:4723";
            private String platformVersion = "13.0";
            private String deviceName = "Pixel_6_Pro";
            private String appPackage = "";
            private String appActivity = "";
        }

        @Data
        public static class Ios {
            private String appiumServerUrl = "http://localhost:4723";
            private String platformVersion = "17.0";
            private String deviceName = "iPhone 15 Pro";
            private String bundleId = "";
        }
    }

    @Data
    public static class Retry {
        private int maxAttempts = 3;
        private long initialBackoffMs = 1000;
        private double backoffMultiplier = 2.0;
        private long maxBackoffMs = 30000;
    }
}