package com.gradlemedium207.common.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validator implementation for {@link ValidEmail} annotation that performs email format validation.
 * This validator checks if the given string is a valid email address according to RFC 5322 standards.
 * 
 * The validator uses a regular expression pattern to validate email addresses, covering most
 * common email formats while rejecting obviously invalid ones. The pattern checks for:
 * - Local part (before @) containing allowed characters
 * - Domain part (after @) with proper domain name format
 * - Proper structure with exactly one @ symbol
 * - Appropriate length constraints
 *
 * @see ValidEmail
 */
public class EmailValidator implements ConstraintValidator<ValidEmail, String> {
    
    // Regular expression pattern for email validation
    private static final String EMAIL_PATTERN = 
        "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@" +
        "[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?" +
        "(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$";

    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);
    
    // Maximum allowed length for email addresses
    private static final int MAX_EMAIL_LENGTH = 254;

    /**
     * Initializes the validator with the constraint annotation.
     * This method is called when the validator is initialized for a field.
     *
     * @param constraintAnnotation the annotation instance for a given element
     */
    @Override
    public void initialize(ValidEmail constraintAnnotation) {
        // No additional initialization needed for this validator
        // Could be extended to support configurable regex patterns or other options
    }

    /**
     * Validates the email address format.
     * 
     * The validation logic checks:
     * 1. If the value is null or empty (null is considered valid as nullability is handled separately)
     * 2. If the email length is within acceptable limits
     * 3. If the email matches the standard email pattern
     * 4. If the email contains valid characters and structure
     *
     * @param value the email address to validate
     * @param context context in which the constraint is evaluated
     * @return true if the email is valid or null, false otherwise
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are considered valid as nullability should be handled by @NotNull
        if (value == null || value.isEmpty()) {
            return true;
        }
        
        // Check if email exceeds maximum length
        if (value.length() > MAX_EMAIL_LENGTH) {
            return false;
        }
        
        // Validate email format using regex pattern
        Matcher matcher = pattern.matcher(value);
        boolean matches = matcher.matches();
        
        // Additional validation checks could be added here
        if (matches) {
            // Verify domain has at least one dot
            int atIndex = value.lastIndexOf('@');
            if (atIndex != -1) {
                String domain = value.substring(atIndex + 1);
                if (!domain.contains(".")) {
                    return false;
                }
                
                // FIXME: Consider adding DNS lookup for domain validation in production
            }
        }
        
        return matches;
    }
    
    // TODO: Add method for more detailed validation error messages when needed
    // TODO: Consider adding an option to check for disposable email domains
}