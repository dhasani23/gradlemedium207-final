package com.gradlemedium207.orderprocessing.model;

import com.gradlemedium207.common.model.BaseEntity;
import com.gradlemedium207.productcatalog.model.Product;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Individual item in a shopping cart with product reference and quantity.
 * This entity represents a specific product added to a shopping cart with its quantity
 * and price information.
 * 
 * @since 1.0
 */
@Entity
@Table(name = "cart_items")
public class CartItem extends BaseEntity {

    @Column(name = "cart_item_id")
    private Long cartItemId;
    
    @Column(name = "cart_id")
    private Long cartId;
    
    @Column(name = "product_id")
    private Long productId;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Column(name = "unit_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal unitPrice;
    
    @Column(name = "total_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalPrice;
    
    @Column(name = "added_date", nullable = false)
    private LocalDateTime addedDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", insertable = false, updatable = false)
    private ShoppingCart shoppingCart;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private Product product;
    
    /**
     * Default constructor
     */
    public CartItem() {
        this.addedDate = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param cartId The ID of the shopping cart this item belongs to
     * @param productId The ID of the product
     * @param quantity The quantity of the product
     * @param unitPrice The unit price of the product
     */
    public CartItem(Long cartId, Long productId, Integer quantity, BigDecimal unitPrice) {
        this.cartId = cartId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.addedDate = LocalDateTime.now();
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Calculates the total price based on quantity and unit price
     * 
     * @return The calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        if (quantity == null || unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    /**
     * Updates the quantity and recalculates total price
     * 
     * @param newQuantity The new quantity value
     */
    public void updateQuantity(Integer newQuantity) {
        if (newQuantity < 1) {
            // FIXME: Consider throwing an exception instead of silently setting to 1
            this.quantity = 1;
        } else {
            this.quantity = newQuantity;
        }
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Gets the cart item ID
     * 
     * @return The cart item ID
     */
    public Long getCartItemId() {
        return cartItemId;
    }
    
    /**
     * Sets the cart item ID
     * 
     * @param cartItemId The cart item ID
     */
    public void setCartItemId(Long cartItemId) {
        this.cartItemId = cartItemId;
    }
    
    /**
     * Gets the cart ID
     * 
     * @return The cart ID
     */
    public Long getCartId() {
        return cartId;
    }
    
    /**
     * Sets the cart ID
     * 
     * @param cartId The cart ID
     */
    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }
    
    /**
     * Gets the product ID
     * 
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Sets the product ID
     * 
     * @param productId The product ID
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Gets the quantity
     * 
     * @return The quantity
     */
    public Integer getQuantity() {
        return quantity;
    }
    
    /**
     * Sets the quantity and recalculates the total price
     * 
     * @param quantity The quantity
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Gets the unit price
     * 
     * @return The unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * Gets the price (alias for getUnitPrice for compatibility)
     * 
     * @return The unit price
     */
    public BigDecimal getPrice() {
        return unitPrice;
    }
    
    /**
     * Sets the unit price and recalculates the total price
     * 
     * @param unitPrice The unit price
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Gets the total price
     * 
     * @return The total price
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    /**
     * Sets the total price
     * 
     * @param totalPrice The total price
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    /**
     * Gets the added date
     * 
     * @return The added date
     */
    public LocalDateTime getAddedDate() {
        return addedDate;
    }
    
    /**
     * Sets the added date
     * 
     * @param addedDate The added date
     */
    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }
    
    /**
     * Gets the shopping cart this item belongs to
     * 
     * @return The shopping cart
     */
    public ShoppingCart getShoppingCart() {
        return shoppingCart;
    }
    
    /**
     * Sets the shopping cart this item belongs to
     * 
     * @param shoppingCart The shopping cart
     */
    public void setShoppingCart(ShoppingCart shoppingCart) {
        this.shoppingCart = shoppingCart;
        if (shoppingCart != null) {
            this.cartId = shoppingCart.getId();
        }
    }
    
    /**
     * Gets the product
     * 
     * @return The product
     */
    public Product getProduct() {
        return product;
    }
    
    /**
     * Sets the product and updates the product ID
     * 
     * @param product The product
     */
    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
            // TODO: Consider updating the unit price from the product price
        }
    }
    
    @Override
    public String toString() {
        return "CartItem{" +
                "cartItemId=" + cartItemId +
                ", cartId=" + cartId +
                ", productId=" + productId +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                ", addedDate=" + addedDate +
                '}';
    }
}