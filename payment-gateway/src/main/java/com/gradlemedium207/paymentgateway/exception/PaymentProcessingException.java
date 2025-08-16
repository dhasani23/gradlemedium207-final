package com.gradlemedium207.paymentgateway.exception;

import com.gradlemedium207.common.exception.BaseException;

/**
 * Custom exception for payment processing failures with detailed error codes and messages.
 * This exception is thrown when payment processing operations fail due to various reasons
 * such as declined transactions, invalid payment details, gateway errors, etc.
 * 
 * The exception includes a specific error code that helps identify the exact nature
 * of the payment failure, which can be used for appropriate client-side handling
 * and internationalization of error messages.
 */
public class PaymentProcessingException extends BaseException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Specific error code for the payment failure.
     * Common codes include:
     * - PAYMENT_DECLINED: Payment was declined by the payment provider
     * - INSUFFICIENT_FUNDS: Insufficient funds in the account
     * - INVALID_CARD: Card information is invalid
     * - EXPIRED_CARD: Card has expired
     * - GATEWAY_ERROR: Payment gateway error occurred
     * - PROCESSING_ERROR: General processing error
     */
    private String errorCode;
    
    /**
     * Constructor with message.
     * 
     * @param message the detail message
     */
    public PaymentProcessingException(String message) {
        super(message);
    }
    
    /**
     * Constructor with message and error code.
     * 
     * @param message the detail message
     * @param errorCode the specific error code for the payment failure
     */
    public PaymentProcessingException(String message, String errorCode) {
        super(message, errorCode);
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor with message, error code, and cause.
     * 
     * @param message the detail message
     * @param errorCode the specific error code for the payment failure
     * @param cause the cause of the exception
     */
    public PaymentProcessingException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor with message and cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public PaymentProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Gets the error code associated with this payment processing exception.
     * 
     * @return the payment-specific error code
     */
    @Override
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Sets the error code for this payment processing exception.
     * 
     * @param errorCode the payment-specific error code to set
     */
    @Override
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
        super.setErrorCode(errorCode);
    }
    
    /**
     * Creates a new PaymentProcessingException for a declined payment.
     * 
     * @param message additional details about the declined payment
     * @return a new PaymentProcessingException with PAYMENT_DECLINED error code
     */
    public static PaymentProcessingException paymentDeclined(String message) {
        return new PaymentProcessingException(message, "PAYMENT_DECLINED");
    }
    
    /**
     * Creates a new PaymentProcessingException for gateway errors.
     * 
     * @param message details about the gateway error
     * @param cause the underlying cause of the gateway error
     * @return a new PaymentProcessingException with GATEWAY_ERROR error code
     */
    public static PaymentProcessingException gatewayError(String message, Throwable cause) {
        return new PaymentProcessingException(message, "GATEWAY_ERROR", cause);
    }
    
    // TODO: Add more factory methods for common payment errors
}