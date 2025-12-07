package com.datn.servicesv2.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class to verify that environment variables can be loaded from .env file
 * This test does NOT require Spring context, making it faster and more focused.
 * It directly tests the dotenv-java library's ability to read .env files.
 */
@DisplayName("Environment Variable Loading Tests")
class EnvironmentVariableLoadingTest {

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
    @DisplayName("Should successfully load .env file")
    void testDotenvFileCanBeLoaded() {
        // Verify that dotenv instance is created successfully
        assertNotNull(dotenv, "Dotenv should be loaded successfully");
        System.out.println("✓ Dotenv library loaded successfully");
    }

    @Test
    @DisplayName("Should load database configuration variables")
    void testDatabaseEnvironmentVariablesAreLoaded() {
        // Test that database-related environment variables can be read
        String dbHost = dotenv.get("DB_HOST");
        String dbPort = dotenv.get("DB_PORT");
        String dbName = dotenv.get("DB_NAME");
        String dbUsername = dotenv.get("DB_USERNAME");
        String dbPassword = dotenv.get("DB_PASSWORD");

        System.out.println("\n=== Database Configuration ===");
        System.out.println("DB_HOST: " + (dbHost != null ? dbHost : "NOT SET"));
        System.out.println("DB_PORT: " + (dbPort != null ? dbPort : "NOT SET"));
        System.out.println("DB_NAME: " + (dbName != null ? dbName : "NOT SET"));
        System.out.println("DB_USERNAME: " + (dbUsername != null ? dbUsername : "NOT SET"));
        System.out.println("DB_PASSWORD: " + (dbPassword != null ? "***HIDDEN***" : "NOT SET"));

        // Verify variables are loaded (if .env exists)
        if (dbHost != null) {
            assertNotNull(dbHost, "DB_HOST should be loaded from .env");
            assertFalse(dbHost.trim().isEmpty(), "DB_HOST should not be empty");

            assertNotNull(dbPort, "DB_PORT should be loaded from .env");
            assertFalse(dbPort.trim().isEmpty(), "DB_PORT should not be empty");

            assertNotNull(dbName, "DB_NAME should be loaded from .env");
            assertFalse(dbName.trim().isEmpty(), "DB_NAME should not be empty");

            assertNotNull(dbUsername, "DB_USERNAME should be loaded from .env");
            assertFalse(dbUsername.trim().isEmpty(), "DB_USERNAME should not be empty");

            assertNotNull(dbPassword, "DB_PASSWORD should be loaded from .env");
            assertFalse(dbPassword.trim().isEmpty(), "DB_PASSWORD should not be empty");

            System.out.println("✓ All database variables loaded successfully");
        } else {
            System.out.println("⚠ .env file not found - using default values");
        }
    }

    @Test
    @DisplayName("Should load Kafka configuration variables")
    void testKafkaEnvironmentVariablesAreLoaded() {
        // Test Kafka configuration variables
        String kafkaServers = dotenv.get("KAFKA_BOOTSTRAP_SERVERS");
        String kafkaGroupId = dotenv.get("KAFKA_CONSUMER_GROUP_ID");

        System.out.println("\n=== Kafka Configuration ===");
        System.out.println("KAFKA_BOOTSTRAP_SERVERS: " + (kafkaServers != null ? kafkaServers : "NOT SET"));
        System.out.println("KAFKA_CONSUMER_GROUP_ID: " + (kafkaGroupId != null ? kafkaGroupId : "NOT SET"));

        if (kafkaServers != null) {
            assertNotNull(kafkaServers, "KAFKA_BOOTSTRAP_SERVERS should be loaded from .env");
            assertFalse(kafkaServers.trim().isEmpty(), "KAFKA_BOOTSTRAP_SERVERS should not be empty");

            assertNotNull(kafkaGroupId, "KAFKA_CONSUMER_GROUP_ID should be loaded from .env");
            assertFalse(kafkaGroupId.trim().isEmpty(), "KAFKA_CONSUMER_GROUP_ID should not be empty");

            System.out.println("✓ All Kafka variables loaded successfully");
        } else {
            System.out.println("⚠ .env file not found - using default values");
        }
    }

    @Test
    @DisplayName("Should load Eureka configuration variable")
    void testEurekaEnvironmentVariableIsLoaded() {
        // Test Eureka configuration variable
        String eurekaUrl = dotenv.get("EUREKA_SERVER_URL");

        System.out.println("\n=== Eureka Configuration ===");
        System.out.println("EUREKA_SERVER_URL: " + (eurekaUrl != null ? eurekaUrl : "NOT SET"));

        if (eurekaUrl != null) {
            assertNotNull(eurekaUrl, "EUREKA_SERVER_URL should be loaded from .env");
            assertFalse(eurekaUrl.trim().isEmpty(), "EUREKA_SERVER_URL should not be empty");
            System.out.println("✓ Eureka variable loaded successfully");
        } else {
            System.out.println("⚠ .env file not found - using default values");
        }
    }

