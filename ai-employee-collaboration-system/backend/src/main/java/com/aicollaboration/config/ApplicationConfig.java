package com.aicollaboration.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import jakarta.annotation.PostConstruct;

@Configuration
public class ApplicationConfig {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationConfig.class);

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    @Value("${app.name:AI Employee Collaboration System}")
    private String appName;

    @Value("${app.version:1.0.0}")
    private String appVersion;

    @Value("${logging.level.root:INFO}")
    private String logLevel;

    @Value("${logging.file.path:./logs}")
    private String logPath;

    @PostConstruct
    public void init() {
        logger.info("=".repeat(80));
        logger.info("{} v{}", appName, appVersion);
        logger.info("Active Profile: {}", activeProfile);
        logger.info("Log Level: {}", logLevel);
        logger.info("Log Path: {}", logPath);
        logger.info("=".repeat(80));
    }

    @Configuration
    @Profile("dev")
    public static class DevelopmentConfig {
        
        @PostConstruct
        public void initDev() {
            logger.info("Development mode enabled - Enhanced logging and debugging active");
        }
    }

    @Configuration
    @Profile("prod")
    public static class ProductionConfig {
        
        @PostConstruct
        public void initProd() {
            logger.info("Production mode enabled - Optimized for performance");
        }
    }

    @Configuration
    @Profile("test")
    public static class TestConfig {
        
        @PostConstruct
        public void initTest() {
            logger.info("Test mode enabled - Using test configurations");
        }
    }
}
