package com.gradlemedium207.common.util;

import com.gradlemedium207.common.exception.ValidationException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Utility class for common validation operations including email validation, phone number validation,
 * and data format validation. This class provides methods to validate various types of input data
 * and throw appropriate exceptions when validation fails.
 */
public final class ValidationUtils {

    // Regular expressions for various validations
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final String PHONE_REGEX = "^\\+?[0-9]{10,15}$";
    private static final String URL_REGEX = "^(https?|ftp)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]";
    private static final String IPV4_REGEX = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";
    private static final String IPV6_REGEX = "^(?:[0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$";
    
    // Pre-compiled patterns for better performance
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
    private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);
    private static final Pattern URL_PATTERN = Pattern.compile(URL_REGEX);
    private static final Pattern IPV4_PATTERN = Pattern.compile(IPV4_REGEX);
    private static final Pattern IPV6_PATTERN = Pattern.compile(IPV6_REGEX);

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ValidationUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Validates email address format.
     *
     * @param email the email address to validate
     * @return true if the email format is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates phone number format.
     * Accepts phone numbers with or without the '+' prefix and between 10-15 digits.
     *
     * @param phoneNumber the phone number to validate
     * @return true if the phone number format is valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Validates URL format.
     * Accepts http, https, and ftp protocols.
     *
     * @param url the URL to validate
     * @return true if the URL format is valid, false otherwise
     */
    public static boolean isValidUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        return URL_PATTERN.matcher(url).matches();
    }

    /**
     * Validates IP address format (supports both IPv4 and IPv6).
     *
     * @param ipAddress the IP address to validate
     * @return true if the IP address format is valid, false otherwise
     */
    public static boolean isValidIPAddress(String ipAddress) {
        if (ipAddress == null || ipAddress.trim().isEmpty()) {
            return false;
        }
        return IPV4_PATTERN.matcher(ipAddress).matches() || 
               IPV6_PATTERN.matcher(ipAddress).matches();
    }

    /**
     * Validates that a field is not null or empty.
     *
     * @param value the value to validate
     * @param fieldName the name of the field being validated
     * @throws ValidationException if the value is null or empty
     */
    public static void validateRequired(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException("Required field is missing")
                    .addFieldError(fieldName, "Field cannot be null");
        }
        
        // Check for empty strings or empty collections/arrays
        if (value instanceof String && ((String) value).trim().isEmpty()) {
            throw new ValidationException("Required field is empty")
                    .addFieldError(fieldName, "Field cannot be empty");
        }
    }

    /**
     * Validates string length against minimum and maximum bounds.
     *
     * @param value the string to validate
     * @param minLength the minimum allowed length
     * @param maxLength the maximum allowed length
     * @param fieldName the name of the field being validated
     * @throws ValidationException if the string length is outside the specified bounds
     */
    public static void validateLength(String value, int minLength, int maxLength, String fieldName) {
        // First check if value is required
        validateRequired(value, fieldName);
        
        int length = value.length();
        Map<String, String> errors = new HashMap<>();
        
        if (length < minLength) {
            errors.put(fieldName, "Field must be at least " + minLength + " characters long");
        }
        
        if (length > maxLength) {
            errors.put(fieldName, "Field cannot exceed " + maxLength + " characters");
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException("Value length validation failed", errors);
        }
    }

    /**
     * Validates that a numeric value falls within the specified range.
     *
     * @param value the numeric value to validate
     * @param min the minimum allowed value
     * @param max the maximum allowed value
     * @param fieldName the name of the field being validated
     * @throws ValidationException if the value is outside the specified range
     */
    public static void validateRange(Number value, Number min, Number max, String fieldName) {
        // First check if value is required
        validateRequired(value, fieldName);
        
        double doubleValue = value.doubleValue();
        double doubleMin = min.doubleValue();
        double doubleMax = max.doubleValue();
        
        if (doubleValue < doubleMin || doubleValue > doubleMax) {
            throw new ValidationException("Value out of range")
                    .addFieldError(fieldName, 
                            "Field must be between " + min + " and " + max + " (inclusive)");
        }
    }

    /**
     * Validates string against a regular expression pattern.
     *
     * @param value the string to validate
     * @param pattern the regular expression pattern to match against
     * @param fieldName the name of the field being validated
     * @throws ValidationException if the string does not match the pattern
     */
    public static void validatePattern(String value, String pattern, String fieldName) {
        // First check if value is required
        validateRequired(value, fieldName);
        
        // FIXME: Consider caching commonly used patterns for better performance
        if (!Pattern.matches(pattern, value)) {
            throw new ValidationException("Invalid format")
                    .addFieldError(fieldName, "Field does not match required pattern");
        }
    }
    
    // TODO: Add more validation methods for common use cases like:
    // - Date format validation
    // - Credit card validation
    // - Postal/ZIP code validation
    // - ISBN/EAN validation
    
    /**
     * Helper method to combine multiple validation errors.
     *
     * @param exceptions list of validation exceptions to combine
     * @return a combined validation exception
     */
    public static ValidationException combineValidationExceptions(ValidationException... exceptions) {
        Map<String, String> combinedErrors = new HashMap<>();
        StringBuilder combinedMessage = new StringBuilder("Multiple validation errors: ");
        
        boolean first = true;
        for (ValidationException ex : exceptions) {
            if (ex == null) continue;
            
            if (!first) {
                combinedMessage.append("; ");
            }
            combinedMessage.append(ex.getMessage());
            first = false;
            
            combinedErrors.putAll(ex.getFieldErrors());
        }
        
        return new ValidationException(combinedMessage.toString(), combinedErrors);
    }
}