package com.gradlemedium207.paymentgateway.enums;

/**
 * Enumeration for supported payment gateways.
 * 
 * This enum provides a type-safe way to reference different payment gateway providers
 * used throughout the application. Each gateway has specific implementation and
 * configuration requirements.
 * 
 * @author GradleMedium207
 * @version 1.0
 */
public enum PaymentGatewayType {
    /**
     * Stripe payment gateway - Comprehensive payment solution with robust API
     * for online payments, subscriptions, and marketplace solutions.
     */
    STRIPE,
    
    /**
     * PayPal payment gateway - Popular payment solution supporting direct payments,
     * express checkout, and subscription billing.
     */
    PAYPAL,
    
    /**
     * Square payment gateway - Integrated payment solution particularly suited for
     * in-person and omnichannel retail environments.
     */
    SQUARE;
    
    /**
     * Returns all available payment gateway types.
     * This is a helper method that provides the enum values without 
     * conflicting with the built-in values() method.
     * 
     * @return an array containing the constants of this enum type
     */
    public static PaymentGatewayType[] getAllTypes() {
        return PaymentGatewayType.values();
    }
    
    // TODO: Add method to retrieve gateway-specific properties if needed
}