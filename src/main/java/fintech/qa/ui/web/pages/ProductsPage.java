package fintech.qa.ui.web.pages;

import com.microsoft.playwright.Page;
import fintech.qa.ui.base.BasePage;
import fintech.qa.ui.web.components.HeaderComponent;
import fintech.qa.ui.web.components.ProductCardComponent;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Products page for SauceDemo application.
 * Demonstrates composition with reusable components.
 */
@Slf4j
public class ProductsPage extends BasePage {

    // Selectors
    private static final String TITLE = "[data-test='title']";
    private static final String PRODUCT_ITEM = "[data-test='inventory-item']";
    private static final String SORT_DROPDOWN = "[data-test='product-sort-container']";

    @Getter
    private final HeaderComponent header;

    public ProductsPage(Page page) {
        super(page);
        this.header = new HeaderComponent(page);
    }

    @Override
    public String getPagePath() {
        return "/inventory.html";
    }

    @Override
    public boolean isDisplayed() {
        return isVisible(TITLE) && getText(TITLE).contains("Products");
    }

    /**
     * Get all product cards.
     */
    public List<ProductCardComponent> getProductCards() {
        int count = count(PRODUCT_ITEM);
        return IntStream.range(0, count)
                .mapToObj(i -> new ProductCardComponent(page,
                        page.locator(PRODUCT_ITEM).nth(i)))
                .collect(Collectors.toList());
    }

    /**
     * Get product by name.
     */
    public ProductCardComponent getProductByName(String name) {
        return getProductCards().stream()
                .filter(p -> p.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Get all product names.
     */
    public List<String> getProductNames() {
        return getProductCards().stream()
                .map(ProductCardComponent::getName)
                .collect(Collectors.toList());
    }

    /**
     * Get all product prices.
     */
    public List<BigDecimal> getProductPrices() {
        return getProductCards().stream()
                .map(ProductCardComponent::getPrice)
                .collect(Collectors.toList());
    }

    /**
     * Get number of products displayed.
     */
    public int getProductCount() {
        return count(PRODUCT_ITEM);
    }

    /**
     * Sort products by option.
     */
    @Step("Sort products by: {sortOption}")
    public ProductsPage sortBy(SortOption sortOption) {
        log.info("Sorting products by: {}", sortOption);
        selectByValue(SORT_DROPDOWN, sortOption.getValue());
        return this;
    }

    /**
     * Add product to cart by name.
     */
    @Step("Add to cart: {productName}")
    public ProductsPage addToCart(String productName) {
        ProductCardComponent product = getProductByName(productName);
        if (product != null) {
            product.addToCart();
            log.info("Added to cart: {}", productName);
        } else {
            log.warn("Product not found: {}", productName);
        }
        return this;
    }

    /**
     * Go to cart.
     */
    @Step("Go to cart")
    public CartPage goToCart() {
        header.clickCart();
        return new CartPage(page);
    }

    /**
     * Check if any products are in cart.
     */
    public boolean hasItemsInCart() {
        return header.getCartItemCount() > 0;
    }

    /**
     * Sort options for product listing.
     */
    @Getter
    public enum SortOption {
        NAME_ASC("az", "Name (A to Z)"),
        NAME_DESC("za", "Name (Z to A)"),
        PRICE_LOW_HIGH("lohi", "Price (low to high)"),
        PRICE_HIGH_LOW("hilo", "Price (high to low)");

        private final String value;
        private final String displayName;

        SortOption(String value, String displayName) {
            this.value = value;
            this.displayName = displayName;
        }
    }
}