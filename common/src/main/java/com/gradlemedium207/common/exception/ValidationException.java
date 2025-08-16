package com.gradlemedium207.common.exception;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Exception for data validation failures with support for field-level error messages.
 * This exception should be thrown when input data fails validation rules, providing
 * detailed information about which fields failed validation and why.
 *
 * The field errors are stored as a map where the keys are field names and the values
 * are the corresponding error messages explaining why validation failed for that field.
 */
public class ValidationException extends BaseException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Map containing field-specific validation errors where:
     * - Key: The name of the field that failed validation
     * - Value: The error message explaining why the field validation failed
     */
    private Map<String, String> fieldErrors;

    /**
     * Constructs a new ValidationException with the specified detail message.
     *
     * @param message the detail message (which is saved for later retrieval by the {@link #getMessage()} method)
     */
    public ValidationException(String message) {
        super(message);
        this.fieldErrors = new HashMap<>();
    }

    /**
     * Constructs a new ValidationException with the specified detail message and field errors.
     *
     * @param message     the detail message
     * @param fieldErrors map of field names to validation error messages
     */
    public ValidationException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors != null ? new HashMap<>(fieldErrors) : new HashMap<>();
    }
    
    /**
     * Constructs a new ValidationException with the specified detail message, error code and field errors.
     * 
     * @param message     the detail message
     * @param errorCode   the error code identifying the exception type
     * @param fieldErrors map of field names to validation error messages
     */
    public ValidationException(String message, String errorCode, Map<String, String> fieldErrors) {
        super(message, errorCode);
        this.fieldErrors = fieldErrors != null ? new HashMap<>(fieldErrors) : new HashMap<>();
    }

    /**
     * Gets an unmodifiable view of the field validation errors.
     *
     * @return unmodifiable map of field validation errors
     */
    public Map<String, String> getFieldErrors() {
        return Collections.unmodifiableMap(fieldErrors);
    }

    /**
     * Sets the field validation errors.
     *
     * @param fieldErrors map of field names to validation error messages
     */
    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors != null ? new HashMap<>(fieldErrors) : new HashMap<>();
    }
    
    /**
     * Adds a single field error to the existing field errors map.
     *
     * @param field   name of the field that failed validation
     * @param message error message explaining why validation failed
     * @return this exception instance for method chaining
     */
    public ValidationException addFieldError(String field, String message) {
        if (field != null && message != null) {
            this.fieldErrors.put(field, message);
        }
        return this;
    }
    
    /**
     * Checks if there are any field errors.
     *
     * @return true if there are field errors, false otherwise
     */
    public boolean hasFieldErrors() {
        return !fieldErrors.isEmpty();
    }
    
    /**
     * Gets the number of field errors.
     *
     * @return the number of field errors
     */
    public int getFieldErrorCount() {
        return fieldErrors.size();
    }
    
    /**
     * Returns a string representation of the field errors for debugging purposes.
     *
     * @return a formatted string with all field errors
     */
    public String formatFieldErrors() {
        if (fieldErrors.isEmpty()) {
            return "No field errors";
        }
        
        StringBuilder sb = new StringBuilder("Field errors: ");
        boolean first = true;
        for (Map.Entry<String, String> entry : fieldErrors.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append("[").append(entry.getKey()).append("=").append(entry.getValue()).append("]");
            first = false;
        }
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return super.toString() + " " + formatFieldErrors();
    }
}