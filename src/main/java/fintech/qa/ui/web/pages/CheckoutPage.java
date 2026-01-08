package fintech.qa.ui.web.pages;

import com.microsoft.playwright.Page;
import fintech.qa.ui.base.BasePage;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Checkout page for SauceDemo application.
 * Handles checkout flow: information -> overview -> complete.
 */
@Slf4j
public class CheckoutPage extends BasePage {

    // Step 1: Information
    private static final String FIRST_NAME = "[data-test='firstName']";
    private static final String LAST_NAME = "[data-test='lastName']";
    private static final String POSTAL_CODE = "[data-test='postalCode']";
    private static final String CONTINUE_BUTTON = "[data-test='continue']";
    private static final String CANCEL_BUTTON = "[data-test='cancel']";
    private static final String ERROR_MESSAGE = "[data-test='error']";

    // Step 2: Overview
    private static final String FINISH_BUTTON = "[data-test='finish']";
    private static final String SUBTOTAL_LABEL = "[data-test='subtotal-label']";
    private static final String TAX_LABEL = "[data-test='tax-label']";
    private static final String TOTAL_LABEL = "[data-test='total-label']";

    // Step 3: Complete
    private static final String COMPLETE_HEADER = "[data-test='complete-header']";
    private static final String BACK_HOME = "[data-test='back-to-products']";

    // Common
    private static final String TITLE = "[data-test='title']";

    public CheckoutPage(Page page) {
        super(page);
    }

    @Override
    public String getPagePath() {
        return "/checkout-step-one.html";
    }

    @Override
    public boolean isDisplayed() {
        return isVisible(TITLE);
    }

    /**
     * Check if on information step.
     */
    public boolean isOnInformationStep() {
        return isVisible(FIRST_NAME);
    }

    /**
     * Check if on overview step.
     */
    public boolean isOnOverviewStep() {
        return isVisible(FINISH_BUTTON);
    }

    /**
     * Check if on complete step.
     */
    public boolean isOnCompleteStep() {
        return isVisible(COMPLETE_HEADER);
    }

    /**
     * Fill checkout information and continue.
     */
    @Step("Fill checkout info: {firstName} {lastName}, {postalCode}")
    public CheckoutPage fillInformation(String firstName, String lastName, String postalCode) {
        log.info("Filling checkout information");

        fill(FIRST_NAME, firstName);
        fill(LAST_NAME, lastName);
        fill(POSTAL_CODE, postalCode);

        return this;
    }

    /**
     * Continue to next step.
     */
    @Step("Continue to next step")
    public CheckoutPage continueToOverview() {
        click(CONTINUE_BUTTON);
        return this;
    }

    /**
     * Fill info and continue in one step.
     */
    @Step("Complete checkout information")
    public CheckoutPage completeInformation(String firstName, String lastName, String postalCode) {
        fillInformation(firstName, lastName, postalCode);
        continueToOverview();
        return this;
    }

    /**
     * Finish checkout (on overview step).
     */
    @Step("Finish checkout")
    public CheckoutPage finish() {
        click(FINISH_BUTTON);
        return this;
    }

    /**
     * Cancel checkout.
     */
    @Step("Cancel checkout")
    public CartPage cancel() {
        click(CANCEL_BUTTON);
        return new CartPage(page);
    }

    /**
     * Back to home after completion.
     */
    @Step("Back to home")
    public ProductsPage backToHome() {
        click(BACK_HOME);
        return new ProductsPage(page);
    }

    /**
     * Get subtotal amount.
     */
    public BigDecimal getSubtotal() {
        return extractPrice(getText(SUBTOTAL_LABEL));
    }

    /**
     * Get tax amount.
     */
    public BigDecimal getTax() {
        return extractPrice(getText(TAX_LABEL));
    }

    /**
     * Get total amount.
     */
    public BigDecimal getTotal() {
        return extractPrice(getText(TOTAL_LABEL));
    }

    /**
     * Check if error is displayed.
     */
    public boolean isErrorDisplayed() {
        return isVisible(ERROR_MESSAGE);
    }

    /**
     * Get error message.
     */
    public String getErrorMessage() {
        if (isErrorDisplayed()) {
            return getText(ERROR_MESSAGE);
        }
        return "";
    }

    /**
     * Get completion message.
     */
    public String getCompletionMessage() {
        if (isOnCompleteStep()) {
            return getText(COMPLETE_HEADER);
        }
        return "";
    }

    /**
     * Check if order completed successfully.
     */
    public boolean isOrderComplete() {
        return isOnCompleteStep() &&
                getCompletionMessage().contains("Thank you for your order");
    }

    /**
     * Extract price from text like "Item total: $29.99"
     */
    private BigDecimal extractPrice(String text) {
        String priceStr = text.replaceAll("[^0-9.]", "");
        return new BigDecimal(priceStr);
    }
}