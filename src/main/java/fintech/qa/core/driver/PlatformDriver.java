package fintech.qa.core.driver;

import fintech.qa.ui.base.BasePage;

/**
 * Platform-agnostic driver interface.
 * Implements Strategy pattern for multi-platform testing.
 *
 * Supports: Web (Playwright), Android (Appium), iOS (Appium)
 */
public interface PlatformDriver {

    /**
     * Navigate to specified URL or deep link.
     *
     * @param destination URL for web, deep link for mobile
     */
    void navigate(String destination);

    /**
     * Get page object instance for current platform.
     * Uses Page Factory pattern internally.
     *
     * @param pageClass Page object class
     * @param <T>       Page type
     * @return Initialized page object
     */
    <T extends BasePage> T getPage(Class<T> pageClass);

    /**
     * Take screenshot of current screen.
     *
     * @return Screenshot as byte array
     */
    byte[] takeScreenshot();

    /**
     * Get current URL or activity.
     *
     * @return Current location
     */
    String getCurrentLocation();

    /**
     * Wait for page/screen to be fully loaded.
     *
     * @param timeoutMs Timeout in milliseconds
     */
    void waitForPageLoad(long timeoutMs);

    /**
     * Close driver and release resources.
     */
    void quit();

    /**
     * Check if driver is still active.
     *
     * @return true if driver session is active
     */
    boolean isActive();

    /**
     * Get platform type.
     *
     * @return Platform type enum
     */
    PlatformType getPlatformType();

    /**
     * Platform types supported by the framework.
     */
    enum PlatformType {
        WEB_CHROMIUM,
        WEB_FIREFOX,
        WEB_WEBKIT,
        ANDROID,
        IOS
    }
}