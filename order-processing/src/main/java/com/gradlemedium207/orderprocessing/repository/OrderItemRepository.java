package com.gradlemedium207.orderprocessing.repository;

import com.gradlemedium207.orderprocessing.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for order item data access operations.
 * Provides methods to perform CRUD operations on OrderItem entities
 * as well as custom query methods for specific business requirements.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    /**
     * Finds all order items associated with a specific order.
     * 
     * @param orderId the ID of the order to find items for
     * @return a list of OrderItem entities belonging to the specified order
     */
    List<OrderItem> findByOrderId(Long orderId);
    
    /**
     * Finds all order items that contain a specific product.
     * This allows tracking which orders contain a particular product.
     * 
     * @param productId the ID of the product to find in order items
     * @return a list of OrderItem entities containing the specified product
     */
    List<OrderItem> findByProductId(Long productId);
    
    /**
     * Deletes all order items associated with a specific order.
     * This is typically used when an order is cancelled or deleted.
     * 
     * @param orderId the ID of the order whose items should be deleted
     */
    void deleteByOrderId(Long orderId);
    
    /**
     * Counts the number of order items for a specific order.
     * Useful for quick checks without loading all items.
     * 
     * @param orderId the ID of the order to count items for
     * @return the count of items in the specified order
     */
    long countByOrderId(Long orderId);
    
    /**
     * Checks if an order has any items containing a specific product.
     * 
     * @param orderId the ID of the order to check
     * @param productId the ID of the product to look for
     * @return true if the order contains the product, false otherwise
     */
    boolean existsByOrderIdAndProductId(Long orderId, Long productId);
    
    // TODO: Add method to find high-volume products across orders
    
    /**
     * FIXME: Performance issue when querying large orders
     * Consider adding pagination or optimizing the query with fetch joins
     */
}