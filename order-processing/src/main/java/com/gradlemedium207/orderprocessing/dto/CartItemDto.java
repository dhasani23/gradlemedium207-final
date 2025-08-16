package com.gradlemedium207.orderprocessing.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data transfer object for shopping cart item information.
 * This DTO represents an individual item in a shopping cart with product details,
 * quantity, and price information.
 */
public class CartItemDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long cartId;
    private Long productId;
    private String productName;
    private String productImageUrl;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    
    /**
     * Default constructor for serialization/deserialization frameworks.
     */
    public CartItemDto() {
        // Default constructor
    }
    
    /**
     * Constructor with essential fields.
     *
     * @param productId The product ID
     * @param productName The product name
     * @param quantity The quantity of the product in cart
     * @param unitPrice The unit price of the product
     */
    public CartItemDto(Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        recalculateTotalPrice();
    }
    
    /**
     * Fully parameterized constructor.
     *
     * @param id The cart item ID
     * @param cartId The parent cart ID
     * @param productId The product ID
     * @param productName The product name
     * @param productImageUrl The product image URL
     * @param quantity The quantity of the product in cart
     * @param unitPrice The unit price of the product
     * @param totalPrice The total price for this cart item
     */
    public CartItemDto(Long id, Long cartId, Long productId, String productName,
                      String productImageUrl, Integer quantity, BigDecimal unitPrice, BigDecimal totalPrice) {
        this.id = id;
        this.cartId = cartId;
        this.productId = productId;
        this.productName = productName;
        this.productImageUrl = productImageUrl;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getCartId() {
        return cartId;
    }
    
    public void setCartId(Long cartId) {
        this.cartId = cartId;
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
    
    public String getProductImageUrl() {
        return productImageUrl;
    }
    
    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        recalculateTotalPrice();
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        recalculateTotalPrice();
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    /**
     * Recalculates the total price based on quantity and unit price.
     */
    public void recalculateTotalPrice() {
        if (this.unitPrice != null && this.quantity != null) {
            this.totalPrice = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity));
        } else {
            this.totalPrice = BigDecimal.ZERO;
        }
    }
    
    /**
     * Increments the quantity by one and recalculates the total price.
     */
    public void incrementQuantity() {
        if (this.quantity == null) {
            this.quantity = 1;
        } else {
            this.quantity++;
        }
        recalculateTotalPrice();
    }
    
    /**
     * Decrements the quantity by one and recalculates the total price.
     *
     * @return true if quantity is still positive, false if it became zero
     */
    public boolean decrementQuantity() {
        if (this.quantity == null || this.quantity <= 1) {
            this.quantity = 0;
            recalculateTotalPrice();
            return false;
        } else {
            this.quantity--;
            recalculateTotalPrice();
            return true;
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItemDto that = (CartItemDto) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(cartId, that.cartId) &&
               Objects.equals(productId, that.productId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, cartId, productId);
    }
    
    @Override
    public String toString() {
        return "CartItemDto{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                '}';
    }
}