package fintech.qa.ui.web.pages;

import com.microsoft.playwright.Page;
import fintech.qa.ui.base.BasePage;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;

/**
 * Login page for SauceDemo application.
 * Demonstrates Page Object pattern with Playwright.
 *
 * URL: https://www.saucedemo.com
 */
@Slf4j
public class LoginPage extends BasePage {

    // Selectors
    private static final String USERNAME_INPUT = "[data-test='username']";
    private static final String PASSWORD_INPUT = "[data-test='password']";
    private static final String LOGIN_BUTTON = "[data-test='login-button']";
    private static final String ERROR_MESSAGE = "[data-test='error']";
    private static final String LOGO = ".login_logo";

    // Test users from SauceDemo
    public static final String STANDARD_USER = "standard_user";
    public static final String LOCKED_USER = "locked_out_user";
    public static final String PROBLEM_USER = "problem_user";
    public static final String PERFORMANCE_USER = "performance_glitch_user";

    // Default password for all users
    public static final String DEFAULT_PASSWORD = "secret_sauce";

    public LoginPage(Page page) {
        super(page);
    }

    @Override
    public String getPagePath() {
        return "/";
    }

    @Override
    public boolean isDisplayed() {
        return isVisible(LOGO) && isVisible(LOGIN_BUTTON);
    }

    /**
     * Login with credentials.
     */
    @Step("Login with username: {username}")
    public ProductsPage login(String username, String password) {
        log.info("Logging in with user: {}", username);

        enterUsername(username);
        enterPassword(password);
        clickLogin();

        return new ProductsPage(page);
    }

    /**
     * Login with standard user.
     */
    @Step("Login as standard user")
    public ProductsPage loginAsStandardUser() {
        return login(STANDARD_USER, DEFAULT_PASSWORD);
    }

    /**
     * Attempt login (may fail).
     */
    @Step("Attempt login with username: {username}")
    public LoginPage attemptLogin(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return this;
    }

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        fill(USERNAME_INPUT, username);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        fill(PASSWORD_INPUT, password);
        return this;
    }

    @Step("Click login button")
    public void clickLogin() {
        click(LOGIN_BUTTON);
    }

    /**
     * Check if error message is displayed.
     */
    public boolean isErrorDisplayed() {
        return isVisible(ERROR_MESSAGE);
    }

    /**
     * Get error message text.
     */
    public String getErrorMessage() {
        if (isErrorDisplayed()) {
            return getText(ERROR_MESSAGE);
        }
        return "";
    }

    /**
     * Clear login form.
     */
    @Step("Clear login form")
    public LoginPage clearForm() {
        clearAndFill(USERNAME_INPUT, "");
        clearAndFill(PASSWORD_INPUT, "");
        return this;
    }
}