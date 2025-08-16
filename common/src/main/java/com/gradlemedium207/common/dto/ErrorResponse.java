package com.gradlemedium207.common.dto;

import java.util.HashMap;
import java.util.Map;

/**
 * Standardized error response DTO that contains error code, message, timestamp, 
 * and field-specific validation errors.
 * 
 * This class is used across all modules to provide a consistent error response format
 * for REST API endpoints. It includes information about the error such as:
 * - A unique error code identifying the type of error
 * - A human-readable error message
 * - The timestamp when the error occurred
 * - The request path where the error occurred
 * - A map of field-specific validation errors
 */
public class ErrorResponse {

    private String errorCode;
    private String message;
    private Long timestamp;
    private String path;
    private Map<String, String> validationErrors;

    /**
     * Default constructor initializes an empty validation errors map
     */
    public ErrorResponse() {
        this.timestamp = System.currentTimeMillis();
        this.validationErrors = new HashMap<>();
    }

    /**
     * Constructor with error code and message
     *
     * @param errorCode The unique error code
     * @param message The human-readable error message
     */
    public ErrorResponse(String errorCode, String message) {
        this();
        this.errorCode = errorCode;
        this.message = message;
    }

    /**
     * Constructor with error code, message, and path
     *
     * @param errorCode The unique error code
     * @param message The human-readable error message
     * @param path The request path where the error occurred
     */
    public ErrorResponse(String errorCode, String message, String path) {
        this(errorCode, message);
        this.path = path;
    }

    /**
     * Adds a field validation error to the validation errors map
     *
     * @param fieldName The name of the field with the validation error
     * @param errorMessage The validation error message
     * @return This ErrorResponse instance for method chaining
     */
    public ErrorResponse addValidationError(String fieldName, String errorMessage) {
        if (validationErrors == null) {
            validationErrors = new HashMap<>();
        }
        validationErrors.put(fieldName, errorMessage);
        return this;
    }

    /**
     * Adds multiple validation errors from the provided map
     *
     * @param errors Map of field names to error messages
     * @return This ErrorResponse instance for method chaining
     */
    public ErrorResponse addValidationErrors(Map<String, String> errors) {
        if (validationErrors == null) {
            validationErrors = new HashMap<>();
        }
        if (errors != null) {
            validationErrors.putAll(errors);
        }
        return this;
    }

    /**
     * Checks if the error response has any validation errors
     *
     * @return true if there are validation errors, false otherwise
     */
    public boolean hasValidationErrors() {
        return validationErrors != null && !validationErrors.isEmpty();
    }

    /**
     * Gets the error code
     *
     * @return The error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Sets the error code
     *
     * @param errorCode The error code to set
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Gets the error message
     *
     * @return The error message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the error message
     *
     * @param message The error message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the error timestamp
     *
     * @return The timestamp when the error occurred
     */
    public Long getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the error timestamp
     *
     * @param timestamp The timestamp to set
     */
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the request path
     *
     * @return The request path where the error occurred
     */
    public String getPath() {
        return path;
    }

    /**
     * Sets the request path
     *
     * @param path The request path to set
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Gets the validation errors map
     *
     * @return Map of field names to validation error messages
     */
    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    /**
     * Sets the validation errors map
     *
     * @param validationErrors Map of field names to validation error messages
     */
    public void setValidationErrors(Map<String, String> validationErrors) {
        this.validationErrors = validationErrors;
    }

    @Override
    public String toString() {
        return "ErrorResponse{" +
                "errorCode='" + errorCode + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", path='" + path + '\'' +
                ", validationErrors=" + validationErrors +
                '}';
    }
}