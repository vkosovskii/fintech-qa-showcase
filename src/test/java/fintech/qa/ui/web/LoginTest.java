package fintech.qa.ui.web;

import fintech.qa.base.BaseUiTest;
import fintech.qa.core.annotations.TestAnnotations.SmokeTest;
import fintech.qa.core.annotations.TestAnnotations.UiTest;
import fintech.qa.ui.web.pages.LoginPage;
import fintech.qa.ui.web.pages.ProductsPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Login page UI tests.
 * Tests authentication flows on SauceDemo.
 */
@Feature("Authentication")
@DisplayName("Login Page Tests")
class LoginTest extends BaseUiTest {

    private LoginPage loginPage;

    @BeforeEach
    void setUp() {
        loginPage = openLoginPage();
    }

    @UiTest
    @SmokeTest
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Should login with valid credentials")
    @Description("Verify user can login with valid username and password")
    void shouldLoginWithValidCredentials() {
        ProductsPage productsPage = loginPage.login(
                LoginPage.STANDARD_USER,
                LoginPage.DEFAULT_PASSWORD
        );

        assertThat(productsPage.isDisplayed())
                .as("Products page should be displayed after login")
                .isTrue();

        assertThat(productsPage.getProductCount())
                .as("Products should be displayed")
                .isGreaterThan(0);
    }

    @UiTest
    @SmokeTest
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Should login as standard user using helper method")
    @Description("Verify loginAsStandardUser helper works correctly")
    void shouldLoginAsStandardUser() {
        ProductsPage productsPage = loginPage.loginAsStandardUser();

        assertThat(productsPage.isDisplayed())
                .as("Products page should be displayed")
                .isTrue();
    }

    @UiTest
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Should show error for locked out user")
    @Description("Verify locked out user receives appropriate error message")
    void shouldShowErrorForLockedOutUser() {
        loginPage.attemptLogin(
                LoginPage.LOCKED_USER,
                LoginPage.DEFAULT_PASSWORD
        );

        assertThat(loginPage.isErrorDisplayed())
                .as("Error message should be displayed")
                .isTrue();

        assertThat(loginPage.getErrorMessage())
                .as("Error should mention locked out")
                .containsIgnoringCase("locked out");
    }

    @UiTest
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Should show error for invalid password")
    @Description("Verify error is shown for wrong password")
    void shouldShowErrorForInvalidPassword() {
        loginPage.attemptLogin(
                LoginPage.STANDARD_USER,
                "wrong_password"
        );

        assertThat(loginPage.isErrorDisplayed())
                .as("Error message should be displayed")
                .isTrue();

        assertThat(loginPage.getErrorMessage())
                .as("Error should mention credentials")
                .containsIgnoringCase("do not match");
    }

    @UiTest
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Should show error for empty credentials")
    @Description("Verify error is shown when username is empty")
    void shouldShowErrorForEmptyUsername() {
        loginPage.attemptLogin("", LoginPage.DEFAULT_PASSWORD);

        assertThat(loginPage.isErrorDisplayed())
                .as("Error message should be displayed")
                .isTrue();

        assertThat(loginPage.getErrorMessage())
                .as("Error should mention username required")
                .containsIgnoringCase("Username is required");
    }

    @UiTest
    @Story("Invalid Login")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should show error for empty password")
    @Description("Verify error is shown when password is empty")
    void shouldShowErrorForEmptyPassword() {
        loginPage.attemptLogin(LoginPage.STANDARD_USER, "");

        assertThat(loginPage.isErrorDisplayed())
                .as("Error message should be displayed")
                .isTrue();

        assertThat(loginPage.getErrorMessage())
                .as("Error should mention password required")
                .containsIgnoringCase("Password is required");
    }

    @ParameterizedTest(name = "Login with user: {0}")
    @CsvSource({
            "standard_user, secret_sauce, true",
            "problem_user, secret_sauce, true",
            "performance_glitch_user, secret_sauce, true",
            "locked_out_user, secret_sauce, false",
            "standard_user, wrong_pass, false",
            "invalid_user, secret_sauce, false"
    })
    @Story("Login Scenarios")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should handle various login scenarios")
    @Description("Parameterized test for different login combinations")
    void shouldHandleVariousLoginScenarios(String username, String password, boolean shouldSucceed) {
        loginPage.attemptLogin(username, password);

        if (shouldSucceed) {
            ProductsPage productsPage = new ProductsPage(loginPage.getPage());
            assertThat(productsPage.isDisplayed())
                    .as("Login should succeed for " + username)
                    .isTrue();
        } else {
            assertThat(loginPage.isErrorDisplayed())
                    .as("Login should fail for " + username)
                    .isTrue();
        }
    }

    @UiTest
    @Story("Page Elements")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Should display login page elements")
    @Description("Verify all login page elements are present")
    void shouldDisplayLoginPageElements() {
        assertThat(loginPage.isDisplayed())
                .as("Login page should be displayed")
                .isTrue();
    }
}