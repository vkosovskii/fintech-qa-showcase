package fintech.qa.base;

import fintech.qa.core.driver.DriverFactory;
import fintech.qa.core.driver.PlatformDriver;
import fintech.qa.ui.web.pages.LoginPage;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.springframework.beans.factory.annotation.Autowired;

import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;

/**
 * Base class for UI tests.
 * Manages driver lifecycle.
 */
@Slf4j
public abstract class BaseUiTest extends BaseTest {

    @Autowired
    protected DriverFactory driverFactory;

    protected PlatformDriver driver;

    @BeforeEach
    void uiSetUp(TestInfo testInfo) {
        Allure.feature("UI Testing");

        log.info("Creating web driver");
        driver = driverFactory.createWebDriver();

        log.debug("UI test setup complete");
    }

    @AfterEach
    void uiTearDown(TestInfo testInfo) {
        if (driver != null) {
            // Take screenshot on failure
            if (testConfig.getUi().isScreenshotOnFailure()) {
                try {
                    byte[] screenshot = driver.takeScreenshot();
                    Allure.addAttachment(
                            "Final Screenshot",
                            "image/png",
                            new ByteArrayInputStream(screenshot),
                            ".png"
                    );
                } catch (Exception e) {
                    log.warn("Failed to take screenshot: {}", e.getMessage());
                }
            }

            log.info("Closing web driver");
            driverFactory.closeCurrentDriver();
        }
    }

    /**
     * Navigate to base URL and return login page.
     */
    protected LoginPage openLoginPage() {
        String baseUrl = testConfig.getUi().getBaseUrl();
        log.info("Opening login page: {}", baseUrl);
        driver.navigate(baseUrl);
        return driver.getPage(LoginPage.class);
    }

    /**
     * Get base URL from config.
     */
    protected String getBaseUrl() {
        return testConfig.getUi().getBaseUrl();
    }
}