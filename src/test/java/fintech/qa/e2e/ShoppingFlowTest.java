package fintech.qa.e2e;

import fintech.qa.base.BaseUiTest;
import fintech.qa.core.annotations.TestAnnotations.E2ETest;
import fintech.qa.core.annotations.TestAnnotations.SmokeTest;
import fintech.qa.ui.web.pages.CartPage;
import fintech.qa.ui.web.pages.CheckoutPage;
import fintech.qa.ui.web.pages.LoginPage;
import fintech.qa.ui.web.pages.ProductsPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end shopping flow tests.
 * Simulates complete user journey from login to checkout.
 */
@Feature("E2E Shopping Flow")
@DisplayName("Shopping Flow E2E Tests")
class ShoppingFlowTest extends BaseUiTest {

    @E2ETest
    @SmokeTest
    @Story("Complete Purchase")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Should complete full shopping flow")
    @Description("Verify user can login, add items, and complete checkout")
    void shouldCompleteFullShoppingFlow() {
        // Step 1: Login
        LoginPage loginPage = openLoginPage();
        ProductsPage productsPage = loginPage.loginAsStandardUser();

        assertThat(productsPage.isDisplayed())
                .as("Should be on products page after login")
                .isTrue();

        // Step 2: Add items to cart
        String product1 = "Sauce Labs Backpack";
        String product2 = "Sauce Labs Bike Light";

        productsPage
                .addToCart(product1)
                .addToCart(product2);

        assertThat(productsPage.getHeader().getCartItemCount())
                .as("Cart should have 2 items")
                .isEqualTo(2);

        // Step 3: Go to cart and verify
        CartPage cartPage = productsPage.goToCart();

        assertThat(cartPage.isDisplayed())
                .as("Should be on cart page")
                .isTrue();

        assertThat(cartPage.getItemNames())
                .as("Cart should contain selected products")
                .containsExactlyInAnyOrder(product1, product2);

        BigDecimal cartTotal = cartPage.calculateTotal();
        assertThat(cartTotal)
                .as("Cart total should be positive")
                .isGreaterThan(BigDecimal.ZERO);

        // Step 4: Checkout
        CheckoutPage checkoutPage = cartPage.checkout();

        assertThat(checkoutPage.isOnInformationStep())
                .as("Should be on checkout information step")
                .isTrue();

        // Step 5: Fill information
        checkoutPage.completeInformation("John", "Doe", "12345");

        assertThat(checkoutPage.isOnOverviewStep())
                .as("Should be on checkout overview step")
                .isTrue();

        // Step 6: Verify totals
        BigDecimal subtotal = checkoutPage.getSubtotal();
        BigDecimal tax = checkoutPage.getTax();
        BigDecimal total = checkoutPage.getTotal();

        assertThat(subtotal)
                .as("Subtotal should match cart total")
                .isEqualByComparingTo(cartTotal);

        assertThat(tax)
                .as("Tax should be positive")
                .isGreaterThan(BigDecimal.ZERO);

        assertThat(total)
                .as("Total should equal subtotal + tax")
                .isEqualByComparingTo(subtotal.add(tax));

        // Step 7: Complete order
        checkoutPage.finish();

        assertThat(checkoutPage.isOrderComplete())
                .as("Order should be completed")
                .isTrue();
    }

    @E2ETest
    @Story("Cart Management")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Should add and remove items from cart")
    @Description("Verify cart operations work correctly")
    void shouldManageCartItems() {
        LoginPage loginPage = openLoginPage();
        ProductsPage productsPage = loginPage.loginAsStandardUser();

        // Add items
        productsPage
                .addToCart("Sauce Labs Backpack")
                .addToCart("Sauce Labs Bike Light")
                .addToCart("Sauce Labs Onesie");

        assertThat(productsPage.getHeader().getCartItemCount())
                .isEqualTo(3);

        // Go to cart and remove one item
        CartPage cartPage = productsPage.goToCart();
        cartPage.removeItem("Sauce Labs Bike Light");

        assertThat(cartPage.getItemCount())
                .as("Cart should have 2 items after removal")
                .isEqualTo(2);

        assertThat(cartPage.getItemNames())
                .as("Removed item should not be in cart")
                .doesNotContain("Sauce Labs Bike Light");
    }

    @E2ETest
    @Story("Product Sorting")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should sort products by price")
    @Description("Verify product sorting functionality")
    void shouldSortProductsByPrice() {
        LoginPage loginPage = openLoginPage();
        ProductsPage productsPage = loginPage.loginAsStandardUser();

        // Sort low to high
        productsPage.sortBy(ProductsPage.SortOption.PRICE_LOW_HIGH);

        var pricesLowHigh = productsPage.getProductPrices();
        assertThat(pricesLowHigh)
                .as("Prices should be sorted low to high")
                .isSorted();

        // Sort high to low
        productsPage.sortBy(ProductsPage.SortOption.PRICE_HIGH_LOW);

        var pricesHighLow = productsPage.getProductPrices();
        assertThat(pricesHighLow)
                .as("Prices should be sorted high to low")
                .isSortedAccordingTo((a, b) -> b.compareTo(a));
    }

    @E2ETest
    @Story("Checkout Validation")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should validate checkout information")
    @Description("Verify checkout form validation")
    void shouldValidateCheckoutInformation() {
        LoginPage loginPage = openLoginPage();
        ProductsPage productsPage = loginPage.loginAsStandardUser();

        productsPage.addToCart("Sauce Labs Backpack");
        CartPage cartPage = productsPage.goToCart();
        CheckoutPage checkoutPage = cartPage.checkout();

        // Try to continue without filling form
        checkoutPage.continueToOverview();

        assertThat(checkoutPage.isErrorDisplayed())
                .as("Error should be shown for empty form")
                .isTrue();

        assertThat(checkoutPage.getErrorMessage())
                .as("Error should mention first name")
                .containsIgnoringCase("first name");
    }

    @E2ETest
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should navigate back from checkout")
    @Description("Verify user can cancel checkout and return to shopping")
    void shouldNavigateBackFromCheckout() {
        LoginPage loginPage = openLoginPage();
        ProductsPage productsPage = loginPage.loginAsStandardUser();

        productsPage.addToCart("Sauce Labs Backpack");
        CartPage cartPage = productsPage.goToCart();
        CheckoutPage checkoutPage = cartPage.checkout();

        // Cancel and go back to cart
        CartPage returnedCart = checkoutPage.cancel();

        assertThat(returnedCart.isDisplayed())
                .as("Should return to cart page")
                .isTrue();

        assertThat(returnedCart.getItemCount())
                .as("Cart items should be preserved")
                .isEqualTo(1);
    }
}