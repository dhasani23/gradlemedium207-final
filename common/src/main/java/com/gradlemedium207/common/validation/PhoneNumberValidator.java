package com.gradlemedium207.common.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Validator implementation for {@link ValidPhoneNumber} annotation
 * that performs phone number format validation based on country code.
 * 
 * This validator supports multiple country formats and provides
 * detailed validation for phone numbers according to country-specific
 * patterns.
 */
public class PhoneNumberValidator implements ConstraintValidator<ValidPhoneNumber, String> {
    
    /**
     * Country code for phone number validation
     */
    private String countryCode;
    
    /**
     * Map of country codes to their respective phone number regex patterns
     */
    private static final Map<String, Pattern> PHONE_PATTERNS = new HashMap<>();
    
    static {
        // United States: +1 followed by 10 digits, may include spaces, dashes, or parentheses
        PHONE_PATTERNS.put("US", Pattern.compile("^\\+?1[\\s-]?\\(?([0-9]{3})\\)?[\\s-]?([0-9]{3})[\\s-]?([0-9]{4})$"));
        
        // Canada: Similar to US format
        PHONE_PATTERNS.put("CA", Pattern.compile("^\\+?1[\\s-]?\\(?([0-9]{3})\\)?[\\s-]?([0-9]{3})[\\s-]?([0-9]{4})$"));
        
        // United Kingdom: +44 followed by 10 digits, various groupings
        PHONE_PATTERNS.put("GB", Pattern.compile("^\\+?44[\\s-]?\\(?0?[\\s-]?([0-9]{1,5})\\)?[\\s-]?([0-9]{3,8})[\\s-]?([0-9]{3,8})$"));
        
        // France: +33 followed by 9 digits
        PHONE_PATTERNS.put("FR", Pattern.compile("^\\+?33[\\s-]?\\(?0?[\\s-]?([0-9]{1,2})\\)?[\\s-]?([0-9]{2,3})[\\s-]?([0-9]{2,3})[\\s-]?([0-9]{2,3})$"));
        
        // International fallback pattern (less strict)
        PHONE_PATTERNS.put("INTL", Pattern.compile("^\\+?[0-9]{1,4}[\\s-]?(?:[0-9]{5,15})$"));
    }
    
    /**
     * Initializes the validator with the constraint annotation.
     * Extracts the country code from the annotation for later use during validation.
     * 
     * @param constraintAnnotation the annotation instance for a given element
     */
    @Override
    public void initialize(ValidPhoneNumber constraintAnnotation) {
        this.countryCode = constraintAnnotation.countryCode();
    }
    
    /**
     * Validates the phone number format based on the specified country code.
     * 
     * @param value the phone number value to validate
     * @param context context in which the constraint is evaluated
     * @return true if the phone number is valid, false otherwise
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are considered valid and should be handled by @NotNull annotation if needed
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        
        // Normalize the phone number by removing extra spaces
        String normalizedValue = value.trim();
        
        // Get the appropriate pattern based on country code
        Pattern pattern = PHONE_PATTERNS.get(countryCode);
        if (pattern == null) {
            // If country code is not supported, use international pattern
            pattern = PHONE_PATTERNS.get("INTL");
            
            // Log warning about unsupported country code
            // TODO: Add proper logging when logging framework is available
            System.out.println("Warning: Unsupported country code: " + countryCode + ". Using international pattern.");
        }
        
        // Validate the phone number against the pattern
        boolean isValidFormat = pattern.matcher(normalizedValue).matches();
        
        // Additional validation for specific countries
        if (isValidFormat && ("US".equals(countryCode) || "CA".equals(countryCode))) {
            // Check for invalid area codes in North America
            String areaCode = extractAreaCode(normalizedValue);
            if (areaCode != null) {
                // North American area codes cannot start with 0 or 1, and cannot have 9 as second digit if first digit is 1
                if (areaCode.startsWith("0") || areaCode.startsWith("1") || 
                    (areaCode.charAt(0) == '1' && areaCode.charAt(1) == '9')) {
                    isValidFormat = false;
                }
            }
        }
        
        if (!isValidFormat) {
            // FIXME: Customize error message based on country code
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Invalid phone number format for country code: " + countryCode)
                   .addConstraintViolation();
        }
        
        return isValidFormat;
    }
    
    /**
     * Extracts area code from North American phone numbers.
     * 
     * @param phoneNumber the phone number to extract area code from
     * @return the area code or null if it cannot be extracted
     */
    private String extractAreaCode(String phoneNumber) {
        // Remove country code prefix if present
        String normalized = phoneNumber.replaceAll("^\\+?1[\\s-]?", "");
        
        // Extract area code (first 3 digits)
        if (normalized.length() >= 3) {
            return normalized.replaceAll("[^0-9]", "").substring(0, 3);
        }
        
        return null;
    }
}