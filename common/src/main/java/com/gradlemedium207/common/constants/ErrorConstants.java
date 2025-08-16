package com.gradlemedium207.common.constants;

/**
 * Constants class containing all error codes, error messages, and exception-related constants 
 * used across the application.
 * 
 * This class centralizes all error-related constants to ensure consistency throughout the system.
 * By using these constants, the application provides standardized error handling and reporting.
 * 
 * @since 1.0.0
 */
public final class ErrorConstants {

    // Prevent instantiation
    private ErrorConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Error code constants used across the application
     */
    public static final String VALIDATION_ERROR = "ERR-VAL-001";
    public static final String BUSINESS_ERROR = "ERR-BUS-001";
    public static final String RESOURCE_NOT_FOUND = "ERR-RES-001";
    public static final String INTERNAL_SERVER_ERROR = "ERR-SYS-001";
    public static final String INVALID_REQUEST = "ERR-REQ-001";
    public static final String UNAUTHORIZED_ACCESS = "ERR-SEC-001";
    public static final String DUPLICATE_RESOURCE = "ERR-DUP-001";

    /**
     * General error message templates
     */
    public static final String VALIDATION_ERROR_MESSAGE = "Data validation failed: %s";
    public static final String RESOURCE_NOT_FOUND_MESSAGE = "Requested resource not found: %s";
    public static final String INTERNAL_SERVER_ERROR_MESSAGE = "An unexpected error occurred while processing your request";
    public static final String UNAUTHORIZED_ACCESS_MESSAGE = "Unauthorized access attempt detected";
    public static final String INVALID_REQUEST_MESSAGE = "The request is invalid or malformed";
    public static final String DUPLICATE_RESOURCE_MESSAGE = "Resource already exists: %s";
    public static final String BUSINESS_RULE_VIOLATION_MESSAGE = "Business rule violation: %s";
    
    /**
     * HTTP status code constants
     * These are defined here for convenience but should match Spring's HttpStatus values
     */
    public static final int HTTP_BAD_REQUEST = 400;
    public static final int HTTP_UNAUTHORIZED = 401;
    public static final int HTTP_FORBIDDEN = 403;
    public static final int HTTP_NOT_FOUND = 404;
    public static final int HTTP_CONFLICT = 409;
    public static final int HTTP_INTERNAL_SERVER_ERROR = 500;
    
    /**
     * Common validation error keys
     */
    public static final String FIELD_REQUIRED = "field.required";
    public static final String FIELD_INVALID_FORMAT = "field.invalid.format";
    public static final String FIELD_MIN_LENGTH = "field.min.length";
    public static final String FIELD_MAX_LENGTH = "field.max.length";
    public static final String FIELD_MIN_VALUE = "field.min.value";
    public static final String FIELD_MAX_VALUE = "field.max.value";
    
    // FIXME: Consider moving HTTP status codes to a separate HttpConstants class if this grows too large
    
    // TODO: Add specific error codes for each module as the application grows
    // TODO: Consider implementing an error registry mechanism to map error codes to messages
}