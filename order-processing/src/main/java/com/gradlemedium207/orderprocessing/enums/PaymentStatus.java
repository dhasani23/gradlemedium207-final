package com.gradlemedium207.orderprocessing.enums;

/**
 * Enumeration for tracking payment status throughout the order processing lifecycle.
 * This enum provides statuses for each stage of payment processing and methods to 
 * determine the state of a payment.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public enum PaymentStatus {
    
    /**
     * Payment has been initiated but not yet processed by payment gateway
     */
    PENDING("Payment Pending"),
    
    /**
     * Payment is currently being processed by payment gateway
     */
    PROCESSING("Payment Processing"),
    
    /**
     * Payment has been successfully completed and funds have been transferred
     */
    COMPLETED("Payment Completed"),
    
    /**
     * Payment processing has failed due to various reasons (insufficient funds, etc.)
     */
    FAILED("Payment Failed"),
    
    /**
     * Payment was completed but has been refunded back to the customer
     */
    REFUNDED("Payment Refunded"),
    
    /**
     * Payment has been cancelled before or during processing
     */
    CANCELLED("Payment Cancelled");
    
    private final String displayName;
    
    /**
     * Constructor for PaymentStatus enum
     * 
     * @param displayName A user-friendly display name for the payment status
     */
    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }
    
    /**
     * Returns a display-friendly name for the payment status that can be shown in UI
     * 
     * @return A formatted string representation of the payment status
     */
    public String getDisplayName() {
        return this.displayName;
    }
    
    /**
     * Determines if the payment was successful
     * 
     * @return true if payment is in COMPLETED status, false otherwise
     */
    public boolean isSuccessful() {
        // Only COMPLETED status is considered successful
        return this == COMPLETED;
    }
    
    /**
     * Utility method to check if payment is in a final state (either completed, failed, 
     * refunded, or cancelled)
     * 
     * @return true if payment is in a terminal state, false if still in progress
     */
    public boolean isTerminalState() {
        return this == COMPLETED || this == FAILED || this == REFUNDED || this == CANCELLED;
    }
    
    /**
     * Utility method to check if payment can be refunded
     * 
     * @return true if payment can be refunded (only COMPLETED payments can be refunded)
     */
    public boolean canBeRefunded() {
        // TODO: Add business logic for refund time limitations
        return this == COMPLETED;
    }
    
    /**
     * Utility method to check if payment is still being processed
     * 
     * @return true if payment is in an active processing state
     */
    public boolean isProcessing() {
        return this == PENDING || this == PROCESSING;
    }
    
    /**
     * Utility method to determine if a payment needs attention due to failure
     * 
     * @return true if the payment failed and might need manual review
     */
    public boolean needsAttention() {
        // FIXME: Consider if CANCELLED payments also need attention in some cases
        return this == FAILED;
    }
}