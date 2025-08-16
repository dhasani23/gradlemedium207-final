package com.gradlemedium207.orderprocessing.event;

import com.gradlemedium207.orderprocessing.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Event object for order cancellation notifications.
 * This class encapsulates all information related to order cancellation events,
 * and is used for communication between different components of the system.
 */
public class OrderCancelledEvent {

    /**
     * ID of the cancelled order
     */
    private final Long orderId;

    /**
     * ID of the user who owns the order
     */
    private final Long userId;

    /**
     * Reason for order cancellation
     */
    private final String cancellationReason;

    /**
     * Timestamp when order was cancelled
     */
    private final LocalDateTime timestamp;

    /**
     * Total amount of the cancelled order
     */
    private final BigDecimal totalAmount;

    /**
     * Whether refund is required for the cancelled order
     */
    private final boolean refundRequired;

    /**
     * Constructs a new OrderCancelledEvent with the specified details.
     *
     * @param orderId The ID of the cancelled order
     * @param userId The ID of the user who owns the order
     * @param cancellationReason The reason for the cancellation
     * @param timestamp The time when the cancellation happened
     * @param totalAmount The total amount of the cancelled order
     * @param refundRequired Whether a refund is required
     */
    public OrderCancelledEvent(Long orderId, Long userId, String cancellationReason, 
                             LocalDateTime timestamp, BigDecimal totalAmount, boolean refundRequired) {
        this.orderId = orderId;
        this.userId = userId;
        this.cancellationReason = cancellationReason;
        this.timestamp = timestamp;
        this.totalAmount = totalAmount;
        this.refundRequired = refundRequired;
    }

    /**
     * Constructs a new OrderCancelledEvent from an Order object.
     * The cancellation reason and refund required flag need to be provided separately.
     *
     * @param order The order that was cancelled
     * @param cancellationReason The reason for cancellation
     * @param refundRequired Whether a refund is required
     */
    public OrderCancelledEvent(Order order, String cancellationReason, boolean refundRequired) {
        Objects.requireNonNull(order, "Order cannot be null");
        
        this.orderId = order.getOrderId();
        this.userId = order.getUserId();
        this.cancellationReason = cancellationReason;
        this.timestamp = LocalDateTime.now();
        this.totalAmount = order.getTotalAmount();
        this.refundRequired = refundRequired;
    }

    /**
     * Returns the type of event.
     *
     * @return The event type as a string
     */
    public String getEventType() {
        return "ORDER_CANCELLED";
    }

    /**
     * Gets the ID of the cancelled order.
     *
     * @return The order ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Gets the ID of the user who owns the order.
     *
     * @return The user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Gets the reason for the order cancellation.
     *
     * @return The cancellation reason
     */
    public String getCancellationReason() {
        return cancellationReason;
    }

    /**
     * Gets the timestamp when the order was cancelled.
     *
     * @return The cancellation timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Gets the total amount of the cancelled order.
     *
     * @return The total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * Checks if a refund is required for the cancelled order.
     *
     * @return True if a refund is required, false otherwise
     */
    public boolean isRefundRequired() {
        return refundRequired;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderCancelledEvent that = (OrderCancelledEvent) o;
        return refundRequired == that.refundRequired &&
               Objects.equals(orderId, that.orderId) &&
               Objects.equals(userId, that.userId) &&
               Objects.equals(timestamp, that.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, userId, timestamp, refundRequired);
    }

    @Override
    public String toString() {
        return "OrderCancelledEvent{" +
               "orderId=" + orderId +
               ", userId=" + userId +
               ", cancellationReason='" + cancellationReason + '\'' +
               ", timestamp=" + timestamp +
               ", totalAmount=" + totalAmount +
               ", refundRequired=" + refundRequired +
               '}';
    }
}