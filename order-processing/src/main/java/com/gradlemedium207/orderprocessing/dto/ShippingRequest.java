package com.gradlemedium207.orderprocessing.dto;

/**
 * Request DTO for shipping operations.
 * Contains information needed for processing a shipping request for an order.
 */
public class ShippingRequest {
    
    // Order identifier
    private Long orderId;
    
    // Full shipping address including name, street, city, state, zip code, country
    private String shippingAddress;
    
    // The shipping method/carrier to be used (e.g., "Standard", "Express", "FedEx", "UPS")
    private String shippingMethod;
    
    // Flag indicating whether the shipping should be expedited
    private boolean expedited;
    
    // Total weight of the package in pounds/kilograms
    private Double weight;
    
    // Package dimensions in format "length x width x height" (e.g., "12x10x5")
    private String dimensions;
    
    /**
     * Default constructor
     */
    public ShippingRequest() {
    }
    
    /**
     * Validates the shipping request to ensure all required fields are provided and valid.
     * 
     * @return true if the request is valid, false otherwise
     */
    public boolean validate() {
        // Check for required fields
        if (orderId == null || orderId <= 0) {
            return false;
        }
        
        // Shipping address is mandatory
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            return false;
        }
        
        // Shipping method is mandatory
        if (shippingMethod == null || shippingMethod.trim().isEmpty()) {
            return false;
        }
        
        // Weight must be positive if provided
        if (weight != null && weight <= 0) {
            return false;
        }
        
        // TODO: Add more sophisticated validation for shipping address format
        // FIXME: Consider validating dimensions format (should be in the format "LxWxH")
        
        return true;
    }

    // Getters and Setters
    
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(String shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public boolean isExpedited() {
        return expedited;
    }

    public void setExpedited(boolean expedited) {
        this.expedited = expedited;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    @Override
    public String toString() {
        return "ShippingRequest{" +
                "orderId=" + orderId +
                ", shippingAddress='" + shippingAddress + '\'' +
                ", shippingMethod='" + shippingMethod + '\'' +
                ", expedited=" + expedited +
                ", weight=" + weight +
                ", dimensions='" + dimensions + '\'' +
                '}';
    }
}