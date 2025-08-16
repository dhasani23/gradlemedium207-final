package com.gradlemedium207.orderprocessing.enums;

/**
 * Enumeration for shipping status tracking.
 * Represents various states an order can be in during the shipping process.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public enum ShippingStatus {
    
    /**
     * Order has not been shipped yet
     */
    NOT_SHIPPED("Not Shipped"),
    
    /**
     * Order is being prepared for shipping
     */
    PREPARING("Preparing for Shipment"),
    
    /**
     * Order has been shipped
     */
    SHIPPED("Shipped"),
    
    /**
     * Order is in transit
     */
    IN_TRANSIT("In Transit"),
    
    /**
     * Order is out for delivery
     */
    OUT_FOR_DELIVERY("Out for Delivery"),
    
    /**
     * Order has been delivered
     */
    DELIVERED("Delivered"),
    
    /**
     * Delivery attempt failed
     */
    DELIVERY_FAILED("Delivery Failed");
    
    private final String displayName;
    
    /**
     * Constructor for ShippingStatus enum.
     * 
     * @param displayName The display-friendly name for the shipping status
     */
    ShippingStatus(String displayName) {
        this.displayName = displayName;
    }
    
    /**
     * Returns display-friendly name for the shipping status.
     * This is useful for showing in user interfaces or reports.
     * 
     * @return A human-readable string representing the shipping status
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Checks if the shipping process is completed.
     * 
     * @return true if the order has been successfully delivered, false otherwise
     */
    public boolean isCompleted() {
        // FIXME: Consider if DELIVERY_FAILED should be handled differently
        return this == DELIVERED;
    }
    
    /**
     * Checks if the shipping has started.
     * 
     * @return true if the shipping process has started, false otherwise
     */
    public boolean isShippingStarted() {
        return this != NOT_SHIPPED && this != PREPARING;
    }
    
    /**
     * Checks if the order is actively in the shipping process.
     * 
     * @return true if the order is currently being shipped, false otherwise
     */
    public boolean isInProgress() {
        return this == SHIPPED || this == IN_TRANSIT || this == OUT_FOR_DELIVERY;
    }
    
    /**
     * Checks if there was a problem with delivery.
     * 
     * @return true if there was a delivery failure, false otherwise
     */
    public boolean isDeliveryFailed() {
        return this == DELIVERY_FAILED;
    }
    
    /**
     * TODO: Add method to determine if a reminder should be sent based on the shipping status
     */
}