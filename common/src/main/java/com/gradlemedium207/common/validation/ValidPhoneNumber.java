package com.gradlemedium207.common.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom validation annotation for phone number validation with support
 * for different formats and countries.
 * 
 * This annotation can be used on fields, methods, or parameters that
 * represent phone numbers and need validation against country-specific
 * phone number formats.
 * 
 * Usage example:
 * {@code @ValidPhoneNumber(message = "Invalid phone number", countryCode = "US")}
 * private String phoneNumber;
 * 
 * @see PhoneNumberValidator
 */
@Documented
@Constraint(validatedBy = PhoneNumberValidator.class)
@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhoneNumber {
    
    /**
     * Returns the error message to be used when the validation fails.
     * 
     * @return the validation error message
     */
    String message() default "Invalid phone number format";
    
    /**
     * Returns the validation groups this constraint belongs to.
     * 
     * @return the validation groups
     */
    Class<?>[] groups() default {};
    
    /**
     * Returns the payload classes that can be attached to this constraint.
     * 
     * @return the payload classes
     */
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Returns the country code to use for phone number validation.
     * This allows the validator to apply country-specific formatting rules.
     * 
     * Common values include "US", "CA", "GB", "FR", etc. (ISO 3166-1 alpha-2 codes)
     * 
     * @return the country code for validation
     */
    String countryCode() default "US";
    
    /**
     * Defines several {@code @ValidPhoneNumber} annotations on the same element.
     */
    @Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER })
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        ValidPhoneNumber[] value();
    }
}