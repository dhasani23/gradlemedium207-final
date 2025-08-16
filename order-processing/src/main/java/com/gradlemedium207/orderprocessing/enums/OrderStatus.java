package com.gradlemedium207.orderprocessing.enums;

/**
 * Enumeration defining all possible order states in the order lifecycle.
 * Provides methods to get display names and determine if a status is terminal.
 * 
 * @author gradlemedium207
 */
public enum OrderStatus {
    /**
     * Order has been created but not yet confirmed
     */
    PENDING("Pending", false),
    
    /**
     * Order has been confirmed by the system
     */
    CONFIRMED("Confirmed", false),
    
    /**
     * Order is currently being processed
     */
    PROCESSING("Processing", false),
    
    /**
     * Order has been shipped to the customer
     */
    SHIPPED("Shipped", false),
    
    /**
     * Order has been successfully delivered to the customer
     */
    DELIVERED("Delivered", true),
    
    /**
     * Order has been cancelled and will not be processed further
     */
    CANCELLED("Cancelled", true),
    
    /**
     * Order has been returned by the customer
     */
    RETURNED("Returned", true);
    
    private final String displayName;
    private final boolean terminal;
    
    /**
     * Constructor for OrderStatus enum
     * 
     * @param displayName The display-friendly name for the status
     * @param terminal Whether this status represents a terminal state
     */
    OrderStatus(String displayName, boolean terminal) {
        this.displayName = displayName;
        this.terminal = terminal;
    }
    
    /**
     * Returns a display-friendly name for the status
     * 
     * @return A user-friendly display name for the status
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Determines if this order status represents a terminal state.
     * Terminal states are those from which no further normal status transitions are expected.
     * 
     * @return true if this is a terminal status, false otherwise
     */
    public boolean isTerminal() {
        return terminal;
    }
    
    /**
     * Returns the string representation of this order status
     * 
     * @return The display name of this status
     */
    @Override
    public String toString() {
        return displayName;
    }
    
    // TODO: Add method to get status by display name if needed
    // FIXME: Consider adding a category field to group related statuses
}