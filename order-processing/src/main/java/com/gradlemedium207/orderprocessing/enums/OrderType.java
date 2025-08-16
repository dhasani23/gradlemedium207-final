package com.gradlemedium207.orderprocessing.enums;

/**
 * Enumeration for different types of orders in the system.
 * This enum distinguishes between various order types that may require 
 * different processing logic, fulfillment paths, or business rules.
 *
 * @since 1.0
 */
public enum OrderType {
    
    /**
     * Standard one-time purchase order that is processed immediately.
     */
    REGULAR("Regular Order", false),
    
    /**
     * Expedited order that needs faster processing and shipping.
     */
    EXPEDITED("Expedited Order", false),
    
    /**
     * International order that requires special handling for customs and shipping.
     */
    INTERNATIONAL("International Order", false),
    
    /**
     * Order placed in advance for an item not yet available or released.
     * Typically processed when the product becomes available.
     */
    PRE_ORDER("Pre-Order", false),
    
    /**
     * Recurring order that is processed at regular intervals.
     * Requires special handling for billing and fulfillment.
     */
    SUBSCRIPTION("Subscription Order", true),
    
    /**
     * Order designated as a gift for another recipient.
     * May include special packaging, gift messages, and different shipping address.
     */
    GIFT("Gift Order", false);
    
    private final String displayName;
    private final boolean recurring;
    
    /**
     * Constructor for OrderType enum.
     *
     * @param displayName user-friendly name for display purposes
     * @param recurring whether this order type involves recurring charges/deliveries
     */
    OrderType(String displayName, boolean recurring) {
        this.displayName = displayName;
        this.recurring = recurring;
    }
    
    /**
     * Returns a user-friendly display name for the order type.
     *
     * @return display name suitable for UI presentation
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Determines if this order type involves recurring billing or deliveries.
     * 
     * @return true if this is a recurring order type, false otherwise
     */
    public boolean isRecurring() {
        return recurring;
    }
    
    /**
     * Returns the display name when this enum is converted to string.
     *
     * @return the display name of the order type
     */
    @Override
    public String toString() {
        return displayName;
    }
    
    // TODO: Add method to get recommended processing priority based on order type
    
    // FIXME: Consider if GIFT should be a property rather than a separate type,
    // as orders can be both SUBSCRIPTION and GIFT at the same time
}