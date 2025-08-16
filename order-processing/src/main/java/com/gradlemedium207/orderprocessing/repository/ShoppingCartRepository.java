package com.gradlemedium207.orderprocessing.repository;

import com.gradlemedium207.orderprocessing.model.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for shopping cart data access operations.
 * This interface extends JpaRepository to provide basic CRUD operations
 * for the ShoppingCart entity along with custom methods to find, check
 * existence, and delete shopping carts by user ID.
 * 
 * @see com.gradlemedium207.orderprocessing.model.ShoppingCart
 */
@Repository
public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {
    
    /**
     * Finds a shopping cart for a specific user by their user ID.
     * 
     * @param userId the ID of the user
     * @return the shopping cart associated with the user, or null if none exists
     * 
     * @see com.gradlemedium207.orderprocessing.service.CartService
     */
    ShoppingCart findByUserId(Long userId);
    
    /**
     * Checks if a shopping cart exists for a specific user by their user ID.
     * This method can be used to verify if a user already has a cart before
     * creating a new one.
     * 
     * @param userId the ID of the user
     * @return true if a cart exists for the user, false otherwise
     */
    boolean existsByUserId(Long userId);
    
    /**
     * Deletes a shopping cart for a specific user by their user ID.
     * This method is used when a user's cart needs to be removed, for example
     * after an order has been successfully placed.
     * 
     * @param userId the ID of the user
     * 
     * @see com.gradlemedium207.orderprocessing.service.CartService
     * 
     * TODO: Consider adding a method to archive carts instead of deleting them
     * for audit purposes and order history tracking
     */
    void deleteByUserId(Long userId);
    
    // FIXME: Consider adding query methods with @Query annotation to optimize performance
    // for complex scenarios like retrieving carts with specific items or price ranges
}