package fintech.qa.core.driver;

import fintech.qa.config.TestConfig;
import fintech.qa.ui.base.BasePage;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.OutputType;

import java.lang.reflect.Constructor;
import java.net.URL;
import java.time.Duration;

/**
 * Mobile driver implementation for Android and iOS testing.
 * Uses Appium for cross-platform mobile automation.
 *
 * Note: This is an architectural demonstration.
 * For real mobile testing, configure Appium server and device/emulator.
 */
@Slf4j
public class MobileDriver implements PlatformDriver {

    @Getter
    private final AppiumDriver driver;
    private final PlatformType platformType;
    private final TestConfig testConfig;

    public MobileDriver(TestConfig testConfig, PlatformType platformType) {
        this.testConfig = testConfig;
        this.platformType = platformType;

        log.info("Initializing Mobile driver for platform: {}", platformType);

        this.driver = createDriver(platformType);

        if (driver != null) {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            log.info("Mobile driver initialized successfully");
        }
    }

    private AppiumDriver createDriver(PlatformType type) {
        try {
            return switch (type) {
                case ANDROID -> createAndroidDriver();
                case IOS -> createIOSDriver();
                default -> throw new IllegalArgumentException("Unsupported mobile platform: " + type);
            };
        } catch (Exception e) {
            log.warn("Failed to create mobile driver (expected in demo mode): {}", e.getMessage());
            return null;
        }
    }

    private AndroidDriver createAndroidDriver() throws Exception {
        TestConfig.Mobile.Android config = testConfig.getMobile().getAndroid();

        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setPlatformVersion(config.getPlatformVersion())
                .setDeviceName(config.getDeviceName())
                .setAutomationName("UiAutomator2")
                .setNoReset(true);

        if (!config.getAppPackage().isEmpty()) {
            options.setAppPackage(config.getAppPackage());
            options.setAppActivity(config.getAppActivity());
        }

        return new AndroidDriver(new URL(config.getAppiumServerUrl()), options);
    }

    private IOSDriver createIOSDriver() throws Exception {
        TestConfig.Mobile.Ios config = testConfig.getMobile().getIos();

        XCUITestOptions options = new XCUITestOptions()
                .setPlatformName("iOS")
                .setPlatformVersion(config.getPlatformVersion())
                .setDeviceName(config.getDeviceName())
                .setAutomationName("XCUITest")
                .setNoReset(true);

        if (!config.getBundleId().isEmpty()) {
            options.setBundleId(config.getBundleId());
        }

        return new IOSDriver(new URL(config.getAppiumServerUrl()), options);
    }

    @Override
    public void navigate(String destination) {
        if (driver == null) {
            log.warn("Mobile driver not initialized. Skipping navigation to: {}", destination);
            return;
        }
        log.debug("Navigating to deep link: {}", destination);
        driver.get(destination);
    }

    @Override
    public <T extends BasePage> T getPage(Class<T> pageClass) {
        if (driver == null) {
            throw new IllegalStateException("Mobile driver not initialized");
        }

        try {
            Constructor<T> constructor = pageClass.getDeclaredConstructor(AppiumDriver.class);
            return constructor.newInstance(driver);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create mobile page object: " + pageClass.getName(), e);
        }
    }

    @Override
    public byte[] takeScreenshot() {
        if (driver == null) {
            return new byte[0];
        }
        return driver.getScreenshotAs(OutputType.BYTES);
    }

    @Override
    public String getCurrentLocation() {
        if (driver == null) {
            return "driver_not_initialized";
        }

        if (platformType == PlatformType.ANDROID) {
            return ((AndroidDriver) driver).currentActivity();
        }
        return driver.getCurrentUrl();
    }

    @Override
    public void waitForPageLoad(long timeoutMs) {
        if (driver == null) {
            return;
        }
        try {
            Thread.sleep(Math.min(timeoutMs, 2000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void quit() {
        log.info("Closing Mobile driver");
        if (driver != null) {
            driver.quit();
        }
    }

    @Override
    public boolean isActive() {
        if (driver == null) {
            return false;
        }
        try {
            driver.getSessionId();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public PlatformType getPlatformType() {
        return platformType;
    }
}