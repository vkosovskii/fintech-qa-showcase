package fintech.qa.ui.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * Base class for reusable UI components.
 * Components can be used across multiple pages.
 *
 * Examples: Header, Footer, Navigation, Modal, DataTable
 */
@Slf4j
public abstract class BaseComponent {

    @Getter
    protected final Page page;

    @Getter
    protected final Locator rootLocator;

    protected static final int DEFAULT_TIMEOUT = 10000;

    protected BaseComponent(Page page, String rootSelector) {
        this.page = page;
        this.rootLocator = page.locator(rootSelector);
    }

    protected BaseComponent(Page page, Locator rootLocator) {
        this.page = page;
        this.rootLocator = rootLocator;
    }

    /**
     * Check if component is visible.
     */
    public boolean isVisible() {
        return rootLocator.isVisible();
    }

    /**
     * Wait for component to be visible.
     */
    public void waitForVisible() {
        waitForVisible(DEFAULT_TIMEOUT);
    }

    public void waitForVisible(int timeout) {
        rootLocator.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(timeout));
    }

    /**
     * Wait for component to be hidden.
     */
    public void waitForHidden() {
        rootLocator.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.HIDDEN)
                .setTimeout(DEFAULT_TIMEOUT));
    }

    /**
     * Find element within component.
     */
    protected Locator find(String selector) {
        return rootLocator.locator(selector);
    }

    protected void click(String selector) {
        log.debug("Clicking within component: {}", selector);
        find(selector).click();
    }

    protected void fill(String selector, String text) {
        log.debug("Filling within component: {}", selector);
        find(selector).fill(text);
    }

    protected String getText(String selector) {
        return find(selector).textContent();
    }

    protected int count(String selector) {
        return find(selector).count();
    }
}