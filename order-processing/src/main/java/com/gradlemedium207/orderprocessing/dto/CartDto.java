package com.gradlemedium207.orderprocessing.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data transfer object for shopping cart information.
 * This DTO represents a user's shopping cart with items, quantities, and price calculations.
 */
public class CartDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BigDecimal subtotal;
    private List<CartItemDto> cartItems = new ArrayList<>();
    
    /**
     * Default constructor for serialization/deserialization frameworks.
     */
    public CartDto() {
        // Default constructor
    }
    
    /**
     * Constructor with essential fields.
     *
     * @param id The cart ID
     * @param userId The user ID associated with this cart
     * @param createdAt When the cart was created
     * @param updatedAt When the cart was last updated
     */
    public CartDto(Long id, Long userId, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.subtotal = BigDecimal.ZERO;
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    public List<CartItemDto> getCartItems() {
        return cartItems;
    }
    
    public void setCartItems(List<CartItemDto> cartItems) {
        this.cartItems = cartItems;
        recalculateSubtotal();
    }
    
    /**
     * Adds an item to the cart.
     * 
     * @param item The item to add
     * @return This CartDto instance for method chaining
     */
    public CartDto addCartItem(CartItemDto item) {
        if (item != null) {
            if (this.cartItems == null) {
                this.cartItems = new ArrayList<>();
            }
            
            // Check if the product already exists in the cart
            boolean productExists = false;
            for (CartItemDto existingItem : this.cartItems) {
                if (Objects.equals(existingItem.getProductId(), item.getProductId())) {
                    // Update quantity if product already exists
                    existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                    existingItem.recalculateTotalPrice();
                    productExists = true;
                    break;
                }
            }
            
            // Add new item if product doesn't exist in cart
            if (!productExists) {
                this.cartItems.add(item);
            }
            
            recalculateSubtotal();
        }
        return this;
    }
    
    /**
     * Removes an item from the cart.
     * 
     * @param productId The product ID of the item to remove
     * @return true if an item was removed, false otherwise
     */
    public boolean removeCartItem(Long productId) {
        if (productId != null && this.cartItems != null) {
            boolean removed = cartItems.removeIf(item -> Objects.equals(item.getProductId(), productId));
            if (removed) {
                recalculateSubtotal();
            }
            return removed;
        }
        return false;
    }
    
    /**
     * Updates the quantity of an item in the cart.
     * 
     * @param productId The product ID to update
     * @param quantity The new quantity
     * @return true if quantity was updated, false if product not found or quantity invalid
     */
    public boolean updateItemQuantity(Long productId, Integer quantity) {
        if (productId == null || quantity == null || quantity < 1) {
            return false;
        }
        
        for (CartItemDto item : this.cartItems) {
            if (Objects.equals(item.getProductId(), productId)) {
                item.setQuantity(quantity);
                item.recalculateTotalPrice();
                recalculateSubtotal();
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Recalculates the subtotal based on the cart items.
     */
    public void recalculateSubtotal() {
        if (this.cartItems == null || this.cartItems.isEmpty()) {
            this.subtotal = BigDecimal.ZERO;
        } else {
            this.subtotal = cartItems.stream()
                .map(CartItemDto::getTotalPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }
    
    /**
     * Checks if the cart is empty.
     * 
     * @return true if the cart has no items, false otherwise
     */
    public boolean isEmpty() {
        return cartItems == null || cartItems.isEmpty();
    }
    
    /**
     * Gets the total number of items in the cart.
     * 
     * @return The total quantity of all items
     */
    public int getTotalItems() {
        if (cartItems == null) {
            return 0;
        }
        return cartItems.stream()
            .mapToInt(CartItemDto::getQuantity)
            .sum();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartDto cartDto = (CartDto) o;
        return Objects.equals(id, cartDto.id) &&
               Objects.equals(userId, cartDto.userId) &&
               Objects.equals(createdAt, cartDto.createdAt) &&
               Objects.equals(updatedAt, cartDto.updatedAt);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, userId, createdAt, updatedAt);
    }
    
    @Override
    public String toString() {
        return "CartDto{" +
                "id=" + id +
                ", userId=" + userId +
                ", itemCount=" + (cartItems != null ? cartItems.size() : 0) +
                ", subtotal=" + subtotal +
                ", updatedAt=" + updatedAt +
                '}';
    }
}