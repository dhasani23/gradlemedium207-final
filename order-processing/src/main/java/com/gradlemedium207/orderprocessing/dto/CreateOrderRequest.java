package com.gradlemedium207.orderprocessing.dto;

import com.gradlemedium207.orderprocessing.enums.OrderType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Request DTO for order creation operations.
 * This class encapsulates all data needed to create a new order in the system,
 * including customer information, order items, shipping details, and payment method.
 * 
 * @since 1.0
 */
public class CreateOrderRequest implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Long userId;
    private List<OrderItemDto> orderItems;
    private String shippingAddress;
    private OrderType orderType;
    private String paymentMethod;
    private String specialInstructions;
    
    /**
     * Default constructor for serialization/deserialization frameworks.
     */
    public CreateOrderRequest() {
        this.orderItems = new ArrayList<>();
    }
    
    /**
     * Fully parameterized constructor.
     *
     * @param userId ID of the user creating the order
     * @param orderItems List of items to be ordered
     * @param shippingAddress Shipping address for the order
     * @param orderType Type of order being created
     * @param paymentMethod Payment method for the order
     * @param specialInstructions Special instructions for the order
     */
    public CreateOrderRequest(Long userId, List<OrderItemDto> orderItems, String shippingAddress, 
                             OrderType orderType, String paymentMethod, String specialInstructions) {
        this.userId = userId;
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
        this.shippingAddress = shippingAddress;
        this.orderType = orderType;
        this.paymentMethod = paymentMethod;
        this.specialInstructions = specialInstructions;
    }
    
    /**
     * Validates the create order request to ensure it contains all required information
     * and meets business rule requirements.
     *
     * @return true if the request is valid, false otherwise
     */
    public boolean validate() {
        // Check for required fields
        if (userId == null || userId <= 0) {
            return false;
        }
        
        if (orderItems == null || orderItems.isEmpty()) {
            return false;
        }
        
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            return false;
        }
        
        if (orderType == null) {
            return false;
        }
        
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            return false;
        }
        
        // Validate each order item
        for (OrderItemDto item : orderItems) {
            if (item.getProductId() == null || item.getProductId() <= 0) {
                return false;
            }
            
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                return false;
            }
            
            // FIXME: Need to validate unit price is not negative, might need additional price validation
            if (item.getUnitPrice() == null) {
                return false;
            }
        }
        
        // TODO: Add additional validation for subscription orders
        if (orderType == OrderType.SUBSCRIPTION) {
            // Additional validation logic for subscription orders
        }
        
        // TODO: Add validation for payment method based on available payment processors
        
        return true;
    }
    
    // Getters and Setters
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public List<OrderItemDto> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItemDto> orderItems) {
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
    }
    
    /**
     * Adds a single order item to the request.
     *
     * @param item the order item to add
     * @return true if the item was added successfully
     */
    public boolean addOrderItem(OrderItemDto item) {
        if (item == null) {
            return false;
        }
        
        if (this.orderItems == null) {
            this.orderItems = new ArrayList<>();
        }
        
        return this.orderItems.add(item);
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    public OrderType getOrderType() {
        return orderType;
    }
    
    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getSpecialInstructions() {
        return specialInstructions;
    }
    
    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CreateOrderRequest that = (CreateOrderRequest) o;
        return Objects.equals(userId, that.userId) &&
               Objects.equals(orderItems, that.orderItems) &&
               Objects.equals(shippingAddress, that.shippingAddress) &&
               orderType == that.orderType &&
               Objects.equals(paymentMethod, that.paymentMethod) &&
               Objects.equals(specialInstructions, that.specialInstructions);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(userId, orderItems, shippingAddress, orderType, paymentMethod, specialInstructions);
    }
    
    @Override
    public String toString() {
        return "CreateOrderRequest{" +
                "userId=" + userId +
                ", orderItems=" + orderItems +
                ", shippingAddress='" + shippingAddress + '\'' +
                ", orderType=" + orderType +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", specialInstructions='" + specialInstructions + '\'' +
                '}';
    }
}