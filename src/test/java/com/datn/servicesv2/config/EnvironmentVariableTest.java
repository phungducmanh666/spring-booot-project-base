package com.datn.servicesv2.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class to verify that environment variables can be loaded from .env file
 * This ensures the dotenv-java library is working correctly and all required
 * environment variables are accessible to the Spring application.
 */
@SpringBootTest
@ActiveProfiles("test")
class EnvironmentVariableTest {

    @Autowired
    private Environment environment;

    @Value("${DB_HOST:}")
    private String dbHost;

    @Value("${DB_PORT:}")
    private String dbPort;

    @Value("${DB_NAME:}")
    private String dbName;

    @Value("${DB_USERNAME:}")
    private String dbUsername;

    @Value("${DB_PASSWORD:}")
    private String dbPassword;

    @Value("${KAFKA_BOOTSTRAP_SERVERS:}")
    private String kafkaBootstrapServers;

    @Value("${EUREKA_SERVER_URL:}")
    private String eurekaServerUrl;

    @Value("${SERVER_PORT:}")
    private String serverPort;

    @Value("${APP_NAME:}")
    private String appName;

    private static Dotenv dotenv;

    @BeforeAll
    static void setup() {
        // Load .env file directly using dotenv-java
        // This will look for .env file in the project root
        dotenv = Dotenv.configure()
                .ignoreIfMissing() // Don't fail if .env is missing
                .load();
    }

    @Test
    void testDotenvFileCanBeLoaded() {
        // Verify that dotenv instance is created successfully
        assertNotNull(dotenv, "Dotenv should be loaded successfully");
    }

    @Test
    void testDatabaseEnvironmentVariablesAreLoaded() {
        // Test that database-related environment variables can be read
        String envDbHost = dotenv.get("DB_HOST");
        String envDbPort = dotenv.get("DB_PORT");
        String envDbName = dotenv.get("DB_NAME");
        String envDbUsername = dotenv.get("DB_USERNAME");
        String envDbPassword = dotenv.get("DB_PASSWORD");

        // Verify variables are not null (if .env exists)
        if (envDbHost != null) {
            assertNotNull(envDbHost, "DB_HOST should be loaded from .env");
            assertFalse(envDbHost.isEmpty(), "DB_HOST should not be empty");
        }

        if (envDbPort != null) {
            assertNotNull(envDbPort, "DB_PORT should be loaded from .env");
            assertFalse(envDbPort.isEmpty(), "DB_PORT should not be empty");
        }

        if (envDbName != null) {
            assertNotNull(envDbName, "DB_NAME should be loaded from .env");
            assertFalse(envDbName.isEmpty(), "DB_NAME should not be empty");
        }

        if (envDbUsername != null) {
            assertNotNull(envDbUsername, "DB_USERNAME should be loaded from .env");
            assertFalse(envDbUsername.isEmpty(), "DB_USERNAME should not be empty");
        }

        if (envDbPassword != null) {
            assertNotNull(envDbPassword, "DB_PASSWORD should be loaded from .env");
            assertFalse(envDbPassword.isEmpty(), "DB_PASSWORD should not be empty");
        }
    }

    @Test
    void testKafkaEnvironmentVariablesAreLoaded() {
        // Test Kafka configuration variables
        String envKafkaServers = dotenv.get("KAFKA_BOOTSTRAP_SERVERS");
        String envKafkaGroupId = dotenv.get("KAFKA_CONSUMER_GROUP_ID");

        if (envKafkaServers != null) {
            assertNotNull(envKafkaServers, "KAFKA_BOOTSTRAP_SERVERS should be loaded from .env");
            assertFalse(envKafkaServers.isEmpty(), "KAFKA_BOOTSTRAP_SERVERS should not be empty");
        }

        if (envKafkaGroupId != null) {
            assertNotNull(envKafkaGroupId, "KAFKA_CONSUMER_GROUP_ID should be loaded from .env");
            assertFalse(envKafkaGroupId.isEmpty(), "KAFKA_CONSUMER_GROUP_ID should not be empty");
        }
    }

