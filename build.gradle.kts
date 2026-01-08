import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
    java
    id("io.qameta.allure") version "2.12.0"
    id("org.springframework.boot") version "3.3.0"
    id("io.spring.dependency-management") version "1.1.5"
}

group = "com.fintech.qa"
version = "1.0.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

val allureVersion = "2.27.0"
val playwrightVersion = "1.44.0"
val restAssuredVersion = "5.4.0"
val wiremockVersion = "3.6.0"
val appiumVersion = "9.2.2"
val lombokVersion = "1.18.32"
val assertjVersion = "3.26.0"
val jacksonVersion = "2.17.1"

dependencies {
    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-test")

    // JUnit 5
    implementation(platform("org.junit:junit-bom:5.10.2"))
    implementation("org.junit.jupiter:junit-jupiter")
    implementation("org.junit.jupiter:junit-jupiter-params")

    // Playwright (Web UI)
    implementation("com.microsoft.playwright:playwright:$playwrightVersion")

    // Appium (Mobile)
    implementation("io.appium:java-client:$appiumVersion")

    // REST Assured (API Testing)
    implementation("io.rest-assured:rest-assured:$restAssuredVersion")
    testImplementation("io.rest-assured:json-schema-validator:$restAssuredVersion")

    // WireMock (Mocking)
    testImplementation("org.wiremock:wiremock-standalone:$wiremockVersion")

    // Allure Reporting
    implementation(platform("io.qameta.allure:allure-bom:$allureVersion"))
    implementation("io.qameta.allure:allure-junit5")
    implementation("io.qameta.allure:allure-rest-assured")

    // Assertions
    testImplementation("org.assertj:assertj-core:$assertjVersion")
    testImplementation("org.hamcrest:hamcrest:2.2")

    // JSON Processing
    implementation("com.fasterxml.jackson.core:jackson-databind:$jacksonVersion")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:$jacksonVersion")

    // Lombok
    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")
    testCompileOnly("org.projectlombok:lombok:$lombokVersion")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")

    // Logging
    implementation("ch.qos.logback:logback-classic:1.5.6")
    implementation("org.slf4j:slf4j-api:2.0.13")

    // Faker for test data
    implementation("net.datafaker:datafaker:2.2.2")

    // Awaitility for async testing
    testImplementation("org.awaitility:awaitility:4.2.1")
}

allure {
    adapter {
        aspectjWeaver.set(true)
        frameworks {
            junit5 {
                adapterVersion.set(allureVersion)
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()

    testLogging {
        events(
            TestLogEvent.PASSED,
            TestLogEvent.FAILED,
            TestLogEvent.SKIPPED
        )
        exceptionFormat = TestExceptionFormat.FULL
        showExceptions = true
        showCauses = true
        showStackTraces = true
    }
}

// Custom test tasks
tasks.register<Test>("apiTests") {
    useJUnitPlatform { includeTags("api") }
    description = "Run API tests"
    group = "verification"
}

tasks.register<Test>("uiTests") {
    useJUnitPlatform { includeTags("ui") }
    description = "Run UI tests"
    group = "verification"
}

tasks.register<Test>("smokeTests") {
    useJUnitPlatform { includeTags("smoke") }
    description = "Run Smoke tests"
    group = "verification"
}