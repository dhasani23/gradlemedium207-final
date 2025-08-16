package com.gradlemedium207.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties class that binds application-specific configuration
 * properties from application.yml or application.properties files.
 * 
 * This class centralizes all the configuration properties used across the application
 * and provides type-safe access to these properties.
 */
@Component
@ConfigurationProperties(prefix = "application")
public class ApplicationProperties {
    
    /**
     * The port on which the server should run.
     * Typically set to 8080 for development and may vary for different environments.
     */
    private int serverPort;
    
    /**
     * The database connection URL.
     * Format: jdbc:mysql://hostname:port/database
     */
    private String databaseUrl;
    
    /**
     * Username for database authentication.
     */
    private String databaseUsername;
    
    /**
     * Password for database authentication.
     * TODO: Consider using encrypted properties or a secret management service for production
     */
    private String databasePassword;
    
    /**
     * Secret key used for JWT token generation and validation.
     * FIXME: Should be at least 256 bits (32 characters) for security
     */
    private String jwtSecret;
    
    /**
     * JWT token expiration time in milliseconds.
     * Default values typically range from 3600000 (1 hour) to 86400000 (24 hours)
     */
    private long jwtExpirationMs;

    /**
     * Gets the configured server port.
     *
     * @return the server port number
     */
    public int getServerPort() {
        // Ensure we return a valid port number
        if (serverPort <= 0 || serverPort > 65535) {
            // FIXME: Log a warning that we're using a default port
            return 8080; // Default port if not configured or invalid
        }
        return serverPort;
    }

    /**
     * Sets the server port.
     *
     * @param serverPort the port number to set
     * @throws IllegalArgumentException if the port number is invalid
     */
    public void setServerPort(int serverPort) {
        if (serverPort <= 0 || serverPort > 65535) {
            throw new IllegalArgumentException("Server port must be between 1 and 65535");
        }
        this.serverPort = serverPort;
    }

    /**
     * Gets the database URL.
     *
     * @return the database connection URL
     */
    public String getDatabaseUrl() {
        return databaseUrl;
    }

    /**
     * Sets the database URL.
     *
     * @param databaseUrl the database connection URL to set
     */
    public void setDatabaseUrl(String databaseUrl) {
        // Basic validation to ensure URL is not empty
        if (databaseUrl == null || databaseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Database URL cannot be null or empty");
        }
        this.databaseUrl = databaseUrl;
    }

    /**
     * Gets the database username.
     *
     * @return the database username
     */
    public String getDatabaseUsername() {
        return databaseUsername;
    }

    /**
     * Sets the database username.
     *
     * @param databaseUsername the database username to set
     */
    public void setDatabaseUsername(String databaseUsername) {
        this.databaseUsername = databaseUsername;
    }

    /**
     * Gets the database password.
     *
     * @return the database password
     */
    public String getDatabasePassword() {
        return databasePassword;
    }

    /**
     * Sets the database password.
     *
     * @param databasePassword the database password to set
     */
    public void setDatabasePassword(String databasePassword) {
        this.databasePassword = databasePassword;
    }

    /**
     * Gets the JWT secret key.
     *
     * @return the JWT secret key
     */
    public String getJwtSecret() {
        return jwtSecret;
    }

    /**
     * Sets the JWT secret key.
     *
     * @param jwtSecret the JWT secret key to set
     */
    public void setJwtSecret(String jwtSecret) {
        // Validate minimum length for security
        if (jwtSecret != null && jwtSecret.length() < 32) {
            // TODO: Log a warning about insufficient secret length
        }
        this.jwtSecret = jwtSecret;
    }

    /**
     * Gets the JWT token expiration time in milliseconds.
     *
     * @return the JWT expiration time in milliseconds
     */
    public long getJwtExpirationMs() {
        return jwtExpirationMs;
    }

    /**
     * Sets the JWT token expiration time.
     *
     * @param jwtExpirationMs the JWT expiration time in milliseconds to set
     */
    public void setJwtExpirationMs(long jwtExpirationMs) {
        // Basic validation to ensure positive value
        if (jwtExpirationMs <= 0) {
            throw new IllegalArgumentException("JWT expiration time must be positive");
        }
        this.jwtExpirationMs = jwtExpirationMs;
    }

    /**
     * Validates the minimum required configuration properties.
     * This method can be called during application startup to ensure
     * all required properties are set correctly.
     * 
     * @return true if all required properties are valid
     * @throws IllegalStateException if any required property is invalid
     */
    public boolean validateRequiredProperties() {
        if (databaseUrl == null || databaseUrl.trim().isEmpty()) {
            throw new IllegalStateException("Database URL is required");
        }
        if (databaseUsername == null || databaseUsername.trim().isEmpty()) {
            throw new IllegalStateException("Database username is required");
        }
        if (jwtSecret == null || jwtSecret.trim().isEmpty()) {
            throw new IllegalStateException("JWT secret is required");
        }
        if (jwtExpirationMs <= 0) {
            throw new IllegalStateException("JWT expiration time must be positive");
        }
        return true;
    }
}