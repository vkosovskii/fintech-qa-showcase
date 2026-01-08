package fintech.qa.ui.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;

/**
 * Base class for all Page Objects.
 * Implements common functionality and best practices.
 */
@Slf4j
public abstract class BasePage {

    @Getter
    protected final Page page;

    protected static final int DEFAULT_TIMEOUT = 30000;
    protected static final int SHORT_TIMEOUT = 5000;

    protected BasePage(Page page) {
        this.page = page;
    }

    /**
     * Get page URL path (to be overridden by subclasses).
     */
    public abstract String getPagePath();

    /**
     * Check if page is currently displayed.
     */
    public abstract boolean isDisplayed();

    /**
     * Navigate to this page.
     */
    @Step("Navigate to {this.class.simpleName}")
    @SuppressWarnings("unchecked")
    public <T extends BasePage> T navigate(String baseUrl) {
        String url = baseUrl + getPagePath();
        log.info("Navigating to: {}", url);
        page.navigate(url);
        waitForPageLoad();
        return (T) this;
    }

    /**
     * Wait for page to fully load.
     */
    @Step("Wait for page load")
    public void waitForPageLoad() {
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    /**
     * Wait for element to be visible.
     */
    protected Locator waitForVisible(String selector) {
        return waitForVisible(selector, DEFAULT_TIMEOUT);
    }

    protected Locator waitForVisible(String selector, int timeout) {
        Locator locator = page.locator(selector);
        locator.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(timeout));
        return locator;
    }

    /**
     * Wait for element to be hidden.
     */
    protected void waitForHidden(String selector) {
        page.locator(selector).waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.HIDDEN)
                .setTimeout(DEFAULT_TIMEOUT));
    }

    @Step("Click on {selector}")
    protected void click(String selector) {
        log.debug("Clicking: {}", selector);
        page.locator(selector).click();
    }

    @Step("Fill {selector} with text")
    protected void fill(String selector, String text) {
        log.debug("Filling {} with: {}", selector, text);
        page.locator(selector).fill(text);
    }

    protected void clearAndFill(String selector, String text) {
        Locator locator = page.locator(selector);
        locator.clear();
        locator.fill(text);
    }

    protected String getText(String selector) {
        return page.locator(selector).textContent();
    }

    protected String getValue(String selector) {
        return page.locator(selector).inputValue();
    }

    protected boolean isVisible(String selector) {
        return page.locator(selector).isVisible();
    }

    protected boolean isEnabled(String selector) {
        return page.locator(selector).isEnabled();
    }

    @Step("Select {value} from {selector}")
    protected void selectByValue(String selector, String value) {
        page.locator(selector).selectOption(value);
    }

    protected int count(String selector) {
        return page.locator(selector).count();
    }

    @Step("Take screenshot: {name}")
    public void takeScreenshot(String name) {
        byte[] screenshot = page.screenshot();
        Allure.addAttachment(name, "image/png",
                new ByteArrayInputStream(screenshot), ".png");
    }

    protected void scrollIntoView(String selector) {
        page.locator(selector).scrollIntoViewIfNeeded();
    }

    @Step("Hover over {selector}")
    protected void hover(String selector) {
        page.locator(selector).hover();
    }

    public String getCurrentUrl() {
        return page.url();
    }

    public String getTitle() {
        return page.title();
    }

    @Step("Refresh page")
    public void refresh() {
        page.reload();
        waitForPageLoad();
    }
}