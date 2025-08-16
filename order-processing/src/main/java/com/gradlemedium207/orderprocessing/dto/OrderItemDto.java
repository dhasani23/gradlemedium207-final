package com.gradlemedium207.orderprocessing.dto;

import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Objects;

/**
 * Data transfer object for order item information.
 * This DTO represents an item within an order with references to the product,
 * quantity information, and price details.
 */
public class OrderItemDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long orderItemId;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    
    /**
     * Default constructor for serialization/deserialization frameworks.
     */
    public OrderItemDto() {
        // Default constructor
    }
    
    /**
     * Fully parameterized constructor.
     *
     * @param orderItemId Unique identifier for the order item
     * @param productId Reference to the product
     * @param productName Name of the product
     * @param quantity Quantity of the product ordered
     * @param unitPrice Unit price of the product
     * @param totalPrice Total price for this order item
     */
    public OrderItemDto(Long orderItemId, Long productId, String productName, 
                       Integer quantity, BigDecimal unitPrice, BigDecimal totalPrice) {
        this.orderItemId = orderItemId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }
    
    /**
     * Constructor with essential fields, calculating the total price automatically.
     *
     * @param productId Reference to the product
     * @param productName Name of the product
     * @param quantity Quantity of the product ordered
     * @param unitPrice Unit price of the product
     */
    public OrderItemDto(Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        // Calculate total price based on quantity and unit price
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    // Getters and Setters
    
    public Long getOrderItemId() {
        return orderItemId;
    }
    
    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        // TODO: Recalculate total price when quantity changes
        if (this.unitPrice != null && quantity != null) {
            this.totalPrice = this.unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        // TODO: Recalculate total price when unit price changes
        if (unitPrice != null && this.quantity != null) {
            this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(this.quantity));
        }
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    /**
     * Recalculates the total price based on current quantity and unit price.
     * 
     * @return the recalculated total price
     */
    public BigDecimal recalculateTotalPrice() {
        if (unitPrice != null && quantity != null) {
            totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        } else {
            // FIXME: Handle case when unit price or quantity is null - should throw exception or set to zero?
            totalPrice = BigDecimal.ZERO;
        }
        return totalPrice;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItemDto that = (OrderItemDto) o;
        return Objects.equals(orderItemId, that.orderItemId) &&
               Objects.equals(productId, that.productId) &&
               Objects.equals(productName, that.productName) &&
               Objects.equals(quantity, that.quantity) &&
               Objects.equals(unitPrice, that.unitPrice) &&
               Objects.equals(totalPrice, that.totalPrice);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(orderItemId, productId, productName, quantity, unitPrice, totalPrice);
    }
    
    @Override
    public String toString() {
        return "OrderItemDto{" +
                "orderItemId=" + orderItemId +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                '}';
    }
}