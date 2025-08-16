package com.gradlemedium207.orderprocessing.event;

import com.gradlemedium207.orderprocessing.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Event object for order state change notifications.
 * This event is fired when an order transitions from one state to another.
 * It contains information about the previous and new state, along with 
 * metadata about when and why the change occurred.
 * 
 * @author gradlemedium207
 */
public class OrderStateChangeEvent {

    private static final String EVENT_TYPE = "ORDER_STATE_CHANGE";
    
    private final Long orderId;
    private final OrderStatus previousStatus;
    private final OrderStatus newStatus;
    private final LocalDateTime timestamp;
    private final Long userId;
    private final String reason;
    
    /**
     * Constructor for creating a new order state change event.
     * 
     * @param orderId ID of the order that changed state
     * @param previousStatus Previous status of the order
     * @param newStatus New status of the order
     * @param timestamp Timestamp when state change occurred
     * @param userId ID of the user who owns the order
     * @param reason Reason for state change
     */
    public OrderStateChangeEvent(
            Long orderId, 
            OrderStatus previousStatus, 
            OrderStatus newStatus, 
            LocalDateTime timestamp, 
            Long userId, 
            String reason) {
        
        // Validate required fields
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("New status cannot be null");
        }
        
        this.orderId = orderId;
        this.previousStatus = previousStatus; // Can be null for initial state
        this.newStatus = newStatus;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.userId = userId;
        this.reason = reason;
    }
    
    /**
     * Returns the type of event.
     * 
     * @return The event type as a string
     */
    public String getEventType() {
        return EVENT_TYPE;
    }
    
    /**
     * Returns the ID of the order that changed state.
     * 
     * @return Order ID
     */
    public Long getOrderId() {
        return orderId;
    }
    
    /**
     * Returns the previous status of the order.
     * May be null if this is the initial state.
     * 
     * @return Previous order status
     */
    public OrderStatus getPreviousStatus() {
        return previousStatus;
    }
    
    /**
     * Returns the new status of the order.
     * 
     * @return New order status
     */
    public OrderStatus getNewStatus() {
        return newStatus;
    }
    
    /**
     * Returns the timestamp when the state change occurred.
     * 
     * @return State change timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Returns the ID of the user who owns the order.
     * 
     * @return User ID
     */
    public Long getUserId() {
        return userId;
    }
    
    /**
     * Returns the reason for the state change.
     * 
     * @return Reason for state change
     */
    public String getReason() {
        return reason;
    }
    
    /**
     * Checks if the state change is a transition to a terminal state.
     * 
     * @return true if the new status is terminal, false otherwise
     */
    public boolean isTerminalStateChange() {
        return newStatus != null && newStatus.isTerminal();
    }
    
    /**
     * Checks if this is an initial state assignment (no previous state).
     * 
     * @return true if there was no previous status, false otherwise
     */
    public boolean isInitialStateAssignment() {
        return previousStatus == null && newStatus != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderStateChangeEvent that = (OrderStateChangeEvent) o;
        return Objects.equals(orderId, that.orderId) &&
                previousStatus == that.previousStatus &&
                newStatus == that.newStatus &&
                Objects.equals(timestamp, that.timestamp) &&
                Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, previousStatus, newStatus, timestamp, userId);
    }

    @Override
    public String toString() {
        return "OrderStateChangeEvent{" +
                "orderId=" + orderId +
                ", previousStatus=" + previousStatus +
                ", newStatus=" + newStatus +
                ", timestamp=" + timestamp +
                ", userId=" + userId +
                ", reason='" + reason + '\'' +
                '}';
    }
    
    // TODO: Add method to create an event builder for more convenient instantiation
    // FIXME: Consider adding event correlation ID for distributed tracing
}