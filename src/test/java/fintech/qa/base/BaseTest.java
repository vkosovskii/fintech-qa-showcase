package fintech.qa.base;

import fintech.qa.config.SpringConfig;
import fintech.qa.config.TestConfig;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import lombok.extern.slf4j.Slf4j;

/**
 * Base test class with Spring context.
 * All tests should extend this class.
 */
@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = SpringConfig.class)
public abstract class BaseTest {

    @Autowired
    protected TestConfig testConfig;

    @BeforeEach
    void baseSetUp(TestInfo testInfo) {
        String testName = testInfo.getDisplayName();
        log.info("========== Starting test: {} ==========", testName);
        Allure.epic("Fintech QA Showcase");
    }
}