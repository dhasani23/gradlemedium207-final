package com.stripe.net;

/**
 * Mock implementation of Stripe's client class for handling network requests.
 * This is a stub implementation to fix compilation issues.
 */
public class StripeClient {
    private String apiKey;
    
    public StripeClient(String apiKey) {
        this.apiKey = apiKey;
    }
    
    public String getApiKey() {
        return apiKey;
    }
}