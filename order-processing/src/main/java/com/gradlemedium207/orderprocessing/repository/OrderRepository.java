package com.gradlemedium207.orderprocessing.repository;

import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for order data access operations.
 * Provides methods for querying and managing Order entities.
 * Extends JpaRepository for standard CRUD operations.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Finds all orders associated with a specific user
     * 
     * @param userId The ID of the user
     * @return List of orders belonging to the specified user
     */
    List<Order> findByUserId(Long userId);
    
    /**
     * Finds all orders with a specific status
     * 
     * @param status The order status to filter by
     * @return List of orders with the specified status
     */
    List<Order> findByOrderStatus(OrderStatus status);
    
    /**
     * Finds orders placed between two dates (inclusive)
     * 
     * @param startDate The start date of the range
     * @param endDate The end date of the range
     * @return List of orders within the specified date range
     */
    List<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Alias for findByOrderDateBetween - useful for analytics
     * 
     * @param startDate The start date of the range
     * @param endDate The end date of the range
     * @return List of orders within the specified date range
     */
    default List<Order> findOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return findByOrderDateBetween(startDate, endDate);
    }
    
    /**
     * Finds the top customers by order value
     * 
     * @param limit The maximum number of customers to return
     * @return List of customer IDs for top customers
     */
    default List<Long> findTopCustomersByOrderValue(Integer limit) {
        // This is a default implementation - normally would be implemented with a custom query
        // Return empty list for now
        return new java.util.ArrayList<>();
    }
    
    /**
     * Counts the number of orders with a specific status
     * 
     * @param status The order status to count
     * @return The count of orders with the specified status
     */
    Long countByOrderStatus(OrderStatus status);
    
    /**
     * Finds the most recent order for a specific user
     * 
     * @param userId The ID of the user
     * @return The most recent order for the specified user, or null if none exists
     */
    Order findTopByUserIdOrderByOrderDateDesc(Long userId);
    
    /**
     * Finds orders by both user ID and order status
     * 
     * @param userId The ID of the user
     * @param status The order status to filter by
     * @return List of orders matching both criteria
     */
    List<Order> findByUserIdAndOrderStatus(Long userId, OrderStatus status);
    
    /**
     * Finds orders with a total amount greater than the specified value
     * 
     * @param amount The minimum total amount to filter by
     * @return List of orders with total amount greater than the specified value
     */
    List<Order> findByTotalAmountGreaterThan(java.math.BigDecimal amount);
    
    /**
     * TODO: Add method to find orders that need shipping updates
     * This would include orders in PROCESSING or SHIPPED status that haven't been updated recently
     */
    
    /**
     * FIXME: Optimize query for finding orders by date range - current implementation may not use indexes efficiently
     */
}