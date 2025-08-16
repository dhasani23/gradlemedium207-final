package com.gradlemedium207.orderprocessing.service;

import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.model.OrderItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for order validation including business rules and constraints.
 * This service is responsible for validating orders against various business rules,
 * including inventory availability, order totals, and order item validation.
 */
@Service
public class OrderValidationService {
    private static final Logger logger = LoggerFactory.getLogger(OrderValidationService.class);

    // Maximum allowed order amount
    private static final BigDecimal MAX_ORDER_AMOUNT = new BigDecimal("10000.00");
    
    // Minimum allowed order amount
    private static final BigDecimal MIN_ORDER_AMOUNT = new BigDecimal("10.00");
    
    // Maximum items allowed per order
    private static final int MAX_ITEMS_PER_ORDER = 50;
    
    private final InventoryService inventoryService;

    /**
     * Constructor with required dependencies
     * 
     * @param inventoryService Service for inventory validation
     */
    @Autowired
    public OrderValidationService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Validates an order and returns list of validation errors
     * 
     * @param order The order to validate
     * @return List of validation error messages (empty list if validation passes)
     */
    public List<String> validateOrder(Order order) {
        List<String> validationErrors = new ArrayList<>();
        
        // Check if order is null
        if (order == null) {
            validationErrors.add("Order cannot be null");
            return validationErrors;
        }
        
        logger.debug("Validating order with ID: {}", order.getOrderId());
        
        // Validate basic order properties
        if (order.getUserId() == null) {
            validationErrors.add("User ID must be specified for an order");
        }
        
        if (order.getShippingAddress() == null || order.getShippingAddress().trim().isEmpty()) {
            validationErrors.add("Shipping address is required");
        }
        
        // Order date validation
        if (order.getOrderDate() == null) {
            validationErrors.add("Order date must be specified");
        } else if (order.getOrderDate().isAfter(LocalDateTime.now())) {
            validationErrors.add("Order date cannot be in the future");
        }
        
        // Validate order items
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            validationErrors.add("Order must contain at least one item");
        } else {
            // Validate items
            validationErrors.addAll(validateOrderItems(order.getOrderItems()));
            
            // Check item count
            if (order.getOrderItems().size() > MAX_ITEMS_PER_ORDER) {
                validationErrors.add("Order exceeds maximum allowed items (" + MAX_ITEMS_PER_ORDER + ")");
            }
        }
        
        // Validate business rules
        validationErrors.addAll(validateBusinessRules(order));
        
        // Validate order amount
        if (!validateOrderAmount(order)) {
            BigDecimal total = order.getTotalAmount();
            validationErrors.add("Order total amount " + total + " is outside allowed range (" + 
                    MIN_ORDER_AMOUNT + " - " + MAX_ORDER_AMOUNT + ")");
        }
        
