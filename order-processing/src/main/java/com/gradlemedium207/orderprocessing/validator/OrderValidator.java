package com.gradlemedium207.orderprocessing.validator;

import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.model.OrderItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validator class for order business rules and constraints.
 * This class is responsible for validating orders against business rules,
 * ensuring data integrity, and enforcing business constraints.
 */
public class OrderValidator {

    // Constants for validation rules
    private static final BigDecimal MIN_ORDER_AMOUNT = new BigDecimal("10.00");
    private static final BigDecimal MAX_ORDER_AMOUNT = new BigDecimal("50000.00");
    private static final int MAX_ITEMS_PER_ORDER = 100;
    
    // Regular expression for validating shipping address format
    private static final Pattern ADDRESS_PATTERN = Pattern.compile(
        "^[A-Za-z0-9\\s,.'-]{5,}$"
    );

    /**
     * Validates an order and returns a validation result.
     * This method performs all validations for the order including items,
     * amount constraints, shipping address, and business rules.
     * 
     * @param order the order to validate
     * @return a validation result indicating whether the order is valid
     */
    public ValidationResult validateOrder(Order order) {
        ValidationResult result = new ValidationResult();
        
        // Check if order exists
        if (order == null) {
            result.addError("Order cannot be null");
            return result;
        }
        
        // Validate order items
        ValidationResult itemsValidation = validateOrderItems(order.getOrderItems());
        result.merge(itemsValidation);
        
        // Validate order amount
        if (!validateOrderAmount(order)) {
            result.addError("Order amount is invalid. Amount must be between " + 
                          MIN_ORDER_AMOUNT + " and " + MAX_ORDER_AMOUNT);
        }
        
        // Validate shipping address
        if (!validateShippingAddress(order.getShippingAddress())) {
            result.addError("Shipping address format is invalid");
        }
        
        // Validate business rules
        ValidationResult businessRulesResult = validateBusinessRules(order);
        result.merge(businessRulesResult);
        
        return result;
    }
    
    /**
     * Validates the list of order items.
     * 
     * @param orderItems the list of order items to validate
     * @return validation result indicating whether the order items are valid
     */
    public ValidationResult validateOrderItems(List<OrderItem> orderItems) {
        ValidationResult result = new ValidationResult();
        
        // Check if order items exist
        if (orderItems == null || orderItems.isEmpty()) {
            result.addError("Order must contain at least one item");
            return result;
        }
        
        // Check if order items exceed maximum
        if (orderItems.size() > MAX_ITEMS_PER_ORDER) {
            result.addError("Order cannot contain more than " + MAX_ITEMS_PER_ORDER + " items");
        }
        
        // Validate each order item
        for (int i = 0; i < orderItems.size(); i++) {
            OrderItem item = orderItems.get(i);
            
            // Check if item exists
            if (item == null) {
                result.addError("Order item at position " + i + " is null");
                continue;
            }
            
            // Check if product ID exists
            if (item.getProductId() == null) {
                result.addError("Product ID is required for item at position " + i);
            }
            
            // Check quantity
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                result.addError("Quantity must be positive for item at position " + i);
            }
            
            // Check unit price
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                result.addError("Unit price must be positive for item at position " + i);
            }
            
            // Verify calculation consistency
            if (item.getUnitPrice() != null && item.getQuantity() != null && item.getTotalPrice() != null) {
                BigDecimal expectedTotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
                if (expectedTotal.compareTo(item.getTotalPrice()) != 0) {
                    // FIXME: This might be a precision issue, consider using compareTo with a small epsilon
                    result.addError("Total price calculation is inconsistent for item at position " + i);
                }
            }
        }
        
        return result;
    }
    
    /**
     * Validates the order amount against defined constraints.
     * 
     * @param order the order to validate
     * @return true if the order amount is valid, false otherwise
     */
    public boolean validateOrderAmount(Order order) {
        if (order == null || order.getTotalAmount() == null) {
            return false;
        }
        
        BigDecimal totalAmount = order.getTotalAmount();
        
        // Check if amount is within range
        return totalAmount.compareTo(MIN_ORDER_AMOUNT) >= 0 && 
               totalAmount.compareTo(MAX_ORDER_AMOUNT) <= 0;
    }
    
    /**
     * Validates the shipping address format.
     * 
     * @param address the shipping address to validate
     * @return true if the address format is valid, false otherwise
     */
    public boolean validateShippingAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return false;
        }
        
        // Use regex pattern to validate address format
        return ADDRESS_PATTERN.matcher(address).matches();
    }
    
    /**
     * Validates business-specific rules for the order.
     * 
     * @param order the order to validate
     * @return validation result indicating whether the order conforms to business rules
     */
    public ValidationResult validateBusinessRules(Order order) {
        ValidationResult result = new ValidationResult();
        
        if (order == null) {
            result.addError("Order cannot be null");
            return result;
        }
        
        // Check if user ID is provided
        if (order.getUserId() == null) {
            result.addError("User ID is required for order");
        }
        
        // Check if order date is provided
        if (order.getOrderDate() == null) {
            result.addError("Order date is required");
        }
        
        // Check if order status is valid
        if (order.getOrderStatus() == null) {
            result.addError("Order status is required");
        }
        
        // Check if order type is valid
        if (order.getOrderType() == null) {
            result.addError("Order type is required");
        }
        
        // Check if payment status is valid
        if (order.getPaymentStatus() == null) {
            result.addError("Payment status is required");
        }
        
        // Check if shipping status is valid
        if (order.getShippingStatus() == null) {
            result.addError("Shipping status is required");
        }
        
        // TODO: Add business-specific validations such as:
        // - User eligibility for certain order types
        // - Product availability validation
        // - Promotion code validations
        // - Geographic shipping restrictions
        
        return result;
    }
}