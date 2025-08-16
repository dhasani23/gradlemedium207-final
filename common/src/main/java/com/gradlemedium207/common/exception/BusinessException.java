package com.gradlemedium207.common.exception;

/**
 * Business logic exception that represents errors in business rules validation and processing.
 * This exception is used when business constraints or business rules are violated during 
 * application processing.
 * 
 * It extends BaseException to leverage common exception handling functionality while
 * providing specific context for business logic failures.
 * 
 * Business exceptions are generally considered "expected" exceptions that are part of
 * normal application flow and should be handled appropriately in the business layer.
 */
public class BusinessException extends BaseException {
    
    private static final long serialVersionUID = 1L;

    /**
     * Default business error code used when no specific code is provided.
     */
    private static final String DEFAULT_BUSINESS_ERROR_CODE = "BUS-ERR";
    
    /**
     * Constructs a new BusinessException with the specified detail message.
     * Uses the default business error code.
     *
     * @param message the detail message describing the business rule violation
     */
    public BusinessException(String message) {
        super(message);
        // Set the default error code since none was provided
        setErrorCode(DEFAULT_BUSINESS_ERROR_CODE);
        // TODO: Consider setting a more specific default error code based on message content
    }

    /**
     * Constructs a new BusinessException with the specified detail message and error code.
     *
     * @param message   the detail message describing the business rule violation
     * @param errorCode the specific error code identifying the business rule violation
     */
    public BusinessException(String message, String errorCode) {
        super(message, errorCode);
        
        // FIXME: Add validation to ensure error codes follow the business error code format (e.g., BUS-XXX)
    }
    
    /**
     * Provides a standardized way to create business exceptions for common business rule violations.
     * 
     * @param businessRule the name or description of the business rule that was violated
     * @param entityType the type of entity involved in the rule violation
     * @return a new BusinessException with formatted message and appropriate error code
     */
    public static BusinessException ruleViolation(String businessRule, String entityType) {
        String message = String.format("Business rule violation: %s for %s", businessRule, entityType);
        String errorCode = "BUS-RULE-VIOLATION";
        return new BusinessException(message, errorCode);
    }
    
    /**
     * Provides a standardized way to create business exceptions for invalid state transitions.
     * 
     * @param entityType the type of entity with the invalid state transition
     * @param currentState the current state of the entity
     * @param targetState the target state that cannot be reached
     * @return a new BusinessException with formatted message and appropriate error code
     */
    public static BusinessException invalidStateTransition(String entityType, String currentState, String targetState) {
        String message = String.format("Invalid state transition for %s: cannot change from %s to %s", 
                entityType, currentState, targetState);
        String errorCode = "BUS-INVALID-STATE";
        return new BusinessException(message, errorCode);
    }
}