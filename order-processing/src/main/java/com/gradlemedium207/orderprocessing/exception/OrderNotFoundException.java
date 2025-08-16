package com.gradlemedium207.orderprocessing.exception;

/**
 * Exception thrown when an order is not found in the system.
 * 
 * This exception provides information about which order was not found
 * and optionally which user was attempting to access it. It extends
 * the base OrderProcessingException.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public class OrderNotFoundException extends OrderProcessingException {

    private static final long serialVersionUID = 1L;
    
/**
     * Constructs a new OrderNotFoundException with a detail message.
     * 
     * @param message the detail message
     */
    public OrderNotFoundException(String message) {
        super("ORDER_NOT_FOUND", message);
    }
    /**
     * ID of the order that was not found
     */
    private Long orderId;
    
    /**
     * ID of the user who was looking for the order (optional)
     */
    private Long userId;
    
    /**
     * Constructs a new OrderNotFoundException with the specified order ID.
     * 
     * @param orderId the ID of the order that was not found
     */
    public OrderNotFoundException(Long orderId) {
        super("ORDER_NOT_FOUND", "Order with ID " + orderId + " not found");
        this.orderId = orderId;
    }
    
    /**
     * Constructs a new OrderNotFoundException with the specified order ID and user ID.
     * 
     * @param orderId the ID of the order that was not found
     * @param userId the ID of the user who was looking for the order
     */
    public OrderNotFoundException(Long orderId, Long userId) {
        super("ORDER_NOT_FOUND", "Order with ID " + orderId + " not found for user " + userId);
        this.orderId = orderId;
        this.userId = userId;
        
        // FIXME: Add security logging here for potential unauthorized access attempts
    }
    
    /**
     * Returns the ID of the order that was not found.
     * 
     * @return the order ID
     */
    public Long getOrderId() {
        return orderId;
    }
    
    /**
     * Returns the ID of the user who was looking for the order.
     * May be null if no user ID was provided.
     * 
     * @return the user ID or null
     */
    public Long getUserId() {
        return userId;
    }
    
    // TODO: Add method to generate standard error response for REST controllers
}