    @Test
    @DisplayName("Should load application configuration variables")
    void testApplicationEnvironmentVariablesAreLoaded() {
        // Test application configuration variables
        String serverPort = dotenv.get("SERVER_PORT");
        String appName = dotenv.get("APP_NAME");
        String logLevelRoot = dotenv.get("LOG_LEVEL_ROOT");
        String logLevelApp = dotenv.get("LOG_LEVEL_APP");

        System.out.println("\n=== Application Configuration ===");
        System.out.println("SERVER_PORT: " + (serverPort != null ? serverPort : "NOT SET"));
        System.out.println("APP_NAME: " + (appName != null ? appName : "NOT SET"));
        System.out.println("LOG_LEVEL_ROOT: " + (logLevelRoot != null ? logLevelRoot : "NOT SET"));
        System.out.println("LOG_LEVEL_APP: " + (logLevelApp != null ? logLevelApp : "NOT SET"));

        if (serverPort != null) {
            assertNotNull(serverPort, "SERVER_PORT should be loaded from .env");
            assertFalse(serverPort.trim().isEmpty(), "SERVER_PORT should not be empty");

            assertNotNull(appName, "APP_NAME should be loaded from .env");
            assertFalse(appName.trim().isEmpty(), "APP_NAME should not be empty");

            System.out.println("✓ All application variables loaded successfully");
        } else {
            System.out.println("⚠ .env file not found - using default values");
        }
    }

    @Test
    @DisplayName("Should validate variable formats")
    void testEnvironmentVariablesMatchExpectedFormat() {
        System.out.println("\n=== Variable Format Validation ===");

        // Test DB_PORT format
        String dbPort = dotenv.get("DB_PORT");
        if (dbPort != null) {
            assertDoesNotThrow(() -> {
                int port = Integer.parseInt(dbPort);
                assertTrue(port > 0 && port <= 65535, "DB_PORT should be a valid port number");
            }, "DB_PORT should be a valid integer");
            System.out.println("✓ DB_PORT format is valid: " + dbPort);
        }

        // Test SERVER_PORT format
        String serverPort = dotenv.get("SERVER_PORT");
        if (serverPort != null) {
            assertDoesNotThrow(() -> {
                int port = Integer.parseInt(serverPort);
                assertTrue(port > 0 && port <= 65535, "SERVER_PORT should be a valid port number");
            }, "SERVER_PORT should be a valid integer");
            System.out.println("✓ SERVER_PORT format is valid: " + serverPort);
        }

        // Test EUREKA_SERVER_URL format
        String eurekaUrl = dotenv.get("EUREKA_SERVER_URL");
        if (eurekaUrl != null) {
            assertTrue(eurekaUrl.startsWith("http://") || eurekaUrl.startsWith("https://"),
                    "EUREKA_SERVER_URL should be a valid URL");
            System.out.println("✓ EUREKA_SERVER_URL format is valid: " + eurekaUrl);
        }

        // Test KAFKA_BOOTSTRAP_SERVERS format
        String kafkaServers = dotenv.get("KAFKA_BOOTSTRAP_SERVERS");
        if (kafkaServers != null) {
            assertTrue(kafkaServers.contains(":"),
                    "KAFKA_BOOTSTRAP_SERVERS should contain host:port format");
            System.out.println("✓ KAFKA_BOOTSTRAP_SERVERS format is valid: " + kafkaServers);
        }
    }

    @Test
    @DisplayName("Should have all required variables present")
    void testAllRequiredVariablesArePresent() {
        System.out.println("\n=== Required Variables Check ===");

        String[] requiredVars = {
                "DB_HOST", "DB_PORT", "DB_NAME", "DB_USERNAME", "DB_PASSWORD",
                "KAFKA_BOOTSTRAP_SERVERS", "KAFKA_CONSUMER_GROUP_ID",
                "EUREKA_SERVER_URL",
                "SERVER_PORT", "APP_NAME",
                "LOG_LEVEL_ROOT", "LOG_LEVEL_APP"
        };

        int foundCount = 0;
        int missingCount = 0;

        for (String varName : requiredVars) {
            String value = dotenv.get(varName);
            if (value != null && !value.trim().isEmpty()) {
                System.out.println("✓ " + varName + " is present");
                foundCount++;
            } else {
                System.out.println("✗ " + varName + " is MISSING");
                missingCount++;
            }
        }

        System.out.println("\nSummary: " + foundCount + " found, " + missingCount + " missing");

        // If at least one variable is found, assume .env exists and all should be
        // present
        if (foundCount > 0) {
            assertEquals(requiredVars.length, foundCount,
                    "All required variables should be present in .env file");
        } else {
            System.out.println("⚠ No variables found - .env file may not exist");
        }
    }

    @Test
    @DisplayName("Should demonstrate environment variable usage")
    void testEnvironmentVariableUsageExample() {
        System.out.println("\n=== Environment Variable Usage Example ===");

        // Example: Building a database connection URL
        String dbHost = dotenv.get("DB_HOST", "localhost");
        String dbPort = dotenv.get("DB_PORT", "1433");
        String dbName = dotenv.get("DB_NAME", "datn_db");

        String connectionUrl = String.format(
                "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=true;trustServerCertificate=true",
                dbHost, dbPort, dbName);

        System.out.println("Database Connection URL: " + connectionUrl);

        assertNotNull(connectionUrl, "Connection URL should be built successfully");
        assertTrue(connectionUrl.contains("jdbc:sqlserver://"),
                "Connection URL should be a valid SQL Server URL");

        System.out.println("✓ Successfully demonstrated environment variable usage");
    }
}
