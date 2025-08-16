package com.stripe.exception;

/**
 * Mock implementation of Stripe's Exception class.
 * This is a stub implementation to fix compilation issues.
 */
public class StripeException extends Exception {
    private static final long serialVersionUID = 1L;
    
    private final String requestId;
    private final Integer statusCode;
    
    public StripeException(String message, String requestId, Integer statusCode, Throwable e) {
        super(message, e);
        this.requestId = requestId;
        this.statusCode = statusCode;
    }
    
    public StripeException(String message, String requestId, Integer statusCode) {
        this(message, requestId, statusCode, null);
    }
    
    public String getRequestId() {
        return requestId;
    }
    
    public Integer getStatusCode() {
        return statusCode;
    }
}