# Fintech QA Showcase

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://openjdk.org/)
[![Gradle](https://img.shields.io/badge/Gradle-8.x-blue.svg)](https://gradle.org/)
[![Playwright](https://img.shields.io/badge/Playwright-1.44-green.svg)](https://playwright.dev/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen.svg)](https://spring.io/projects/spring-boot)

> A showcase QA Automation project demonstrating best practices for fintech/crypto industry.

## 🎯 About

This project demonstrates skills in building a test automation framework from scratch, focusing on:

- **Multi-platform support**: Web, Android, iOS
- **API testing**: REST, real exchange APIs integration
- **Fintech specifics**: BigDecimal precision, idempotency, rate limiting
- **Modern stack**: Java 17, Spring Boot, Playwright, JUnit 5
- **Best practices**: Design Patterns, Clean Code, SOLID principles

## 🏗️ Architecture
```
┌─────────────────────────────────────────────────────────────┐
│                      Test Layer                             │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐         │
│  │ UI Tests│  │API Tests│  │E2E Tests│  │  Mock   │         │
│  └────┬────┘  └────┬────┘  └────┬────┘  └────┬────┘         │
├───────┼────────────┼────────────┼────────────┼──────────────┤
│       │            │            │            │              │
│  ┌────▼────────────▼────────────▼────────────▼────┐         │
│  │              Framework Layer                   │         │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐      │         │
│  │  │  Pages   │  │  API     │  │  Data    │      │         │
│  │  │  Objects │  │  Clients │  │  Builders│      │         │
│  │  └──────────┘  └──────────┘  └──────────┘      │         │
│  └────────────────────┬───────────────────────────┘         │
├───────────────────────┼─────────────────────────────────────┤
│  ┌────────────────────▼───────────────────────┐             │
│  │              Core Layer                    │             │
│  │  ┌────────┐  ┌────────┐  ┌────────┐        │             │
│  │  │ Driver │  │ Config │  │ Utils  │        │             │
│  │  │Factory │  │        │  │        │        │             │
│  │  └────────┘  └────────┘  └────────┘        │             │
│  └────────────────────────────────────────────┘             │
└─────────────────────────────────────────────────────────────┘
```

## 🛠️ Tech Stack

| Category | Technology |
|----------|------------|
| Language | Java 17 |
| Build Tool | Gradle Kotlin DSL |
| DI Framework | Spring Boot 3.3 |
| Test Framework | JUnit 5 |
| Web UI | Playwright |
| Mobile | Appium (architecture) |
| API | REST Assured |
| Mocking | WireMock |
| Assertions | AssertJ, Hamcrest |
| Reporting | Allure |
| Data Generation | DataFaker |

## 📁 Project Structure
```
fintech-qa-showcase/
├── src/main/java/fintech/qa/
│   ├── config/              # Spring configuration
│   ├── core/
│   │   ├── annotations/     # Custom test annotations
│   │   ├── driver/          # Multi-platform drivers
│   │   ├── exceptions/      # Custom exceptions
│   │   └── utils/           # Utilities (BigDecimal, Retry)
│   ├── ui/
│   │   ├── base/            # BasePage, BaseComponent
│   │   └── web/pages/       # Page Objects
│   ├── api/
│   │   ├── base/            # BaseApiClient
│   │   ├── clients/         # CoinGecko, Binance clients
│   │   ├── models/          # DTOs
│   │   └── matchers/        # Financial matchers
│   └── data/
│       ├── builders/        # Test data builders
│       ├── factories/       # Test data factory
│       └── providers/       # JUnit providers
│
├── src/test/java/fintech/qa/
│   ├── base/                # Base test classes
│   ├── api/                 # API tests
│   ├── ui/                  # UI tests
│   ├── e2e/                 # End-to-end tests
│   └── mock/                # Mock tests
│
└── src/test/resources/
    └── application-test.yml
```

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Gradle 8.x (or use wrapper)

### Installation
```bash
# Clone repository
git clone https://github.com/your-username/fintech-qa-showcase.git
cd fintech-qa-showcase

# Install Playwright browsers
./gradlew playwright install

# Run all tests
./gradlew test
```

### Running Tests
```bash
# All tests
./gradlew test

# API tests only
./gradlew apiTests

# UI tests only
./gradlew uiTests

# Smoke tests only
./gradlew smokeTests

# Generate Allure report
./gradlew test
./gradlew allureServe
```

### Configuration

Settings in `src/main/resources/application.yml`:
```yaml
test:
  ui:
    base-url: https://www.saucedemo.com
    headless: true        # false for visual mode
    browser: chromium     # chromium, firefox, webkit
    
  api:
    binance-base-url: https://api.binance.com/api/v3
    coin-gecko-base-url: https://api.coingecko.com/api/v3
```

## 🎨 Design Patterns

### Page Object Pattern
```java
public class LoginPage extends BasePage {
    
    public ProductsPage login(String username, String password) {
        fill(USERNAME_INPUT, username);
        fill(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
        return new ProductsPage(page);
    }
}
```

### Builder Pattern
```java
Order order = OrderBuilder.buy()
    .btcUsdt()
    .quantity("0.001")
    .limitPrice("45000.00")
    .withIdempotencyKey()
    .build();
```

### Factory Pattern
```java
PlatformDriver driver = driverFactory.createDriver(PlatformType.WEB_CHROMIUM);
// or
PlatformDriver driver = driverFactory.createAndroidDriver();
```

### Strategy Pattern
```java
public interface PlatformDriver {
    void navigate(String destination);
    <T extends BasePage> T getPage(Class<T> pageClass);
}
// Implementations: PlaywrightDriver, MobileDriver
```

## 💰 Fintech Specifics

### BigDecimal for Financial Operations
```java
// Never use double for money!
BigDecimal price = BigDecimalUtils.fromString("45000.00");
BigDecimal fee = BigDecimalUtils.calculateFee(amount, feeRate);

// Comparison with epsilon
assertThat(actualPrice, closeToCrypto(expectedPrice));
```

### Idempotency Testing
```java
@Test
void shouldHandleIdempotency() {
    String idempotencyKey = "idem_123";
    
    // First request
    Response first = client.createPayment(request, idempotencyKey);
    
    // Duplicate request with same key
    Response second = client.createPayment(request, idempotencyKey);
    
    // Should return same result
    assertThat(second.getPaymentId()).isEqualTo(first.getPaymentId());
}
```

### Rate Limiting with Retry
```java
Response response = RetryUtils.execute(
    () -> binanceClient.getTicker("BTCUSDT"),
    RetryUtils.RATE_LIMIT_CONFIG,
    ex -> ex instanceof ApiException && ((ApiException) ex).isRetryable()
);
```

## 📊 Reporting

The project uses Allure for report generation:
```bash
# Generate and open report
./gradlew allureServe
```

Report includes:
- Test execution history
- Screenshots on failure
- Test steps (@Step)
- Categorization (Feature, Story)
- Severity levels

## 🔧 Extending

### Adding New Page Object
```java
public class TradingPage extends BasePage {
    
    private static final String ORDER_FORM = "[data-test='order-form']";
    
    public TradingPage(Page page) {
        super(page);
    }
    
    @Override
    public String getPagePath() {
        return "/trading";
    }
    
    @Override
    public boolean isDisplayed() {
        return isVisible(ORDER_FORM);
    }
}
```

### Adding New API Client
```java
public class KrakenClient extends BaseApiClient {
    
    public KrakenClient(TestConfig config, ObjectMapper mapper) {
        super(config.getApi().getKrakenBaseUrl(), mapper);
    }
    
    public Ticker getTicker(String pair) {
        Response response = get("/Ticker", Map.of("pair", pair));
        return parseResponse(response, Ticker.class);
    }
}
```

## 📝 License

MIT License - see [LICENSE](LICENSE)

## 👤 Author

**Vladimir** - QA Team Lead
- 14+ years of QA experience
- Specialization: fintech, crypto, real-time systems
- Stack: Java, Python, WebSocket, gRPC, microservices