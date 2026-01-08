# Project Architecture

## Overview

The project is built on clean architecture principles with clear separation of layers and responsibilities.

## Layers

### 1. Core Layer

Base layer with no dependencies on specific tests.
```
core/
├── annotations/     # @ApiTest, @UiTest, @SmokeTest
├── driver/          # PlatformDriver interface + implementations
├── exceptions/      # ApiException, RetryExhaustedException
└── utils/           # BigDecimalUtils, RetryUtils
```

**Key Components:**

- **DriverFactory** - creates drivers for different platforms
- **PlatformDriver** - abstraction over Playwright/Appium
- **RetryUtils** - retry mechanism with exponential backoff
- **BigDecimalUtils** - financial number operations

### 2. UI Layer

Page Objects and components for UI testing.
```
ui/
├── base/
│   ├── BasePage.java        # Base page class
│   └── BaseComponent.java   # Base component class
├── web/
│   ├── pages/               # Page Objects
│   └── components/          # Reusable components
└── mobile/                  # Mobile page objects (architecture)
```

**Principles:**

- Each page extends `BasePage`
- Components (Header, ProductCard) are reusable
- Selectors are private, interaction through methods
- Fluent API for action chaining

### 3. API Layer

Clients for working with external APIs.
```
api/
├── base/
│   └── BaseApiClient.java   # Base HTTP client
├── clients/
│   ├── CoinGeckoClient.java
│   └── BinancePublicClient.java
├── models/                  # DTOs
└── matchers/                # Hamcrest matchers for BigDecimal
```

**Features:**

- REST Assured under the hood
- Built-in retry mechanism
- Allure integration
- Typed responses

### 4. Data Layer

Test data generation.
```
data/
├── builders/        # Builder pattern for objects
├── factories/       # Factory for common scenarios
└── providers/       # JUnit ArgumentsProvider
```

### 5. Test Layer

Actual tests.
```
test/
├── base/            # BaseTest, BaseUiTest, BaseApiTest
├── api/             # API tests
├── ui/              # UI tests
├── e2e/             # End-to-end tests
└── mock/            # WireMock tests
```

## Design Patterns

### Strategy Pattern (Driver)
```java
public interface PlatformDriver {
    void navigate(String destination);
    <T extends BasePage> T getPage(Class<T> pageClass);
}

// Concrete strategies
class PlaywrightDriver implements PlatformDriver { }
class MobileDriver implements PlatformDriver { }
```

### Factory Pattern (DriverFactory)
```java
public class DriverFactory {
    public PlatformDriver createDriver(PlatformType type) {
        return switch (type) {
            case WEB_CHROMIUM -> new PlaywrightDriver(config, type);
            case ANDROID -> new MobileDriver(config, type);
        };
    }
}
```

### Builder Pattern (OrderBuilder)
```java
Order order = OrderBuilder.buy()
    .symbol("BTCUSDT")
    .quantity("0.001")
    .limitPrice("45000.00")
    .withIdempotencyKey()
    .build();
```

### Page Object Pattern
```java
public class LoginPage extends BasePage {

    public ProductsPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new ProductsPage(page);
    }
}
```

### Template Method (BasePage)
```java
public abstract class BasePage {

    // Template methods
    public abstract String getPagePath();
    public abstract boolean isDisplayed();

    // Common implementation
    protected void click(String selector) {
        page.locator(selector).click();
    }
}
```

## Dependency Injection

Spring Boot is used for DI:
```java
@SpringBootTest(classes = SpringConfig.class)
public abstract class BaseTest {

    @Autowired
    protected TestConfig testConfig;

    @Autowired
    protected DriverFactory driverFactory;
}
```

## Configuration

Centralized configuration via `TestConfig`:
```java
@ConfigurationProperties(prefix = "test")
public class TestConfig {
    private Ui ui;
    private Api api;
    private Mobile mobile;
    private Retry retry;
}
```

YAML configuration:
```yaml
test:
  ui:
    base-url: https://www.saucedemo.com
    headless: true
  api:
    binance-base-url: https://api.binance.com/api/v3
```

## Parallel Execution

Configured in `build.gradle.kts`:
```kotlin
tasks.test {
    systemProperty("junit.jupiter.execution.parallel.enabled", "true")
    systemProperty("junit.jupiter.execution.parallel.mode.default", "concurrent")
}
```

ThreadLocal for driver isolation:
```java
public class DriverFactory {
    private final ThreadLocal<PlatformDriver> currentDriver = new ThreadLocal<>();
}
```

## Reporting

Allure integration:
```java
@Feature("Authentication")
@Story("Valid Login")
@Severity(SeverityLevel.CRITICAL)
@Step("Login with username: {username}")
public void login(String username, String password) {
    // ...
}
```

## Fintech Specifics

### BigDecimal Everywhere
```java
// Never do this:
double price = 45000.00;

// Always do this:
BigDecimal price = new BigDecimal("45000.00");
```

### Custom Matchers
```java
assertThat(actualPrice, closeToCrypto(expectedPrice));
assertThat(balance, isPositive());
assertThat(spread, inRange(minSpread, maxSpread));
```

### Retry for Rate Limits
```java
RetryUtils.execute(
    () -> api.call(),
    RetryUtils.RATE_LIMIT_CONFIG,
    ex -> ex.isRetryable()
);
```

## Test Categories

Tests are categorized using custom annotations:

| Annotation | Description | Tag |
|------------|-------------|-----|
| `@ApiTest` | API tests | `api` |
| `@UiTest` | UI tests | `ui` |
| `@SmokeTest` | Critical path tests | `smoke` |
| `@E2ETest` | End-to-end tests | `e2e` |
| `@MobileTest` | Mobile tests | `mobile` |

Run specific category:
```bash
./gradlew test -DincludeTags=smoke
./gradlew test -DincludeTags=api
```

## Adding New Tests

### API Test
```java
@Feature("New Feature")
class NewApiTest extends BaseApiTest {

    @ApiTest
    @DisplayName("Should do something")
    void shouldDoSomething() {
        // Use injected clients
        var result = binanceClient.getPrice("BTCUSDT");
        assertThat(result, isPositive());
    }
}
```

### UI Test
```java
@Feature("New Feature")
class NewUiTest extends BaseUiTest {

    @UiTest
    @DisplayName("Should do something")
    void shouldDoSomething() {
        LoginPage loginPage = openLoginPage();
        // Test logic
    }
}
```