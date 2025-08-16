package com.gradlemedium207.orderprocessing.event;

import com.gradlemedium207.orderprocessing.enums.OrderType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Event object for order creation notifications.
 * This class encapsulates information about a newly created order
 * to be published to other components of the system that need to react
 * to order creation events.
 * 
 * @since 1.0
 */
public class OrderCreatedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final Long orderId;
    private final Long userId;
    private final BigDecimal totalAmount;
    private final OrderType orderType;
    private final LocalDateTime timestamp;
    private final Integer itemCount;
    
    /**
     * Constructs a new OrderCreatedEvent with all required fields.
     * 
     * @param orderId     ID of the created order
     * @param userId      ID of the user who created the order
     * @param totalAmount Total amount of the order
     * @param orderType   Type of the created order
     * @param timestamp   Timestamp when order was created
     * @param itemCount   Number of items in the order
     */
    public OrderCreatedEvent(Long orderId, Long userId, BigDecimal totalAmount, 
                           OrderType orderType, LocalDateTime timestamp, Integer itemCount) {
        this.orderId = orderId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.orderType = orderType;
        this.timestamp = timestamp;
        this.itemCount = itemCount;
    }
    
    /**
     * Returns the type of event.
     * 
     * @return The event type identifier string
     */
    public String getEventType() {
        return "ORDER_CREATED";
    }
    
    /**
     * Returns the ID of the created order.
     * 
     * @return Order ID
     */
    public Long getOrderId() {
        return orderId;
    }
    
    /**
     * Returns the ID of the user who created the order.
     * 
     * @return User ID
     */
    public Long getUserId() {
        return userId;
    }
    
    /**
     * Returns the total monetary amount of the order.
     * 
     * @return Total order amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Returns the type of the created order.
     * 
     * @return Order type
     */
    public OrderType getOrderType() {
        return orderType;
    }
    
    /**
     * Returns the timestamp when the order was created.
     * 
     * @return Order creation timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Returns the number of items in the order.
     * 
     * @return Item count
     */
    public Integer getItemCount() {
        return itemCount;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderCreatedEvent that = (OrderCreatedEvent) o;
        return Objects.equals(orderId, that.orderId) &&
               Objects.equals(timestamp, that.timestamp);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(orderId, timestamp);
    }
    
    @Override
    public String toString() {
        return "OrderCreatedEvent{" +
                "eventType='" + getEventType() + '\'' +
                ", orderId=" + orderId +
                ", userId=" + userId +
                ", totalAmount=" + totalAmount +
                ", orderType=" + orderType +
                ", timestamp=" + timestamp +
                ", itemCount=" + itemCount +
                '}';
    }
}