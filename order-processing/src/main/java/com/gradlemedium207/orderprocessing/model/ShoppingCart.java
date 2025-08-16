package com.gradlemedium207.orderprocessing.model;

import com.gradlemedium207.common.model.BaseEntity;
import com.gradlemedium207.usermanagement.model.User;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Shopping cart entity that holds items before order creation.
 * This class represents a user's shopping cart with all items they have selected
 * for potential purchase.
 */
@Entity
@Table(name = "shopping_carts")
public class ShoppingCart extends BaseEntity {

    @Column(name = "cart_id", nullable = false, unique = true)
    private Long cartId;

    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    // We don't use direct reference to User here because it's in another module
    // In a real application, this would ideally be a proper relationship
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "user_id")
    // private User user;

    @OneToMany(mappedBy = "shoppingCart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "last_modified")
    private LocalDateTime lastModified;

    /**
     * Default constructor
     */
    public ShoppingCart() {
        this.lastModified = LocalDateTime.now();
    }

    /**
     * Constructor with user id
     *
     * @param userId the ID of the user who owns this cart
     */
    public ShoppingCart(Long userId) {
        this.userId = userId;
        this.lastModified = LocalDateTime.now();
        this.totalAmount = BigDecimal.ZERO;
    }

    /**
     * Gets the cart ID
     *
     * @return the cart ID
     */
    public Long getCartId() {
        return cartId;
    }

    /**
     * Sets the cart ID
     *
     * @param cartId the cart ID
     */
    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    /**
     * Gets the user ID who owns this cart
     *
     * @return the user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user ID who owns this cart
     *
     * @param userId the user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Gets the list of items in the cart
     *
     * @return the list of cart items
     */
    public List<CartItem> getCartItems() {
        return cartItems;
    }

    /**
     * Sets the list of items in the cart
     *
     * @param cartItems the list of cart items
     */
    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    /**
     * Gets the total amount of all items in the cart
     *
     * @return the total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * Sets the total amount of all items in the cart
     *
     * @param totalAmount the total amount
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Gets the last modification timestamp
     *
     * @return the last modification timestamp
     */
    public LocalDateTime getLastModified() {
        return lastModified;
    }

    /**
     * Sets the last modification timestamp
     *
     * @param lastModified the last modification timestamp
     */
    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    /**
     * Adds an item to the cart. If the item already exists (same product),
     * updates the quantity instead.
     *
     * @param cartItem the cart item to add
     */
    public void addItem(CartItem cartItem) {
        // Check if the product already exists in the cart
        boolean found = false;
        for (CartItem item : cartItems) {
            // FIXME: This assumes CartItem has a getProductId() method - adjust if needed
            if (item.getProductId().equals(cartItem.getProductId())) {
                // Increase quantity instead of adding a new item
                item.setQuantity(item.getQuantity() + cartItem.getQuantity());
                found = true;
                break;
            }
        }
        
        if (!found) {
            cartItem.setShoppingCart(this);
            cartItems.add(cartItem);
        }
        
        // Update timestamps and total
        this.lastModified = LocalDateTime.now();
        calculateTotal();
    }

    /**
     * Removes an item from the cart
     *
     * @param cartItem the cart item to remove
     */
    public void removeItem(CartItem cartItem) {
        // Find and remove the item
        cartItems.removeIf(item -> Objects.equals(item.getId(), cartItem.getId()));
        
        // Update timestamps and total
        this.lastModified = LocalDateTime.now();
        calculateTotal();
    }

    /**
     * Calculates the total amount of all items in the cart
     *
     * @return the total amount
     */
    public BigDecimal calculateTotal() {
        BigDecimal newTotal = BigDecimal.ZERO;
        
        for (CartItem item : cartItems) {
            // FIXME: This assumes CartItem has getPrice() and getQuantity() methods - adjust if needed
            BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            newTotal = newTotal.add(itemTotal);
        }
        
        this.totalAmount = newTotal;
        return newTotal;
    }

    /**
     * Removes all items from the cart
     */
    public void clearCart() {
        cartItems.clear();
        this.totalAmount = BigDecimal.ZERO;
        this.lastModified = LocalDateTime.now();
    }

    /**
     * Pre-update lifecycle hook to update lastModified timestamp
     */
    @PreUpdate
    public void updateLastModified() {
        this.lastModified = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        ShoppingCart that = (ShoppingCart) o;
        return Objects.equals(cartId, that.cartId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), cartId);
    }

    @Override
    public String toString() {
        return "ShoppingCart{" +
                "cartId=" + cartId +
                ", userId=" + userId +
                ", itemCount=" + (cartItems != null ? cartItems.size() : 0) +
                ", totalAmount=" + totalAmount +
                ", lastModified=" + lastModified +
                '}';
    }
}