package fintech.qa.ui.web.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import fintech.qa.ui.base.BaseComponent;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Product card component on the products page.
 * Represents a single product item.
 */
@Slf4j
public class ProductCardComponent extends BaseComponent {

    private static final String NAME = "[data-test='inventory-item-name']";
    private static final String DESCRIPTION = "[data-test='inventory-item-desc']";
    private static final String PRICE = "[data-test='inventory-item-price']";
    private static final String ADD_TO_CART = "button[data-test^='add-to-cart']";
    private static final String REMOVE = "button[data-test^='remove']";
    private static final String IMAGE = "img.inventory_item_img";

    public ProductCardComponent(Page page, Locator rootLocator) {
        super(page, rootLocator);
    }

    /**
     * Get product name.
     */
    public String getName() {
        return find(NAME).textContent();
    }

    /**
     * Get product description.
     */
    public String getDescription() {
        return find(DESCRIPTION).textContent();
    }

    /**
     * Get product price as BigDecimal.
     */
    public BigDecimal getPrice() {
        String priceText = find(PRICE).textContent();
        return new BigDecimal(priceText.replace("$", ""));
    }

    /**
     * Get product price as formatted string.
     */
    public String getPriceText() {
        return find(PRICE).textContent();
    }

    /**
     * Check if product is in cart.
     */
    public boolean isInCart() {
        return find(REMOVE).isVisible();
    }

    /**
     * Add product to cart.
     */
    @Step("Add product to cart")
    public ProductCardComponent addToCart() {
        if (!isInCart()) {
            log.debug("Adding product to cart: {}", getName());
            find(ADD_TO_CART).click();
        } else {
            log.debug("Product already in cart: {}", getName());
        }
        return this;
    }

    /**
     * Remove product from cart.
     */
    @Step("Remove product from cart")
    public ProductCardComponent removeFromCart() {
        if (isInCart()) {
            log.debug("Removing product from cart: {}", getName());
            find(REMOVE).click();
        } else {
            log.debug("Product not in cart: {}", getName());
        }
        return this;
    }

    /**
     * Click on product name to open details.
     */
    @Step("Open product details")
    public void openDetails() {
        log.debug("Opening product details: {}", getName());
        find(NAME).click();
    }

    /**
     * Get image source URL.
     */
    public String getImageSrc() {
        return find(IMAGE).getAttribute("src");
    }
}