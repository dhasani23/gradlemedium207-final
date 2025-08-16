package com.gradlemedium207.config.swagger;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

/**
 * Configuration class for Swagger/OpenAPI documentation.
 * This class sets up Swagger documentation for the API, providing interactive
 * documentation and client SDK generation capabilities.
 */
@Configuration
public class SwaggerConfiguration extends WebMvcConfigurerAdapter {

    /**
     * Configure resource handlers for Swagger UI resources.
     * This ensures that Swagger UI static resources are properly served.
     * 
     * @param registry the resource handler registry
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // TODO: Review paths if application uses custom context path
        registry.addResourceHandler("swagger-ui.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");
    }
}