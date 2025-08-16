package com.gradlemedium207.orderprocessing.model;

import com.gradlemedium207.common.entity.BaseEntity;
import com.gradlemedium207.orderprocessing.enums.OrderStatus;
import com.gradlemedium207.orderprocessing.enums.OrderType;
import com.gradlemedium207.orderprocessing.enums.PaymentStatus;
import com.gradlemedium207.orderprocessing.enums.ShippingStatus;
import com.gradlemedium207.usermanagement.model.User;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Core order entity representing a customer order with items, status, and metadata.
 * This class extends the BaseEntity to inherit common fields like id, created/updated dates.
 */
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus orderStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false)
    private OrderType orderType;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "shipping_address", nullable = false, length = 500)
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "shipping_status", nullable = false)
    private ShippingStatus shippingStatus;

    /**
     * Default constructor
     */
    public Order() {
        this.orderStatus = OrderStatus.PENDING;
        this.orderType = OrderType.REGULAR;
        this.paymentStatus = PaymentStatus.PENDING;
        this.shippingStatus = ShippingStatus.NOT_SHIPPED;
        this.orderDate = LocalDateTime.now();
        this.totalAmount = BigDecimal.ZERO;
    }

    /**
     * Calculates the total amount of the order based on order items
     * @return The calculated total amount
     */
    public BigDecimal calculateTotalAmount() {
        if (orderItems == null || orderItems.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // Calculate total from all items
        BigDecimal calculatedTotal = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Update the totalAmount field
        this.totalAmount = calculatedTotal;
        return calculatedTotal;
    }

    /**
     * Adds an order item to the order and updates the total amount
     * @param orderItem The order item to add
     */
    public void addOrderItem(OrderItem orderItem) {
        if (orderItem == null) {
            throw new IllegalArgumentException("Order item cannot be null");
        }
        
        // Set bidirectional relationship
        orderItem.setOrder(this);
        orderItems.add(orderItem);
        
        // Recalculate the total amount
        calculateTotalAmount();
    }

    /**
     * Removes an order item from the order and updates the total amount
     * @param orderItem The order item to remove
     */
    public void removeOrderItem(OrderItem orderItem) {
        if (orderItem == null) {
            throw new IllegalArgumentException("Order item cannot be null");
        }
        
        // Remove the item and break the bidirectional relationship
        orderItems.remove(orderItem);
        orderItem.setOrder(null);
        
        // Recalculate the total amount
        calculateTotalAmount();
    }

    /**
     * Updates the order status
     * @param status The new status to set
     */
    public void updateStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null");
        }
        
        // Check if status transition is valid
        // TODO: Implement proper state transition validation
        if (!isValidStatusTransition(this.orderStatus, status)) {
            throw new IllegalStateException("Invalid status transition from " + this.orderStatus + " to " + status);
        }
        
        this.orderStatus = status;
    }
    
    /**
     * Validates if the status transition is allowed
     * FIXME: This is a temporary implementation. Should be replaced with a proper state machine.
     * 
     * @param currentStatus The current status
     * @param newStatus The target status
     * @return true if the transition is valid, false otherwise
     */
    private boolean isValidStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Simple validation for now - should be expanded or replaced with a state machine
        if (currentStatus == newStatus) {
            return true; // No change is always valid
        }
        
        switch (currentStatus) {
            case PENDING:
                return newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED:
                return newStatus == OrderStatus.PROCESSING || newStatus == OrderStatus.CANCELLED;
            case PROCESSING:
                return newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
            case SHIPPED:
                return newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.RETURNED;
            case DELIVERED:
                return newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.RETURNED;
            case RETURNED:
            case CANCELLED:
                return false; // Terminal states
            default:
                return false;
        }
    }

    // Getters and Setters

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
        // Set bidirectional relationship
        if (this.orderItems != null) {
            this.orderItems.forEach(item -> item.setOrder(this));
        }
        calculateTotalAmount();
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public ShippingStatus getShippingStatus() {
        return shippingStatus;
    }

    public void setShippingStatus(ShippingStatus shippingStatus) {
        this.shippingStatus = shippingStatus;
    }

    // Additional getter and setter methods needed for OrderDto conversion
    
    public String getOrderNumber() {
        // Generate a formatted order number from orderId
        return String.format("ORD-%08d", orderId != null ? orderId : 0);
    }
    
    public String getBillingAddress() {
        // In this implementation, billing address is the same as shipping address
        return shippingAddress;
    }
    
    public String getPaymentMethod() {
        // Default payment method
        return "Credit Card";
    }
    
    public String getTrackingNumber() {
        // Default tracking number (could be null or empty)
        return shippingStatus != ShippingStatus.NOT_SHIPPED ? "TRK" + orderId : null;
    }
    
    public String getDeliveryNotes() {
        // Default delivery notes (could be null or empty)
        return null;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(orderId, order.orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", userId=" + userId +
                ", orderStatus=" + orderStatus +
                ", orderType=" + orderType +
                ", totalAmount=" + totalAmount +
                ", orderDate=" + orderDate +
                ", orderItems=" + (orderItems != null ? orderItems.size() : 0) +
                '}';
    }
}