package com.gradlemedium207.orderprocessing.exception;

/**
 * Exception thrown when there is insufficient inventory to fulfill an order request.
 * 
 * This exception is typically raised during order processing when the system determines
 * that the available inventory quantity for a product is less than the requested quantity.
 * It provides detailed information about the product, the requested quantity, and the
 * actual available quantity to help clients handle the exception appropriately.
 *
 * @author gradlemedium207
 * @version 1.0
 */
public class InsufficientInventoryException extends OrderProcessingException {

    private static final long serialVersionUID = 1L;
    
    /**
     * The ID of the product with insufficient inventory
     */
    private final Long productId;
    
    /**
     * The quantity that was requested in the order
     */
    private final Integer requestedQuantity;
    
    /**
     * The quantity that is actually available in inventory
     */
    private final Integer availableQuantity;
    
    /**
     * Constructs a new InsufficientInventoryException with detailed inventory information.
     *
     * @param productId The ID of the product with insufficient inventory
     * @param requestedQuantity The quantity that was requested
     * @param availableQuantity The quantity that is available
     */
    public InsufficientInventoryException(Long productId, Integer requestedQuantity, Integer availableQuantity) {
        super("INSUFFICIENT_INVENTORY", 
              String.format("Insufficient inventory for product ID %d: requested %d, available %d", 
                           productId, requestedQuantity, availableQuantity));
        
        this.productId = productId;
        this.requestedQuantity = requestedQuantity;
        this.availableQuantity = availableQuantity;
    }
    
    /**
     * Returns the ID of the product with insufficient inventory.
     *
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Returns the quantity that was requested in the order.
     *
     * @return The requested quantity
     */
    public Integer getRequestedQuantity() {
        return requestedQuantity;
    }
    
    /**
     * Returns the quantity that is actually available in inventory.
     *
     * @return The available quantity
     */
    public Integer getAvailableQuantity() {
        return availableQuantity;
    }
    
    /**
     * Calculates and returns the inventory shortage amount.
     * 
     * @return The difference between requested and available quantities
     */
    public Integer getShortageAmount() {
        return requestedQuantity - availableQuantity;
    }
    
    /**
     * Determines if partial fulfillment is possible.
     *
     * @return true if some inventory is available, false if no inventory is available
     */
    public boolean isPartialFulfillmentPossible() {
        return availableQuantity > 0;
    }
}