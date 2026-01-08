package fintech.qa.base;

import fintech.qa.api.clients.BinancePublicClient;
import fintech.qa.api.clients.CoinGeckoClient;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.springframework.beans.factory.annotation.Autowired;

import lombok.extern.slf4j.Slf4j;

/**
 * Base class for API tests.
 * Provides access to API clients.
 */
@Slf4j
public abstract class BaseApiTest extends BaseTest {

    @Autowired
    protected CoinGeckoClient coinGeckoClient;

    @Autowired
    protected BinancePublicClient binanceClient;

    @BeforeEach
    void apiSetUp(TestInfo testInfo) {
        Allure.feature("API Testing");
        log.debug("API test setup complete");
    }
}