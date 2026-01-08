package fintech.qa.mock;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import fintech.qa.base.BaseTest;
import fintech.qa.core.annotations.TestAnnotations.ApiTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Payment service mock tests.
 * Demonstrates WireMock usage for fintech scenarios.
 */
@Feature("Payment Service")
@DisplayName("Payment Service Mock Tests")
class PaymentServiceMockTest extends BaseTest {

    private WireMockServer wireMockServer;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockServer.port());
        baseUrl = "http://localhost:" + wireMockServer.port();
    }

    @AfterEach
    void tearDown() {
        if (wireMockServer != null && wireMockServer.isRunning()) {
            wireMockServer.stop();
        }
    }

    @ApiTest
    @Story("Payment Processing")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Should process payment successfully")
    @Description("Verify successful payment processing flow")
    void shouldProcessPaymentSuccessfully() {
        // Setup mock - используем WireMock.equalTo для заголовков
        stubFor(post(urlEqualTo("/api/v1/payments"))
                .withHeader("Content-Type", WireMock.equalTo("application/json"))
                .withHeader("Idempotency-Key", WireMock.matching(".*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                    "paymentId": "pay_123456",
                                    "status": "COMPLETED",
                                    "amount": "100.00",
                                    "currency": "USD",
                                    "timestamp": "2024-01-15T10:30:00Z"
                                }
                                """)));

        // Execute request - используем Hamcrest equalTo для body assertions
        given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "idem_123")
                .body("""
                        {
                            "amount": "100.00",
                            "currency": "USD",
                            "recipientId": "user_456"
                        }
                        """)
                .when()
                .post("/api/v1/payments")
                .then()
                .statusCode(200)
                .body("status", equalTo("COMPLETED"))
                .body("paymentId", notNullValue())
                .body("amount", equalTo("100.00"));

        // Verify mock was called
        verify(postRequestedFor(urlEqualTo("/api/v1/payments"))
                .withHeader("Idempotency-Key", WireMock.equalTo("idem_123")));
    }

    @ApiTest
    @Story("Payment Processing")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Should handle insufficient funds")
    @Description("Verify proper error handling for insufficient funds")
    void shouldHandleInsufficientFunds() {
        stubFor(post(urlEqualTo("/api/v1/payments"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                    "error": "INSUFFICIENT_FUNDS",
                                    "message": "Account balance is insufficient",
                                    "availableBalance": "50.00",
                                    "requestedAmount": "100.00"
                                }
                                """)));

        given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "idem_456")
                .body("""
                        {
                            "amount": "100.00",
                            "currency": "USD",
                            "recipientId": "user_456"
                        }
                        """)
                .when()
                .post("/api/v1/payments")
                .then()
                .statusCode(400)
                .body("error", equalTo("INSUFFICIENT_FUNDS"))
                .body("availableBalance", equalTo("50.00"));
    }

    @ApiTest
    @Story("Idempotency")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Should return same response for duplicate idempotency key")
    @Description("Verify idempotency key prevents duplicate processing")
    void shouldHandleIdempotency() {
        String idempotencyKey = "idem_duplicate_test";

        stubFor(post(urlEqualTo("/api/v1/payments"))
                .withHeader("Idempotency-Key", WireMock.equalTo(idempotencyKey))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                    "paymentId": "pay_789",
                                    "status": "COMPLETED",
                                    "idempotent": true
                                }
                                """)));

        String requestBody = """
                {
                    "amount": "50.00",
                    "currency": "USD",
                    "recipientId": "user_123"
                }
                """;

        // First request
        given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", idempotencyKey)
                .body(requestBody)
                .when()
                .post("/api/v1/payments")
                .then()
                .statusCode(200)
                .body("paymentId", equalTo("pay_789"));

        // Second request with same idempotency key
        given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", idempotencyKey)
                .body(requestBody)
                .when()
                .post("/api/v1/payments")
                .then()
                .statusCode(200)
                .body("paymentId", equalTo("pay_789"))
                .body("idempotent", equalTo(true));
    }

    @ApiTest
    @Story("Rate Limiting")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should handle rate limiting")
    @Description("Verify proper handling of 429 rate limit response")
    void shouldHandleRateLimiting() {
        stubFor(post(urlEqualTo("/api/v1/payments"))
                .willReturn(aResponse()
                        .withStatus(429)
                        .withHeader("Content-Type", "application/json")
                        .withHeader("Retry-After", "60")
                        .withBody("""
                                {
                                    "error": "RATE_LIMITED",
                                    "message": "Too many requests",
                                    "retryAfter": 60
                                }
                                """)));

        given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", "idem_rate_limit")
                .body("{}")
                .when()
                .post("/api/v1/payments")
                .then()
                .statusCode(429)
                .header("Retry-After", "60")
                .body("error", equalTo("RATE_LIMITED"));
    }

    @ApiTest
    @Story("Wallet Operations")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get wallet balance")
    @Description("Verify wallet balance retrieval")
    void shouldGetWalletBalance() {
        stubFor(get(urlEqualTo("/api/v1/wallets/wallet_123/balance"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                    "walletId": "wallet_123",
                                    "balances": [
                                        {"currency": "BTC", "available": "1.5", "locked": "0.1"},
                                        {"currency": "ETH", "available": "10.0", "locked": "0.0"},
                                        {"currency": "USDT", "available": "5000.00", "locked": "100.00"}
                                    ],
                                    "timestamp": "2024-01-15T10:30:00Z"
                                }
                                """)));

        given()
                .baseUri(baseUrl)
                .when()
                .get("/api/v1/wallets/wallet_123/balance")
                .then()
                .statusCode(200)
                .body("walletId", equalTo("wallet_123"))
                .body("balances", hasSize(3))
                .body("balances[0].currency", equalTo("BTC"))
                .body("balances[0].available", equalTo("1.5"));
    }

    @ApiTest
    @Story("Transaction History")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Should get transaction history")
    @Description("Verify transaction history retrieval with pagination")
    void shouldGetTransactionHistory() {
        stubFor(get(urlPathEqualTo("/api/v1/transactions"))
                .withQueryParam("limit", WireMock.equalTo("10"))
                .withQueryParam("offset", WireMock.equalTo("0"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                    "transactions": [
                                        {"id": "tx_1", "type": "DEPOSIT", "amount": "100.00", "status": "COMPLETED"},
                                        {"id": "tx_2", "type": "WITHDRAWAL", "amount": "50.00", "status": "PENDING"}
                                    ],
                                    "total": 2,
                                    "limit": 10,
                                    "offset": 0
                                }
                                """)));

        given()
                .baseUri(baseUrl)
                .queryParam("limit", 10)
                .queryParam("offset", 0)
                .when()
                .get("/api/v1/transactions")
                .then()
                .statusCode(200)
                .body("transactions", hasSize(2))
                .body("transactions[0].type", equalTo("DEPOSIT"))
                .body("transactions[1].status", equalTo("PENDING"))
                .body("total", equalTo(2));
    }
}