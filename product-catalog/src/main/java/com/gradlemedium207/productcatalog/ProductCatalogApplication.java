package com.gradlemedium207.productcatalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application class for the ProductCatalog module with Spring Boot configuration.
 * This class bootstraps the Spring Boot application for the product catalog functionality.
 * 
 * The Product Catalog module is responsible for managing product information, categories,
 * inventory tracking, pricing, and search capabilities.
 *
 * @author gradlemedium207
 * @version 1.0
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.gradlemedium207.productcatalog", "com.gradlemedium207.common"})
public class ProductCatalogApplication {

    private static final Logger logger = LoggerFactory.getLogger(ProductCatalogApplication.class);
    
    /**
     * Main method to bootstrap the Spring Boot application.
     * This method starts the ProductCatalog Spring Boot application with the provided arguments.
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        try {
            logger.info("Starting ProductCatalog Application...");
            SpringApplication.run(ProductCatalogApplication.class, args);
            logger.info("ProductCatalog Application started successfully");
        } catch (Exception e) {
            logger.error("Failed to start ProductCatalog Application", e);
            
            // TODO: Implement more robust error handling strategy
            // FIXME: Consider adding application-specific recovery logic
            
            throw new RuntimeException("Application failed to start", e);
        }
    }
}