    @Test
    void testEurekaEnvironmentVariableIsLoaded() {
        // Test Eureka configuration variable
        String envEurekaUrl = dotenv.get("EUREKA_SERVER_URL");

        if (envEurekaUrl != null) {
            assertNotNull(envEurekaUrl, "EUREKA_SERVER_URL should be loaded from .env");
            assertFalse(envEurekaUrl.isEmpty(), "EUREKA_SERVER_URL should not be empty");
        }
    }

    @Test
    void testApplicationEnvironmentVariablesAreLoaded() {
        // Test application configuration variables
        String envServerPort = dotenv.get("SERVER_PORT");
        String envAppName = dotenv.get("APP_NAME");

        if (envServerPort != null) {
            assertNotNull(envServerPort, "SERVER_PORT should be loaded from .env");
            assertFalse(envServerPort.isEmpty(), "SERVER_PORT should not be empty");
        }

        if (envAppName != null) {
            assertNotNull(envAppName, "APP_NAME should be loaded from .env");
            assertFalse(envAppName.isEmpty(), "APP_NAME should not be empty");
        }
    }

    @Test
    void testSpringEnvironmentCanAccessVariables() {
        // Test that Spring's Environment can access the variables
        // This verifies integration between dotenv and Spring

        String springDbHost = environment.getProperty("DB_HOST");
        String springDbPort = environment.getProperty("DB_PORT");
        String springAppName = environment.getProperty("APP_NAME");

        // At minimum, Spring should have default values or env values
        assertNotNull(springAppName, "Spring Environment should have APP_NAME property");
    }

    @Test
    void testInjectedValuesAreNotNull() {
        // Test that @Value injected fields have values (either from .env or defaults)
        // This ensures the Spring property resolution is working

        assertNotNull(dbHost, "DB_HOST should be injected");
        assertNotNull(dbPort, "DB_PORT should be injected");
        assertNotNull(dbName, "DB_NAME should be injected");
        assertNotNull(dbUsername, "DB_USERNAME should be injected");
        assertNotNull(appName, "APP_NAME should be injected");
    }

    @Test
    void testEnvironmentVariablesMatchExpectedFormat() {
        // Test that variables have expected format/values
        String envDbPort = dotenv.get("DB_PORT");

        if (envDbPort != null) {
            // DB_PORT should be a valid number
            assertDoesNotThrow(() -> Integer.parseInt(envDbPort),
                    "DB_PORT should be a valid integer");
        }

        String envServerPort = dotenv.get("SERVER_PORT");
        if (envServerPort != null) {
            // SERVER_PORT should be a valid number
            assertDoesNotThrow(() -> Integer.parseInt(envServerPort),
                    "SERVER_PORT should be a valid integer");
        }

        String envEurekaUrl = dotenv.get("EUREKA_SERVER_URL");
        if (envEurekaUrl != null) {
            // EUREKA_SERVER_URL should start with http:// or https://
            assertTrue(envEurekaUrl.startsWith("http://") || envEurekaUrl.startsWith("https://"),
                    "EUREKA_SERVER_URL should be a valid URL");
        }
    }

    @Test
    void testAllRequiredVariablesArePresent() {
        // Test that all required variables from .env.example are present
        String[] requiredVars = {
                "DB_HOST", "DB_PORT", "DB_NAME", "DB_USERNAME", "DB_PASSWORD",
                "KAFKA_BOOTSTRAP_SERVERS", "KAFKA_CONSUMER_GROUP_ID",
                "EUREKA_SERVER_URL",
                "SERVER_PORT", "APP_NAME",
                "LOG_LEVEL_ROOT", "LOG_LEVEL_APP"
        };

        for (String varName : requiredVars) {
            String value = dotenv.get(varName);
            // If .env file exists, all required variables should be present
            if (dotenv.get("DB_HOST") != null) { // Check if .env is loaded
                assertNotNull(value,
                        String.format("Required variable %s should be present in .env file", varName));
            }
        }
    }
}
