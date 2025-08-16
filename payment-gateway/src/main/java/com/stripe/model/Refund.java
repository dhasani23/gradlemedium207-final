package com.stripe.model;

import com.stripe.param.RefundCreateParams;
import com.stripe.exception.StripeException;
import java.util.Map;

/**
 * Mock implementation of Stripe's Refund class.
 * This is a stub implementation to fix compilation issues.
 */
public class Refund {
    private String id;
    private String status;
    private Long amount;
    private String currency;
    
    public static Refund create(RefundCreateParams params) throws StripeException {
        return new Refund();
    }
    
    public static Refund retrieve(String id) throws StripeException {
        return new Refund();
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
}