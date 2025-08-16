package com.gradlemedium207.orderprocessing.repository;

import com.gradlemedium207.orderprocessing.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for cart item data access operations.
 * Provides methods to find, save, and delete cart items in the database.
 * 
 * @since 1.0
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    /**
     * Finds all cart items for a specific cart.
     * 
     * @param cartId The ID of the shopping cart
     * @return List of cart items belonging to the specified cart
     */
    List<CartItem> findByCartId(Long cartId);
    
    /**
     * Finds a cart item by cart ID and product ID.
     * This method is useful for checking if a specific product already exists in the cart.
     * 
     * @param cartId The ID of the shopping cart
     * @param productId The ID of the product
     * @return The cart item if found, or null if not present
     */
    CartItem findByCartIdAndProductId(Long cartId, Long productId);
    
    /**
     * Deletes all cart items for a specific cart.
     * This is typically used when clearing a cart or converting a cart to an order.
     * 
     * @param cartId The ID of the shopping cart
     */
    void deleteByCartId(Long cartId);
    
    /**
     * Deletes a cart item by cart ID and product ID.
     * This is used when removing a specific product from the cart.
     * 
     * @param cartId The ID of the shopping cart
     * @param productId The ID of the product
     */
    void deleteByCartIdAndProductId(Long cartId, Long productId);
    
    // TODO: Add method to count items in a cart
    
    // FIXME: Consider adding method to find items with quantity below a threshold
}