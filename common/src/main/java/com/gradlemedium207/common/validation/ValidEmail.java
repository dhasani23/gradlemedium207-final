package com.gradlemedium207.common.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom validation annotation for email address validation with configurable validation rules.
 * 
 * This annotation can be used on fields, methods, or parameters that represent email addresses
 * to enforce proper email format according to RFC 5322 standards with additional customizable 
 * validation rules.
 * 
 * Example usage:
 * {@code
 *     @ValidEmail(message = "Please provide a valid email address")
 *     private String email;
 * }
 *
 * @see EmailValidator
 */
@Documented
@Constraint(validatedBy = EmailValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmail {

    /**
     * Returns the validation error message to be used when the email validation fails.
     * 
     * @return the error message
     */
    String message() default "Invalid email format";

    /**
     * Returns the validation groups this constraint belongs to.
     * 
     * @return the validation groups
     */
    Class<?>[] groups() default {};

    /**
     * Returns the payload classes that can be attached to this constraint.
     * Payloads are typically used to carry metadata information consumed by a validation client.
     * 
     * @return the payload classes
     */
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Defines several {@code @ValidEmail} annotations on the same element.
     */
    @Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        ValidEmail[] value();
    }
}