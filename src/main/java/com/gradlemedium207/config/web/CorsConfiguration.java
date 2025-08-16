package com.gradlemedium207.config.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

/**
 * CORS configuration that defines cross-origin resource sharing policies for web requests, 
 * enabling frontend applications to access the API.
 * 
 * This configuration allows specified origins to access the API endpoints and defines
 * which HTTP methods and headers are permitted in cross-origin requests.
 */
@Configuration
public class CorsConfiguration extends WebMvcConfigurerAdapter {

    private static final String[] ALLOWED_ORIGINS = {
        "http://localhost:3000",
        "http://localhost:8080",
        "https://gradlemedium207.com"
    };
    
    private static final String[] ALLOWED_METHODS = {
        "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
    };
    
    private static final String[] ALLOWED_HEADERS = {
        "Authorization", "Content-Type", "Accept", "Origin", 
        "X-Requested-With", "Access-Control-Request-Method", 
        "Access-Control-Request-Headers"
    };
    
    private static final long MAX_AGE = 3600;

    /**
     * Configures CORS mappings for cross-origin requests.
     * This allows the specified origins to access the API endpoints with the defined methods.
     * 
     * @param registry The CORS registry to configure
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(ALLOWED_ORIGINS)
                .allowedMethods(ALLOWED_METHODS)
                .allowedHeaders(ALLOWED_HEADERS)
                .allowCredentials(true)
                .maxAge(MAX_AGE);
                
        // TODO: Configure environment-specific CORS settings
        // FIXME: Review security implications of allowing credentials
    }
}