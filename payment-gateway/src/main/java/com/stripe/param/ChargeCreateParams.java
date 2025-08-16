package com.stripe.param;

import java.util.HashMap;
import java.util.Map;

/**
 * Mock implementation of Stripe's ChargeCreateParams class.
 * This is a stub implementation to fix compilation issues.
 */
public class ChargeCreateParams {
    private Map<String, Object> params = new HashMap<>();
    
    private ChargeCreateParams(Builder builder) {
        this.params = builder.params;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public Map<String, Object> toMap() {
        return params;
    }
    
    public static class Builder {
        private Map<String, Object> params = new HashMap<>();
        
        public Builder setAmount(Long amount) {
            params.put("amount", amount);
            return this;
        }
        
        public Builder setCurrency(String currency) {
            params.put("currency", currency);
            return this;
        }
        
        public Builder setSource(String source) {
            params.put("source", source);
            return this;
        }
        
        public Builder setCustomer(String customer) {
            params.put("customer", customer);
            return this;
        }
        
        public Builder setDescription(String description) {
            params.put("description", description);
            return this;
        }
        
        public Builder putAllMetadata(Map<String, String> metadata) {
            params.put("metadata", metadata);
            return this;
        }
        
        public Builder setCapture(Boolean capture) {
            params.put("capture", capture);
            return this;
        }
        
        public ChargeCreateParams build() {
            return new ChargeCreateParams(this);
        }
    }
}