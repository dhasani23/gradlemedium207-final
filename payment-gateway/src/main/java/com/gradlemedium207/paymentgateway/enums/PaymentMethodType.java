package com.gradlemedium207.paymentgateway.enums;

/**
 * Enumeration for different payment method types supported by the system.
 * This enum represents the various payment methods that customers can use
 * for completing transactions in the application.
 * 
 * @since 1.0
 */
public enum PaymentMethodType {
    /**
     * Credit card payment method (Visa, MasterCard, American Express, etc.)
     */
    CREDIT_CARD("Credit Card"),
    
    /**
     * Debit card payment method linked directly to a bank account
     */
    DEBIT_CARD("Debit Card"),
    
    /**
     * Digital wallet payment methods like PayPal, Apple Pay, Google Pay, etc.
     */
    DIGITAL_WALLET("Digital Wallet"),
    
    /**
     * Direct bank transfer payment methods like ACH, wire transfers, etc.
     */
    BANK_TRANSFER("Bank Transfer");
    
    private final String displayName;
    
    /**
     * Constructor for PaymentMethodType enum
     * 
     * @param displayName User-friendly display name for the payment method type
     */
    PaymentMethodType(String displayName) {
        this.displayName = displayName;
    }
    
    /**
     * Get the display name of the payment method type
     * 
     * @return A user-friendly name for the payment method type
     */
    public String getDisplayName() {
        return displayName;
    }
    
    // Note: The values() method is automatically provided by the Java Enum type
    // No need to redefine it, as it causes a duplicate method error
    
    /**
     * Find a PaymentMethodType by its display name
     * 
     * @param displayName The display name to search for
     * @return The matching PaymentMethodType or null if not found
     */
    public static PaymentMethodType findByDisplayName(String displayName) {
        for (PaymentMethodType type : values()) {
            if (type.getDisplayName().equalsIgnoreCase(displayName)) {
                return type;
            }
        }
        return null;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}