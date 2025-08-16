package com.gradlemedium207.orderprocessing.event;

import com.gradlemedium207.orderprocessing.model.Order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Event object for inventory reservation notifications.
 * This class represents an event that is triggered when inventory is reserved for an order.
 * It includes information about the reservation, such as the order ID, reservation ID,
 * timestamp, product IDs, and expiration time.
 */
public class InventoryReservedEvent {

    private static final String EVENT_TYPE = "INVENTORY_RESERVED";
    
    /**
     * ID of the order for which inventory was reserved
     */
    private final Long orderId;
    
    /**
     * Unique identifier for the inventory reservation
     */
    private final String reservationId;
    
    /**
     * Timestamp when inventory was reserved
     */
    private final LocalDateTime timestamp;
    
    /**
     * List of product IDs for which inventory was reserved
     */
    private final List<Long> productIds;
    
    /**
     * When the inventory reservation expires
     */
    private final LocalDateTime expirationTime;
    
    /**
     * Constructs a new InventoryReservedEvent with all required fields.
     *
     * @param orderId ID of the order for which inventory was reserved
     * @param reservationId Unique identifier for the inventory reservation
     * @param productIds List of product IDs for which inventory was reserved
     * @param expirationTime When the inventory reservation expires
     */
    public InventoryReservedEvent(Long orderId, String reservationId, List<Long> productIds, 
                                 LocalDateTime expirationTime) {
        this.orderId = orderId;
        this.reservationId = reservationId;
        this.timestamp = LocalDateTime.now();
        this.productIds = new ArrayList<>(productIds);
        this.expirationTime = expirationTime;
    }
    
    /**
     * Constructs a new InventoryReservedEvent from an Order object.
     * Extracts product IDs from the order items.
     *
     * @param order The order for which inventory was reserved
     * @param reservationId Unique identifier for the inventory reservation
     * @param expirationTime When the inventory reservation expires
     */
    public InventoryReservedEvent(Order order, String reservationId, LocalDateTime expirationTime) {
        this.orderId = order.getOrderId();
        this.reservationId = reservationId;
        this.timestamp = LocalDateTime.now();
        this.expirationTime = expirationTime;
        
        // Extract product IDs from order items
        this.productIds = new ArrayList<>();
        if (order.getOrderItems() != null) {
            order.getOrderItems().forEach(item -> {
                if (item.getProductId() != null) {
                    this.productIds.add(item.getProductId());
                }
            });
        }
    }
    
    /**
     * Returns the type of event.
     *
     * @return The event type as a String
     */
    public String getEventType() {
        return EVENT_TYPE;
    }
    
    /**
     * Checks if the reservation has expired.
     * A reservation is considered expired if the current time is after the expiration time.
     *
     * @return true if the reservation has expired, false otherwise
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expirationTime);
    }
    
    /**
     * Calculates the remaining time until expiration in seconds.
     * 
     * @return The number of seconds until expiration, or 0 if already expired
     */
    public long getSecondsUntilExpiration() {
        if (isExpired()) {
            return 0;
        }
        
        // Calculate time difference in seconds
        return java.time.Duration.between(LocalDateTime.now(), expirationTime).getSeconds();
    }
    
    // Getters for all fields
    
    public Long getOrderId() {
        return orderId;
    }
    
    public String getReservationId() {
        return reservationId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public List<Long> getProductIds() {
        return new ArrayList<>(productIds); // Return a copy to prevent modification
    }
    
    public LocalDateTime getExpirationTime() {
        return expirationTime;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryReservedEvent that = (InventoryReservedEvent) o;
        return Objects.equals(orderId, that.orderId) &&
               Objects.equals(reservationId, that.reservationId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(orderId, reservationId);
    }
    
    @Override
    public String toString() {
        return "InventoryReservedEvent{" +
                "orderId=" + orderId +
                ", reservationId='" + reservationId + '\'' +
                ", timestamp=" + timestamp +
                ", productCount=" + (productIds != null ? productIds.size() : 0) +
                ", expirationTime=" + expirationTime +
                ", isExpired=" + isExpired() +
                '}';
    }
}