        // Validate inventory availability
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            validationErrors.addAll(inventoryService.validateOrderInventory(order));
        }
        
        logger.debug("Order validation complete for ID: {}. Found {} errors", 
                order.getOrderId(), validationErrors.size());
        if (!validationErrors.isEmpty()) {
            logger.debug("Validation errors: {}", validationErrors);
        }
        
        return validationErrors;
    }

    /**
     * Validates order items and returns validation errors
     * 
     * @param orderItems List of order items to validate
     * @return List of validation error messages
     */
    public List<String> validateOrderItems(List<OrderItem> orderItems) {
        List<String> validationErrors = new ArrayList<>();
        
        if (orderItems == null) {
            validationErrors.add("Order items list cannot be null");
            return validationErrors;
        }
        
        // Check for duplicate product IDs
        List<Long> duplicateProductIds = orderItems.stream()
                .map(OrderItem::getProductId)
                .filter(productId -> productId != null)
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()))
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue() > 1)
                .map(entry -> entry.getKey())
                .collect(Collectors.toList());
        
        if (!duplicateProductIds.isEmpty()) {
            validationErrors.add("Duplicate products in order: " + 
                    duplicateProductIds.stream().map(String::valueOf).collect(Collectors.joining(", ")));
        }
        
        // Validate each item
        for (int i = 0; i < orderItems.size(); i++) {
            OrderItem item = orderItems.get(i);
            if (item == null) {
                validationErrors.add("Order item at position " + i + " cannot be null");
                continue;
            }
            
            if (item.getProductId() == null) {
                validationErrors.add("Product ID cannot be null (item position " + i + ")");
            }
            
            if (item.getQuantity() == null) {
                validationErrors.add("Quantity cannot be null for product ID: " + 
                        item.getProductId() + " (item position " + i + ")");
            } else if (item.getQuantity() <= 0) {
                validationErrors.add("Quantity must be greater than zero for product ID: " + 
                        item.getProductId() + " (item position " + i + ")");
            }
            
            if (item.getUnitPrice() == null) {
                validationErrors.add("Unit price cannot be null for product ID: " + 
                        item.getProductId() + " (item position " + i + ")");
            } else if (item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                validationErrors.add("Unit price must be greater than zero for product ID: " + 
                        item.getProductId() + " (item position " + i + ")");
            }
            
            // Check if total price is calculated correctly
            if (item.getUnitPrice() != null && item.getQuantity() != null) {
                BigDecimal expectedTotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
                if (item.getTotalPrice() == null || 
                        item.getTotalPrice().compareTo(expectedTotal) != 0) {
                    // Auto-fix total price if it doesn't match
                    item.calculateTotalPrice();
                    // No validation error added as we're auto-fixing this issue
                    logger.debug("Fixed incorrect total price for product ID: {}", item.getProductId());
                }
            }
        }
        
        return validationErrors;
    }

    /**
     * Validates business rules for an order
     * 
     * @param order The order to validate
     * @return List of validation error messages
     */
    public List<String> validateBusinessRules(Order order) {
        List<String> validationErrors = new ArrayList<>();
        
        if (order == null) {
            validationErrors.add("Order cannot be null for business rule validation");
            return validationErrors;
        }
        
        // Check order total calculation
        BigDecimal calculatedTotal = order.calculateTotalAmount();
        if (calculatedTotal.compareTo(order.getTotalAmount()) != 0) {
            // This might be auto-fixed by the calculate method, but we'll notify about the discrepancy
            validationErrors.add("Order total amount does not match sum of order items");
            // Update the total to be consistent
            order.setTotalAmount(calculatedTotal);
        }
        
        // FIXME: Time-based validation logic needs timezone handling
        // Validate if order is placed during business hours (example business rule)
        LocalDateTime orderTime = order.getOrderDate();
        if (orderTime != null) {
            int hour = orderTime.getHour();
            if (hour < 8 || hour >= 22) {
                // This is just a soft warning, not a blocking validation
                logger.info("Order placed outside business hours: {}", orderTime);
                // No validation error added as this is not a blocking issue
            }
        }
        
        // TODO: Implement additional business validations:
        // - Customer credit limit checks
        // - Restricted product combination validations
        // - Promo code validations
        // - Geographic restrictions
        
        return validationErrors;
    }

    /**
     * Validates the total amount of an order
     * 
     * @param order The order to validate
     * @return true if the order amount is valid, false otherwise
     */
    public boolean validateOrderAmount(Order order) {
        if (order == null || order.getTotalAmount() == null) {
            return false;
        }
        
        BigDecimal totalAmount = order.getTotalAmount();
        
        // Recalculate to ensure accuracy
        BigDecimal calculatedTotal = order.calculateTotalAmount();
        
        // If there's a discrepancy, use the calculated value
        if (totalAmount.compareTo(calculatedTotal) != 0) {
            logger.debug("Order total amount mismatch. Stated: {}, Calculated: {}", 
                    totalAmount, calculatedTotal);
            totalAmount = calculatedTotal;
            order.setTotalAmount(calculatedTotal);
        }
        
        // Check if order amount is within valid range
        return totalAmount.compareTo(MIN_ORDER_AMOUNT) >= 0 && 
               totalAmount.compareTo(MAX_ORDER_AMOUNT) <= 0;
    }
}