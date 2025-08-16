package com.stripe.model;

import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.exception.StripeException;
import java.util.Map;

/**
 * Mock implementation of Stripe's PaymentIntent class.
 * This is a stub implementation to fix compilation issues.
 */
public class PaymentIntent {
    private String id;
    private String status;
    private Long amount;
    private String currency;
    private String clientSecret;
    private PaymentError lastPaymentError;
    
    public static PaymentIntent create(PaymentIntentCreateParams params) throws StripeException {
        return new PaymentIntent();
    }
    
    public static PaymentIntent retrieve(String id) throws StripeException {
        return new PaymentIntent();
    }
    
    public PaymentIntent capture() throws StripeException {
        return this;
    }
    
    public PaymentIntent cancel() throws StripeException {
        return this;
    }
    
    public String getId() {
        return id;
    }
    
    public String getStatus() {
        return status;
    }
    
    public Long getAmount() {
        return amount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public String getClientSecret() {
        return clientSecret;
    }
    
    public PaymentError getLastPaymentError() {
        return lastPaymentError;
    }
    
    public static class PaymentError {
        private String message;
        private String code;
        
        public String getMessage() {
            return message;
        }
        
        public String getCode() {
            return code;
        }
    }
}