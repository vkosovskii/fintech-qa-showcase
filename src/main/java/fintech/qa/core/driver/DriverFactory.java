package fintech.qa.core.driver;

import fintech.qa.config.TestConfig;
import fintech.qa.core.driver.PlatformDriver.PlatformType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory for creating platform-specific drivers.
 * Implements Factory Pattern with thread-safe driver management.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DriverFactory {

    private final TestConfig testConfig;

    // Thread-local driver storage for parallel test execution
    private final ThreadLocal<PlatformDriver> currentDriver = new ThreadLocal<>();

    // Cache for reusable drivers
    private final Map<String, PlatformDriver> driverCache = new ConcurrentHashMap<>();

    /**
     * Create a new driver for specified platform.
     */
    public PlatformDriver createDriver(PlatformType platformType) {
        log.info("Creating driver for platform: {}", platformType);

        PlatformDriver driver = switch (platformType) {
            case WEB_CHROMIUM, WEB_FIREFOX, WEB_WEBKIT ->
                    new PlaywrightDriver(testConfig, platformType);
            case ANDROID, IOS ->
                    new MobileDriver(testConfig, platformType);
        };

        currentDriver.set(driver);
        return driver;
    }

    /**
     * Create default web driver (Chromium).
     */
    public PlatformDriver createWebDriver() {
        return createDriver(PlatformType.WEB_CHROMIUM);
    }

    /**
     * Create Android driver.
     */
    public PlatformDriver createAndroidDriver() {
        return createDriver(PlatformType.ANDROID);
    }

    /**
     * Create iOS driver.
     */
    public PlatformDriver createIOSDriver() {
        return createDriver(PlatformType.IOS);
    }

    /**
     * Get current thread's driver.
     */
    public PlatformDriver getCurrentDriver() {
        return currentDriver.get();
    }

    /**
     * Close current thread's driver.
     */
    public void closeCurrentDriver() {
        PlatformDriver driver = currentDriver.get();
        if (driver != null) {
            log.info("Closing current driver: {}", driver.getPlatformType());
            driver.quit();
            currentDriver.remove();
        }
    }

    /**
     * Close all cached drivers.
     */
    public void closeAllDrivers() {
        log.info("Closing all cached drivers");
        driverCache.values().forEach(PlatformDriver::quit);
        driverCache.clear();
        closeCurrentDriver();
    }

    /**
     * Get Playwright driver cast for advanced operations.
     */
    public PlaywrightDriver getPlaywrightDriver() {
        PlatformDriver driver = getCurrentDriver();
        if (driver instanceof PlaywrightDriver playwrightDriver) {
            return playwrightDriver;
        }
        throw new ClassCastException("Current driver is not a Playwright driver");
    }

    /**
     * Get Mobile driver cast for advanced operations.
     */
    public MobileDriver getMobileDriver() {
        PlatformDriver driver = getCurrentDriver();
        if (driver instanceof MobileDriver mobileDriver) {
            return mobileDriver;
        }
        throw new ClassCastException("Current driver is not a Mobile driver");
    }
}