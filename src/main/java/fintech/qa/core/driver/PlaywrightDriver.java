package fintech.qa.core.driver;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import fintech.qa.config.TestConfig;
import fintech.qa.ui.base.BasePage;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Constructor;

/**
 * Playwright-based driver implementation for web testing.
 * Supports Chromium, Firefox, and WebKit browsers.
 */
@Slf4j
public class PlaywrightDriver implements PlatformDriver {

    private final Playwright playwright;
    private final Browser browser;
    /**
     * -- GETTER --
     * Get browser context for cookie/storage manipulation.
     */
    @Getter
    private final BrowserContext context;
    @Getter
    private final Page page;
    private final PlatformType platformType;
    private final TestConfig.Ui uiConfig;

    public PlaywrightDriver(TestConfig testConfig, PlatformType platformType) {
        this.uiConfig = testConfig.getUi();
        this.platformType = platformType;

        log.info("Initializing Playwright driver for platform: {}", platformType);

        this.playwright = Playwright.create();
        this.browser = createBrowser(platformType);
        this.context = createContext();
        this.page = context.newPage();

        page.setDefaultTimeout(uiConfig.getTimeout());

        log.info("Playwright driver initialized successfully");
    }

    private Browser createBrowser(PlatformType type) {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(uiConfig.isHeadless());

        return switch (type) {
            case WEB_CHROMIUM -> playwright.chromium().launch(options);
            case WEB_FIREFOX -> playwright.firefox().launch(options);
            case WEB_WEBKIT -> playwright.webkit().launch(options);
            default -> throw new IllegalArgumentException("Unsupported platform: " + type);
        };
    }

    private BrowserContext createContext() {
        Browser.NewContextOptions options = new Browser.NewContextOptions()
                .setViewportSize(1920, 1080)
                .setLocale("en-US");

        return browser.newContext(options);
    }

    @Override
    public void navigate(String destination) {
        log.debug("Navigating to: {}", destination);
        page.navigate(destination);
    }

    @Override
    public <T extends BasePage> T getPage(Class<T> pageClass) {
        try {
            Constructor<T> constructor = pageClass.getDeclaredConstructor(Page.class);
            return constructor.newInstance(page);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create page object: " + pageClass.getName(), e);
        }
    }

    @Override
    public byte[] takeScreenshot() {
        return page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
    }

    @Override
    public String getCurrentLocation() {
        return page.url();
    }

    @Override
    public void waitForPageLoad(long timeoutMs) {
        page.waitForLoadState(LoadState.NETWORKIDLE,
                new Page.WaitForLoadStateOptions().setTimeout(timeoutMs));
    }

    @Override
    public void quit() {
        log.info("Closing Playwright driver");

        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Override
    public boolean isActive() {
        return browser != null && browser.isConnected();
    }

    @Override
    public PlatformType getPlatformType() {
        return platformType;
    }
}