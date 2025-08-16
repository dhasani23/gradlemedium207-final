package com.gradlemedium207.orderprocessing.dto;

import com.gradlemedium207.orderprocessing.enums.OrderStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data transfer object for order information.
 * This DTO represents a complete order with customer information, order items,
 * status details, and shipping/payment information.
 */
public class OrderDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long userId;
    private String orderNumber;
    private OrderStatus orderStatus;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private String billingAddress;
    private String paymentMethod;
    private String trackingNumber;
    private String deliveryNotes;
    private List<OrderItemDto> orderItems = new ArrayList<>();
    
    /**
     * Default constructor for serialization/deserialization frameworks.
     */
    public OrderDto() {
        // Default constructor
    }

    /**
     * Constructor with essential fields.
     *
     * @param id The order ID
     * @param userId The user/customer ID
     * @param orderStatus The current order status
     * @param orderDate The date when the order was placed
     * @param totalAmount The total order amount
     */
    public OrderDto(Long id, Long userId, OrderStatus orderStatus, 
                   LocalDateTime orderDate, BigDecimal totalAmount) {
        this.id = id;
        this.userId = userId;
        this.orderStatus = orderStatus;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getOrderNumber() {
        return orderNumber;
    }
    
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    public OrderStatus getOrderStatus() {
        return orderStatus;
    }
    
    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }
    
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    public String getBillingAddress() {
        return billingAddress;
    }
    
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getTrackingNumber() {
        return trackingNumber;
    }
    
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }
    
    public String getDeliveryNotes() {
        return deliveryNotes;
    }
    
    public void setDeliveryNotes(String deliveryNotes) {
        this.deliveryNotes = deliveryNotes;
    }
    
    public List<OrderItemDto> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItemDto> orderItems) {
        this.orderItems = orderItems;
    }
    
    /**
     * Adds an item to the order and recalculates the total amount.
     *
     * @param item The order item to add
     * @return This OrderDto instance for method chaining
     */
    public OrderDto addOrderItem(OrderItemDto item) {
        if (item != null) {
            if (this.orderItems == null) {
                this.orderItems = new ArrayList<>();
            }
            this.orderItems.add(item);
            recalculateTotalAmount();
        }
        return this;
    }
    
    /**
     * Removes an item from the order and recalculates the total amount.
     *
     * @param item The order item to remove
     * @return true if the item was removed, false otherwise
     */
    public boolean removeOrderItem(OrderItemDto item) {
        if (item != null && this.orderItems != null) {
            boolean result = this.orderItems.remove(item);
            if (result) {
                recalculateTotalAmount();
            }
            return result;
        }
        return false;
    }
    
    /**
     * Recalculates the total amount based on the order items.
     */
    public void recalculateTotalAmount() {
        if (this.orderItems == null || this.orderItems.isEmpty()) {
            this.totalAmount = BigDecimal.ZERO;
        } else {
            this.totalAmount = orderItems.stream()
                .map(OrderItemDto::getTotalPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderDto orderDto = (OrderDto) o;
        return Objects.equals(id, orderDto.id) &&
               Objects.equals(userId, orderDto.userId) &&
               Objects.equals(orderNumber, orderDto.orderNumber) &&
               orderStatus == orderDto.orderStatus &&
               Objects.equals(orderDate, orderDto.orderDate) &&
               Objects.equals(totalAmount, orderDto.totalAmount);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, userId, orderNumber, orderStatus, orderDate, totalAmount);
    }
    
    @Override
    public String toString() {
        return "OrderDto{" +
                "id=" + id +
                ", userId=" + userId +
                ", orderNumber='" + orderNumber + '\'' +
                ", orderStatus=" + orderStatus +
                ", orderDate=" + orderDate +
                ", totalAmount=" + totalAmount +
                ", shippingAddress='" + shippingAddress + '\'' +
                ", itemCount=" + (orderItems != null ? orderItems.size() : 0) +
                '}';
    }
}