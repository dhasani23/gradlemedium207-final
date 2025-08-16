package com.gradlemedium207.orderprocessing.dto;

/**
 * Request DTO for adding items to cart.
 * This class represents the data required when a user wants to add an item
 * to their shopping cart.
 */
public class AddToCartRequest {

    /**
     * ID of the user adding item to cart
     */
    private Long userId;
    
    /**
     * ID of the product to add
     */
    private Long productId;
    
    /**
     * Quantity to add to cart
     */
    private Integer quantity;
    
    /**
     * Whether to replace existing quantity or add to it
     */
    private boolean replaceExisting;
    
    /**
     * Default constructor
     */
    public AddToCartRequest() {
    }
    
    /**
     * Fully parameterized constructor
     * 
     * @param userId ID of the user adding item to cart
     * @param productId ID of the product to add
     * @param quantity Quantity to add to cart
     * @param replaceExisting Whether to replace existing quantity or add to it
     */
    public AddToCartRequest(Long userId, Long productId, Integer quantity, boolean replaceExisting) {
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.replaceExisting = replaceExisting;
    }
    
    /**
     * Validates the add to cart request.
     * 
     * @return true if the request is valid, false otherwise
     */
    public boolean validate() {
        // Check if userId is provided
        if (userId == null) {
            return false;
        }
        
        // Check if productId is provided
        if (productId == null) {
            return false;
        }
        
        // Check if quantity is provided and greater than zero
        if (quantity == null || quantity <= 0) {
            return false;
        }
        
        // TODO: Add additional validation rules as business requirements evolve
        
        return true;
    }
    
    // Getters and Setters
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public boolean isReplaceExisting() {
        return replaceExisting;
    }
    
    public void setReplaceExisting(boolean replaceExisting) {
        this.replaceExisting = replaceExisting;
    }
    
    @Override
    public String toString() {
        return "AddToCartRequest{" +
                "userId=" + userId +
                ", productId=" + productId +
                ", quantity=" + quantity +
                ", replaceExisting=" + replaceExisting +
                '}';
    }
}