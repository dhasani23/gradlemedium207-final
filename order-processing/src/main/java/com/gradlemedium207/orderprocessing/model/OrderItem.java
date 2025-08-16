package com.gradlemedium207.orderprocessing.model;

import com.gradlemedium207.common.model.BaseEntity;
import com.gradlemedium207.productcatalog.model.Product;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents an individual item within an order with quantity, price, and product reference.
 * This class extends BaseEntity to inherit common fields like id, created/updated dates.
 * It maintains the relationship between orders and products, storing the quantity and pricing
 * information at the time of order.
 */
@Entity
@Table(name = "order_items")
public class OrderItem extends BaseEntity {

    @Column(name = "order_item_id", unique = true)
    private Long orderItemId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    private Order order;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private Product product;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    /**
     * Default constructor
     */
    public OrderItem() {
        this.quantity = 0;
        this.unitPrice = BigDecimal.ZERO;
        this.totalPrice = BigDecimal.ZERO;
    }

    /**
     * Constructor with all required fields
     * 
     * @param orderId the order identifier
     * @param productId the product identifier
     * @param quantity the quantity ordered
     * @param unitPrice the unit price at time of order
     */
    public OrderItem(Long orderId, Long productId, Integer quantity, BigDecimal unitPrice) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateTotalPrice();
    }

    /**
     * Calculates the total price based on quantity and unit price
     * 
     * @return the calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        if (quantity == null || unitPrice == null) {
            this.totalPrice = BigDecimal.ZERO;
            return BigDecimal.ZERO;
        }
        
        this.totalPrice = unitPrice.multiply(new BigDecimal(quantity));
        return this.totalPrice;
    }

    /**
     * Updates the quantity and recalculates the total price
     * 
     * @param newQuantity the new quantity
     */
    public void updateQuantity(Integer newQuantity) {
        if (newQuantity == null || newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be null or negative");
        }
        
        this.quantity = newQuantity;
        calculateTotalPrice();
    }

    /**
     * Gets the subtotal for this order item
     * This is an alias for getTotalPrice() used by the Order class
     * 
     * @return the total price for this item
     */
    public BigDecimal getSubtotal() {
        return getTotalPrice();
    }

    // Getters and Setters

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
        if (order != null) {
            this.orderId = order.getId();
        }
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
        }
    }
    
    /**
     * Gets the product name from the associated product or returns a placeholder
     * 
     * @return The product name or "Unknown Product" if product is null
     */
    public String getProductName() {
        return (product != null) ? product.getName() : "Unknown Product";
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        // Recalculate total price when quantity changes
        calculateTotalPrice();
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        // Recalculate total price when unit price changes
        calculateTotalPrice();
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        // This setter exists for JPA but should not be used directly
        // Use calculateTotalPrice() instead to ensure consistency
        this.totalPrice = totalPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        OrderItem orderItem = (OrderItem) o;
        return Objects.equals(orderItemId, orderItem.orderItemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), orderItemId);
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "orderItemId=" + orderItemId +
                ", orderId=" + orderId +
                ", productId=" + productId +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                '}';
    }
}