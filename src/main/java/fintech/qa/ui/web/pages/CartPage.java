package fintech.qa.ui.web.pages;

import com.microsoft.playwright.Page;
import fintech.qa.ui.base.BasePage;
import fintech.qa.ui.web.components.HeaderComponent;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Shopping cart page for SauceDemo application.
 */
@Slf4j
public class CartPage extends BasePage {

    // Selectors
    private static final String TITLE = "[data-test='title']";
    private static final String CART_ITEM = "[data-test='inventory-item']";
    private static final String ITEM_NAME = "[data-test='inventory-item-name']";
    private static final String ITEM_PRICE = "[data-test='inventory-item-price']";
    private static final String REMOVE_BUTTON = "button[data-test^='remove-']";
    private static final String CHECKOUT_BUTTON = "[data-test='checkout']";
    private static final String CONTINUE_SHOPPING = "[data-test='continue-shopping']";

    @Getter
    private final HeaderComponent header;

    public CartPage(Page page) {
        super(page);
        this.header = new HeaderComponent(page);
    }

    @Override
    public String getPagePath() {
        return "/cart.html";
    }

    @Override
    public boolean isDisplayed() {
        return isVisible(TITLE) && getText(TITLE).contains("Your Cart");
    }

    /**
     * Get number of items in cart.
     */
    public int getItemCount() {
        return count(CART_ITEM);
    }

    /**
     * Get all item names in cart.
     */
    public List<String> getItemNames() {
        return IntStream.range(0, count(ITEM_NAME))
                .mapToObj(i -> page.locator(ITEM_NAME).nth(i).textContent())
                .collect(Collectors.toList());
    }

    /**
     * Get all item prices in cart.
     */
    public List<BigDecimal> getItemPrices() {
        return IntStream.range(0, count(ITEM_PRICE))
                .mapToObj(i -> {
                    String priceText = page.locator(ITEM_PRICE).nth(i).textContent();
                    return new BigDecimal(priceText.replace("$", ""));
                })
                .collect(Collectors.toList());
    }

    /**
     * Calculate total price of items in cart.
     */
    public BigDecimal calculateTotal() {
        return getItemPrices().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Check if cart is empty.
     */
    public boolean isEmpty() {
        return getItemCount() == 0;
    }

    /**
     * Remove item by name.
     */
    @Step("Remove item from cart: {itemName}")
    public CartPage removeItem(String itemName) {
        List<String> names = getItemNames();
        int index = names.indexOf(itemName);

        if (index >= 0) {
            page.locator(REMOVE_BUTTON).nth(index).click();
            log.info("Removed item: {}", itemName);
        } else {
            log.warn("Item not found in cart: {}", itemName);
        }

        return this;
    }

    /**
     * Proceed to checkout.
     */
    @Step("Proceed to checkout")
    public CheckoutPage checkout() {
        click(CHECKOUT_BUTTON);
        return new CheckoutPage(page);
    }

    /**
     * Continue shopping.
     */
    @Step("Continue shopping")
    public ProductsPage continueShopping() {
        click(CONTINUE_SHOPPING);
        return new ProductsPage(page);
    }
}