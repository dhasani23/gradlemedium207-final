package com.stripe.param;

import java.util.HashMap;
import java.util.Map;

/**
 * Mock implementation of Stripe's RefundCreateParams class.
 * This is a stub implementation to fix compilation issues.
 */
public class RefundCreateParams {
    private Map<String, Object> params = new HashMap<>();
    
    private RefundCreateParams(Builder builder) {
        this.params = builder.params;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public Map<String, Object> toMap() {
        return params;
    }
    
    public enum Reason {
        DUPLICATE, FRAUDULENT, REQUESTED_BY_CUSTOMER
    }
    
    public static class Builder {
        private Map<String, Object> params = new HashMap<>();
        
        public Builder setCharge(String charge) {
            params.put("charge", charge);
            return this;
        }
        
        public Builder setAmount(Long amount) {
            params.put("amount", amount);
            return this;
        }
        
        public Builder setReason(Reason reason) {
            params.put("reason", reason.toString().toLowerCase());
            return this;
        }
        
        public RefundCreateParams build() {
            return new RefundCreateParams(this);
        }
    }
}