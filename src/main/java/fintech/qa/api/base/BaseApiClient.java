package fintech.qa.api.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import fintech.qa.core.exceptions.ApiException;
import fintech.qa.core.utils.RetryUtils;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * Base API client with common functionality.
 * Provides REST Assured wrapper with retry logic and Allure reporting.
 */
@Slf4j
public abstract class BaseApiClient {

    protected final String baseUrl;
    protected final ObjectMapper objectMapper;

    protected BaseApiClient(String baseUrl, ObjectMapper objectMapper) {
        this.baseUrl = baseUrl;
        this.objectMapper = objectMapper;
    }

    /**
     * Get base request specification.
     */
    protected RequestSpecification getRequestSpec() {
        return RestAssured.given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .filter(new RequestLoggingFilter())
                .filter(new ResponseLoggingFilter());
    }

    /**
     * GET request with retry logic.
     */
    @Step("GET {endpoint}")
    protected Response get(String endpoint) {
        return get(endpoint, Map.of());
    }

    @Step("GET {endpoint}")
    protected Response get(String endpoint, Map<String, ?> queryParams) {
        log.info("GET {} with params: {}", endpoint, queryParams);

        Response response = RetryUtils.execute(
                () -> getRequestSpec()
                        .queryParams(queryParams)
                        .get(endpoint)
                        .then()
                        .extract()
                        .response(),
                RetryUtils.RATE_LIMIT_CONFIG,
                this::isRetryableException
        );

        attachResponseToAllure(response);
        validateResponse(response);

        return response;
    }

    /**
     * POST request with body.
     */
    @Step("POST {endpoint}")
    protected Response post(String endpoint, Object body) {
        log.info("POST {}", endpoint);

        Response response = RetryUtils.execute(
                () -> getRequestSpec()
                        .body(body)
                        .post(endpoint)
                        .then()
                        .extract()
                        .response(),
                RetryUtils.RATE_LIMIT_CONFIG,
                this::isRetryableException
        );

        attachResponseToAllure(response);
        validateResponse(response);

        return response;
    }

    /**
     * PUT request with body.
     */
    @Step("PUT {endpoint}")
    protected Response put(String endpoint, Object body) {
        log.info("PUT {}", endpoint);

        Response response = RetryUtils.execute(
                () -> getRequestSpec()
                        .body(body)
                        .put(endpoint)
                        .then()
                        .extract()
                        .response(),
                RetryUtils.RATE_LIMIT_CONFIG,
                this::isRetryableException
        );

        attachResponseToAllure(response);
        validateResponse(response);

        return response;
    }

    /**
     * DELETE request.
     */
    @Step("DELETE {endpoint}")
    protected Response delete(String endpoint) {
        log.info("DELETE {}", endpoint);

        Response response = RetryUtils.execute(
                () -> getRequestSpec()
                        .delete(endpoint)
                        .then()
                        .extract()
                        .response(),
                RetryUtils.RATE_LIMIT_CONFIG,
                this::isRetryableException
        );

        attachResponseToAllure(response);
        validateResponse(response);

        return response;
    }

    /**
     * Parse response to object.
     */
    protected <T> T parseResponse(Response response, Class<T> clazz) {
        try {
            return objectMapper.readValue(response.asString(), clazz);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse response to " + clazz.getName(), e);
        }
    }

    /**
     * Validate response status.
     */
    protected void validateResponse(Response response) {
        int statusCode = response.getStatusCode();

        if (statusCode >= 400) {
            throw new ApiException(
                    "API request failed with status " + statusCode,
                    statusCode,
                    response.asString()
            );
        }
    }

    /**
     * Check if exception is retryable (rate limit or server error).
     */
    private boolean isRetryableException(Exception e) {
        if (e instanceof ApiException apiException) {
            return apiException.isRetryable();
        }
        return true;
    }

    /**
     * Attach response to Allure report.
     */
    private void attachResponseToAllure(Response response) {
        Allure.addAttachment(
                "Response [" + response.getStatusCode() + "]",
                "application/json",
                response.asPrettyString()
        );
    }
}