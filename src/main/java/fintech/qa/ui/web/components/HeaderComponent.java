package fintech.qa.ui.web.components;

import com.microsoft.playwright.Page;
import fintech.qa.ui.base.BaseComponent;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;

/**
 * Header component present on all authenticated pages.
 * Contains navigation menu, cart icon, etc.
 */
@Slf4j
public class HeaderComponent extends BaseComponent {

    private static final String ROOT = ".primary_header";
    private static final String CART_LINK = ".shopping_cart_link";
    private static final String CART_BADGE = ".shopping_cart_badge";
    private static final String MENU_BUTTON = "#react-burger-menu-btn";
    private static final String MENU_CONTAINER = ".bm-menu";
    private static final String LOGOUT_LINK = "#logout_sidebar_link";
    private static final String ALL_ITEMS_LINK = "#inventory_sidebar_link";
    private static final String ABOUT_LINK = "#about_sidebar_link";
    private static final String RESET_LINK = "#reset_sidebar_link";
    private static final String CLOSE_MENU = "#react-burger-cross-btn";

    public HeaderComponent(Page page) {
        super(page, ROOT);
    }

    /**
     * Click on cart icon.
     */
    @Step("Click cart icon")
    public void clickCart() {
        log.debug("Clicking cart icon");
        page.locator(CART_LINK).click();
    }

    /**
     * Get number of items in cart.
     */
    public int getCartItemCount() {
        if (page.locator(CART_BADGE).isVisible()) {
            String badgeText = page.locator(CART_BADGE).textContent();
            return Integer.parseInt(badgeText);
        }
        return 0;
    }

    /**
     * Check if cart has items.
     */
    public boolean hasItemsInCart() {
        return getCartItemCount() > 0;
    }

    /**
     * Open navigation menu.
     */
    @Step("Open navigation menu")
    public HeaderComponent openMenu() {
        log.debug("Opening navigation menu");
        page.locator(MENU_BUTTON).click();
        page.locator(MENU_CONTAINER).waitFor();
        return this;
    }

    /**
     * Close navigation menu.
     */
    @Step("Close navigation menu")
    public HeaderComponent closeMenu() {
        page.locator(CLOSE_MENU).click();
        return this;
    }

    /**
     * Logout from the application.
     */
    @Step("Logout")
    public void logout() {
        log.info("Logging out");
        openMenu();
        page.locator(LOGOUT_LINK).click();
    }

    /**
     * Navigate to all items.
     */
    @Step("Navigate to all items")
    public void goToAllItems() {
        openMenu();
        page.locator(ALL_ITEMS_LINK).click();
    }

    /**
     * Reset app state.
     */
    @Step("Reset app state")
    public void resetAppState() {
        log.info("Resetting app state");
        openMenu();
        page.locator(RESET_LINK).click();
        closeMenu();
    }

    /**
     * Check if menu is open.
     */
    public boolean isMenuOpen() {
        return page.locator(MENU_CONTAINER).isVisible();
    }
}