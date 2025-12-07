package com.datn.servicesv2.config;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class DotenvConfig {

    @PostConstruct
    public void loadEnv() {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .ignoreIfMissing() // Không báo lỗi nếu file .env không tồn tại
                    .load();

            // Load tất cả các biến từ .env vào System properties
            dotenv.entries().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();

                // Chỉ set nếu chưa có trong system properties hoặc environment variables
                if (System.getProperty(key) == null && System.getenv(key) == null) {
                    System.setProperty(key, value);
                    log.debug("Loaded environment variable: {} = {}", key,
                            key.contains("PASSWORD") ? "****" : value);
                }
            });

            log.info("Environment variables loaded successfully from .env file");
        } catch (Exception e) {
            log.warn("Could not load .env file: {}. Using default values or system environment variables.",
                    e.getMessage());
        }
    }
}
